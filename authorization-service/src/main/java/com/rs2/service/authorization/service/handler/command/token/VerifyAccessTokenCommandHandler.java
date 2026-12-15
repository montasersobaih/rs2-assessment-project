package com.rs2.service.authorization.service.handler.command.token;

import com.rs2.service.authorization.exception.FailedVerificationException;
import com.rs2.service.authorization.exception.translator.ExceptionTranslator;
import com.rs2.service.authorization.model.TokenType;
import com.rs2.service.authorization.model.dto.token.request.VerifyAccessTokenCommand;
import com.rs2.service.authorization.model.dto.token.response.VerifyAccessTokenResponse;
import com.rs2.service.authorization.model.entity.TokenEntity;
import com.rs2.service.authorization.repository.TokenRepository;
import com.rs2.service.core.cqrs.CommandHandler;
import com.rs2.service.core.exception.business.RecordNotFoundException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.UnsupportedJwtException;
import java.util.List;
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
public final class VerifyAccessTokenCommandHandler
        implements CommandHandler<VerifyAccessTokenCommand, VerifyAccessTokenResponse> {

    private final TokenRepository tokenRepository;

    private final SecretKey jwtSigningKey;

    public VerifyAccessTokenCommandHandler(TokenRepository tokenRepository, SecretKey jwtSigningKey) {
        this.tokenRepository = tokenRepository;
        this.jwtSigningKey = jwtSigningKey;
    }

    @Override
    public VerifyAccessTokenResponse handle(VerifyAccessTokenCommand command) {
        var token = command.token();

        TokenEntity tokenEntity;
        try {
            tokenEntity = tokenRepository.findByToken(command.token(), TokenType.ACCESS);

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

        var account = tokenEntity.getAccount();
        return new VerifyAccessTokenResponse(
                account.getId(),
                account.getUsername(),
                List.of("ROLE_".concat(account.getRole().name()))
        );
    }
}
