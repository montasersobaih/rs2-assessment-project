package com.rs2.service.authorization.service.handler.command.token;

import com.rs2.service.authorization.context.JwtContextHolder;
import com.rs2.service.authorization.exception.FailedVerificationException;
import com.rs2.service.authorization.exception.translator.ExceptionTranslator;
import com.rs2.service.authorization.model.TokenType;
import com.rs2.service.authorization.model.dto.token.request.RefreshAccessTokenCommand;
import com.rs2.service.authorization.model.dto.token.response.RefreshAccessTokenResponse;
import com.rs2.service.authorization.model.entity.AccountEntity;
import com.rs2.service.authorization.model.entity.TokenEntity;
import com.rs2.service.authorization.repository.TokenRepository;
import com.rs2.service.core.cqrs.CommandHandler;
import com.rs2.service.core.exception.datasource.RecordNotFoundException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.UnsupportedJwtException;
import java.time.Instant;
import java.util.Date;
import org.springframework.stereotype.Service;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

@Service
public class RefreshAccessTokenCommandHandler
        implements CommandHandler<RefreshAccessTokenCommand, RefreshAccessTokenResponse> {

    private final TokenRepository tokenRepository;

    public RefreshAccessTokenCommandHandler(TokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    @Override
    public RefreshAccessTokenResponse handle(RefreshAccessTokenCommand command) {
        var token = command.token();

        TokenEntity refreshTokenEntity;
        try {
            refreshTokenEntity = tokenRepository.findByToken(command.token(), TokenType.REFRESH);

            Jwts.parser()
                    .verifyWith(JwtContextHolder.getSecretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (RuntimeException ex) {
            var tException = ExceptionTranslator.translate(ex);

            if (ex instanceof UnsupportedJwtException || tException instanceof RecordNotFoundException) {
                tException = new FailedVerificationException();
            }

            throw tException;
        }

        var userEntity = refreshTokenEntity.getAccount();
        var createdAt = Instant.now();
        var accessTokenValidity = createdAt.plusSeconds(JwtContextHolder.getAccessTokenValidityInSeconds());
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

        tokenRepository.save(accessToken);
        return new RefreshAccessTokenResponse(accessToken.getToken());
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
