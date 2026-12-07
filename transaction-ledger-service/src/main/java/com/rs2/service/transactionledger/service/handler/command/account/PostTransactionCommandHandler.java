package com.rs2.service.transactionledger.service.handler.command.account;

import com.rs2.service.core.cqrs.CommandHandler;
import com.rs2.service.transactionledger.exception.translator.ExceptionTranslator;
import com.rs2.service.transactionledger.model.dto.transaction.request.PostTransactionCommand;
import com.rs2.service.transactionledger.model.dto.transaction.response.PostTransactionResponse;
import com.rs2.service.transactionledger.model.entity.TransactionEntity;
import com.rs2.service.transactionledger.repository.TransactionRepository;
import org.springframework.stereotype.Service;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 05-12-2026
 * @since 1.0.0
 */

@Service
public final class PostTransactionCommandHandler implements CommandHandler<PostTransactionCommand, PostTransactionResponse> {

    private final TransactionRepository repository;

    public PostTransactionCommandHandler(TransactionRepository repository) {
        this.repository = repository;
    }

    @Override
    public PostTransactionResponse handle(PostTransactionCommand command) {
        var entity = command.mapTo(TransactionEntity.class);

        try {
            var uuid = repository.save(entity);
            return new PostTransactionResponse(uuid);
        } catch (RuntimeException ex) {
            throw ExceptionTranslator.translate(ex);
        }
    }
}
