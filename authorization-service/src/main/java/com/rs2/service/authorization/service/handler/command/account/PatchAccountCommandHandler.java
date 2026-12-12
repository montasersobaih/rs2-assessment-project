package com.rs2.service.authorization.service.handler.command.account;

import com.rs2.service.authorization.model.dto.account.request.PatchAccountCommand;
import com.rs2.service.authorization.repository.AccountRepository;
import com.rs2.service.core.cqrs.CommandHandler;
import jakarta.transaction.Transactional;
import java.util.Optional;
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
public class PatchAccountCommandHandler implements CommandHandler<PatchAccountCommand, Void> {

    private final AccountRepository repository;

    private final PasswordEncoder pEncoder;

    public PatchAccountCommandHandler(AccountRepository repository, PasswordEncoder pEncoder) {
        this.repository = repository;
        this.pEncoder = pEncoder;
    }

    @Override
    @Transactional
    public Void handle(PatchAccountCommand command) {
        var entity = repository.findBy("id", command.getId(), true);

        Optional.ofNullable(command.getUsername()).ifPresent(entity::setUsername);
        Optional.ofNullable(command.getPassword()).map(pEncoder::encode).ifPresent(entity::setPassword);
        Optional.ofNullable(command.getRole()).ifPresent(entity::setRole);
        Optional.ofNullable(command.getActivated()).ifPresent(entity::setActivated);

        return null;
    }
}
