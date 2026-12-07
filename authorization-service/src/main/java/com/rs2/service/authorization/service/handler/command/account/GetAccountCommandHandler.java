package com.rs2.service.authorization.service.handler.command.account;

import com.rs2.service.authorization.exception.translator.ExceptionTranslator;
import com.rs2.service.authorization.model.dto.account.request.GetAccountCommand;
import com.rs2.service.authorization.model.dto.account.response.GetAccountResponse;
import com.rs2.service.authorization.repository.AccountRepository;
import com.rs2.service.core.cqrs.CommandHandler;
import org.springframework.stereotype.Service;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

@Service
public final class GetAccountCommandHandler implements CommandHandler<GetAccountCommand, GetAccountResponse> {

    private final AccountRepository repository;

    public GetAccountCommandHandler(AccountRepository repository) {
        this.repository = repository;
    }

    @Override
    public GetAccountResponse handle(GetAccountCommand command) {
        // return repository.findBy("id", command.id(), true).mapTo(GetAccountResponse.class);
        try {
            var entity = repository.findBy("id", command.id(), true);
            return new GetAccountResponse() {{
                setId(entity.getId());
                setUsername(entity.getUsername());
                setActivated(entity.isActivated());
                setRole(entity.getRole());
                setCreatedAt(entity.getCreatedAt());
                setUpdatedAt(entity.getUpdatedAt());
            }};
        } catch (RuntimeException ex) {
            throw ExceptionTranslator.translate(ex);
        }
    }
}