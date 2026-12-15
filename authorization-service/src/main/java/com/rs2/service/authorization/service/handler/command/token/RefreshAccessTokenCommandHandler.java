package com.rs2.service.authorization.service.handler.command.token;

import com.rs2.service.authorization.configuration.properties.JwtProperties;
import com.rs2.service.authorization.exception.FailedVerificationException;
import com.rs2.service.authorization.exception.translator.ExceptionTranslator;
import com.rs2.service.authorization.model.TokenType;
import com.rs2.service.authorization.model.dto.token.request.RefreshAccessTokenCommand;
import com.rs2.service.authorization.model.dto.token.response.RefreshAccessTokenResponse;
import com.rs2.service.authorization.model.entity.TokenEntity;
import com.rs2.service.authorization.repository.TokenRepository;
import com.rs2.service.core.cqrs.CommandHandler;
import com.rs2.service.core.exception.business.RecordNotFoundException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.UnsupportedJwtException;
import javax.crypto.SecretKey;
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

    private final JwtProperties jwtProperties;

    private final SecretKey jwtSigningKey;

    public RefreshAccessTokenCommandHandler(
            TokenRepository tokenRepository, JwtProperties jwtProperties, SecretKey jwtSigningKey) {
        this.tokenRepository = tokenRepository;
        this.jwtProperties = jwtProperties;
        this.jwtSigningKey = jwtSigningKey;
    }

    @Override
    public RefreshAccessTokenResponse handle(RefreshAccessTokenCommand command) {
        var token = command.token();

        TokenEntity refreshTokenEntity;
        try {
            refreshTokenEntity = tokenRepository.findByToken(command.token(), TokenType.REFRESH);

            Jwts.parser()
                    .verifyWith(jwtSigningKey)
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
        var accessTokenValidity = jwtProperties.accessTokenValidity();
        var accessToken = new TokenEntity(TokenType.ACCESS, accessTokenValidity, userEntity, jwtSigningKey);

        tokenRepository.save(accessToken);
        return new RefreshAccessTokenResponse(accessToken.getToken());
    }
}
