package com.rs2.service.authorization.service.handler.command.user;

import com.rs2.service.authorization.exception.UsernameIsAlreadyTakenException;
import com.rs2.service.authorization.exception.translator.ExceptionTranslator;
import com.rs2.service.authorization.model.TokenType;
import com.rs2.service.authorization.model.dto.user.request.RegisterUserCommand;
import com.rs2.service.authorization.model.dto.user.response.RegisterUserResponse;
import com.rs2.service.authorization.model.entity.AccountEntity;
import com.rs2.service.authorization.model.entity.TokenEntity;
import com.rs2.service.authorization.repository.AccountRepository;
import com.rs2.service.authorization.repository.TokenRepository;
import com.rs2.service.core.cqrs.CommandHandler;
import com.rs2.service.core.exception.BaseException;
import com.rs2.service.core.exception.datasource.DuplicateEntryException;
import com.rs2.service.core.exception.technical.TechnicalException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

@Service
public final class RegisterUserCommandHandler implements CommandHandler<RegisterUserCommand, RegisterUserResponse> {

    private final AccountRepository accountRepository;

    private final TokenRepository tokenRepository;

    private final PasswordEncoder pEncoder;

    public RegisterUserCommandHandler(
            AccountRepository accountRepository, TokenRepository tokenRepository, PasswordEncoder pEncoder) {
        this.accountRepository = accountRepository;
        this.tokenRepository = tokenRepository;
        this.pEncoder = pEncoder;
    }

    @Override
    public RegisterUserResponse handle(RegisterUserCommand command) {
        var userEntity = command.mapTo(AccountEntity.class);
        var encryptedPassword = pEncoder.encode(userEntity.getPassword());
        userEntity.setPassword(encryptedPassword);

        try {
            accountRepository.save(userEntity);
        } catch (RuntimeException ex) {
            var tException = ExceptionTranslator.translate(ex);

            if (tException instanceof DuplicateEntryException) {
                tException = new UsernameIsAlreadyTakenException();
            }

            throw tException;
        }

        var createdAt = Instant.now();
        var activationToken = new TokenEntity(
                generateActivationToken(),
                TokenType.ACTIVATION,
                createdAt,
                Instant.now().plusSeconds(900),
                userEntity
        );

        try {
            tokenRepository.save(activationToken);
        } catch (RuntimeException ex) {
            throw ExceptionTranslator.translate(ex);
        }

        return new RegisterUserResponse(activationToken.getToken());
    }

    private String generateActivationToken() {
        byte[] tokenBytes = new byte[32];
        new SecureRandom().nextBytes(tokenBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
        return HexFormat.of().formatHex(rawToken.getBytes(StandardCharsets.UTF_8));
    }
}
