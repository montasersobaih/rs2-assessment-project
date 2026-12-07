package com.rs2.service.transactionledger.service.handler.command.account;

import com.rs2.service.core.cqrs.CommandHandler;
import com.rs2.service.core.exception.datasource.RecordNotFoundException;
import com.rs2.service.transactionledger.exception.translator.ExceptionTranslator;
import com.rs2.service.transactionledger.model.dto.transaction.request.GetTransactionCommand;
import com.rs2.service.transactionledger.model.dto.transaction.response.GetTransactionResponse;
import com.rs2.service.transactionledger.repository.TransactionRepository;
import org.springframework.stereotype.Service;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

@Service
public final class GetTransactionCommandHandler implements CommandHandler<GetTransactionCommand, GetTransactionResponse> {

    private final TransactionRepository repository;

    public GetTransactionCommandHandler(TransactionRepository repository) {
        this.repository = repository;
    }

    @Override
    public GetTransactionResponse handle(GetTransactionCommand command) {
        try {
            var entity = repository.findBy("id", command.transactionId(), command.userId());
            return entity.mapTo(GetTransactionResponse.class);
        } catch (RuntimeException ex) {
            throw ExceptionTranslator.translate(ex);
        }
    }
}