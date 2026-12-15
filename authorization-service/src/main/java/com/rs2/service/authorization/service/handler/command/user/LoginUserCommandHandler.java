package com.rs2.service.authorization.service.handler.command.user;

import com.rs2.service.authorization.configuration.properties.JwtProperties;
import com.rs2.service.authorization.exception.InvalidCredentialsException;
import com.rs2.service.authorization.exception.translator.ExceptionTranslator;
import com.rs2.service.authorization.model.TokenType;
import com.rs2.service.authorization.model.dto.user.request.LoginUserCommand;
import com.rs2.service.authorization.model.dto.user.response.LoginUserResponse;
import com.rs2.service.authorization.model.entity.TokenEntity;
import com.rs2.service.authorization.repository.AccountRepository;
import com.rs2.service.authorization.repository.TokenRepository;
import com.rs2.service.core.cqrs.CommandHandler;
import com.rs2.service.core.exception.business.RecordNotFoundException;
import java.util.List;
import java.util.Objects;
import javax.crypto.SecretKey;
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

    private final JwtProperties jwtProperties;

    private final SecretKey jwtSigningKey;

    public LoginUserCommandHandler(
            AuthenticationManager authenticationmanager,
            AccountRepository accountRepository,
            TokenRepository tokenRepository,
            JwtProperties jwtProperties,
            SecretKey jwtSigningKey) {
        this.authenticationManager = authenticationmanager;
        this.accountRepository = accountRepository;
        this.tokenRepository = tokenRepository;
        this.jwtProperties = jwtProperties;
        this.jwtSigningKey = jwtSigningKey;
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

        TokenEntity accessToken;
        TokenEntity refreshToken;

        var validUserTokens = tokenRepository.findValidTokens(username);
        if (validUserTokens.size() >= 2) {
            accessToken = validUserTokens.get(TokenType.ACCESS);
            refreshToken = validUserTokens.get(TokenType.REFRESH);
        } else if (!validUserTokens.isEmpty() && Objects.isNull(validUserTokens.get(TokenType.ACCESS))) {
            refreshToken = validUserTokens.get(TokenType.REFRESH);

            var userEntity = refreshToken.getAccount();
            var accessTokenValidity = jwtProperties.accessTokenValidity();
            accessToken = new TokenEntity(TokenType.ACCESS, accessTokenValidity, userEntity, jwtSigningKey);

            try {
                tokenRepository.save(accessToken);
            } catch (RuntimeException ex) {
                throw ExceptionTranslator.translate(ex);
            }
        } else {
            var userEntity = accountRepository.findBy("username", username, false);

            var accessTokenValidity = jwtProperties.accessTokenValidity();
            accessToken = new TokenEntity(TokenType.ACCESS, accessTokenValidity, userEntity, jwtSigningKey);

            var refreshTokenValidity = jwtProperties.refreshTokenValidity();
            refreshToken = new TokenEntity(TokenType.REFRESH, refreshTokenValidity, userEntity, jwtSigningKey);

            try {
                List.of(accessToken, refreshToken).forEach(tokenRepository::save);
            } catch (RuntimeException ex) {
                throw ExceptionTranslator.translate(ex);
            }
        }

        return new LoginUserResponse(accessToken.getToken(), refreshToken.getToken());
    }
}
