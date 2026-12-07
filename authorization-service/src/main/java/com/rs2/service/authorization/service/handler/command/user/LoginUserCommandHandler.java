package com.rs2.service.authorization.service.handler.command.user;

import com.rs2.service.authorization.context.JwtContextHolder;
import com.rs2.service.authorization.exception.InvalidCredentialsException;
import com.rs2.service.authorization.exception.translator.ExceptionTranslator;
import com.rs2.service.authorization.model.TokenType;
import com.rs2.service.authorization.model.dto.user.request.LoginUserCommand;
import com.rs2.service.authorization.model.dto.user.response.LoginUserResponse;
import com.rs2.service.authorization.model.entity.AccountEntity;
import com.rs2.service.authorization.model.entity.TokenEntity;
import com.rs2.service.authorization.repository.AccountRepository;
import com.rs2.service.authorization.repository.TokenRepository;
import com.rs2.service.core.cqrs.CommandHandler;
import com.rs2.service.core.exception.datasource.RecordNotFoundException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceException;
import java.time.Instant;
import java.util.Date;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

@Service
public final class LoginUserCommandHandler implements CommandHandler<LoginUserCommand, LoginUserResponse> {

    private final AuthenticationManager authenticationManager;

    private final AccountRepository accountRepository;

    private final TokenRepository tokenRepository;

    public LoginUserCommandHandler(
            AuthenticationManager authenticationmanager,
            AccountRepository accountRepository,
            TokenRepository tokenRepository) {
        this.authenticationManager = authenticationmanager;
        this.accountRepository = accountRepository;
        this.tokenRepository = tokenRepository;
    }

    @Override
    public LoginUserResponse handle(LoginUserCommand command) {
        var username = command.getUsername();
        var password = command.getPassword();

        try {
            authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(username, password));
        } catch (RuntimeException ex) {
            var tException = ExceptionTranslator.translate(ex);

            if (tException instanceof RecordNotFoundException) {
                tException = new InvalidCredentialsException();
            }

            throw tException;
        }

        var userEntity = accountRepository.findBy("username", username, false);


        var createdAt = Instant.now();
        var accessTokenValidity = createdAt.plusSeconds(JwtContextHolder.getAccessTokenValidityInSeconds());
        var refreshTokenValidity = createdAt.plusSeconds(JwtContextHolder.getRefreshTokenValidityInSeconds());
        var accessToken = new TokenEntity(
                generateToken(userEntity, Jwts
                        .claims()
                        .issuedAt(Date.from(createdAt))
                        .expiration(Date.from(accessTokenValidity))
                        .build()),
                TokenType.ACCESS,
                createdAt,
                accessTokenValidity,
                userEntity
        );
        var refreshToken = new TokenEntity(
                generateToken(userEntity, Jwts
                        .claims()
                        .issuedAt(Date.from(createdAt))
                        .expiration(Date.from(refreshTokenValidity))
                        .build()),
                TokenType.REFRESH,
                createdAt,
                refreshTokenValidity,
                userEntity
        );

        try {
            tokenRepository.save(accessToken);
            tokenRepository.save(refreshToken);
        } catch (RuntimeException ex) {
            throw ExceptionTranslator.translate(ex);
        }

        return new LoginUserResponse(
                accessToken.getToken(),
                refreshToken.getToken()
        );
    }

    public String generateToken(AccountEntity entity, Claims claims) {
        return Jwts
                .builder()
                .id(entity.getId().toString())
                .subject(entity.getUsername())
                .claims(claims)
                .signWith(JwtContextHolder.getSecretKey())
                .compact();
    }
}
