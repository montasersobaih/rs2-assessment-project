package com.rs2.service.authorization.service.handler.command.account;

import com.rs2.service.authorization.exception.UsernameIsAlreadyTakenException;
import com.rs2.service.authorization.exception.translator.ExceptionTranslator;
import com.rs2.service.authorization.model.dto.account.request.PostAccountCommand;
import com.rs2.service.authorization.model.entity.AccountEntity;
import com.rs2.service.authorization.repository.AccountRepository;
import com.rs2.service.core.cqrs.CommandHandler;
import com.rs2.service.core.exception.datasource.DuplicateEntryException;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 05-12-2026
 * @since 1.0.0
 */

@Service
public final class PostAccountCommandHandler implements CommandHandler<PostAccountCommand, UUID> {

    private final AccountRepository repository;

    private final PasswordEncoder pEncoder;

    public PostAccountCommandHandler(AccountRepository repository, PasswordEncoder pEncoder) {
        this.repository = repository;
        this.pEncoder = pEncoder;
    }

    @Override
    public UUID handle(PostAccountCommand command) {
        var entity = command.mapTo(AccountEntity.class);
        var encryptedPassword = pEncoder.encode(entity.getPassword());
        entity.setPassword(encryptedPassword);

        try {
            return repository.save(entity);
        } catch (RuntimeException ex) {
            var tException = ExceptionTranslator.translate(ex);

            if (tException instanceof DuplicateEntryException) {
                tException = new UsernameIsAlreadyTakenException();
            }

            throw tException;
        }
    }
}
