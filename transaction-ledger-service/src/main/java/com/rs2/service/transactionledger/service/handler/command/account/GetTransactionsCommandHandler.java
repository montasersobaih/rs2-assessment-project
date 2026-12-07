package com.rs2.service.transactionledger.service.handler.command.account;

import com.rs2.service.core.cqrs.CommandHandler;
import com.rs2.service.core.rest.dto.Pagination;
import com.rs2.service.transactionledger.model.dto.transaction.request.GetTransactionsCommand;
import com.rs2.service.transactionledger.model.dto.transaction.response.GetTransactionResponse;
import com.rs2.service.transactionledger.model.dto.transaction.response.GetTransactionsResponse;
import com.rs2.service.transactionledger.repository.TransactionRepository;
import com.rs2.service.transactionledger.repository.criteria.DateRange;
import com.rs2.service.transactionledger.repository.criteria.SearchCriteria;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

@Service
public final class GetTransactionsCommandHandler implements CommandHandler<GetTransactionsCommand, GetTransactionsResponse> {

    private final TransactionRepository repository;

    public GetTransactionsCommandHandler(TransactionRepository repository) {
        this.repository = repository;
    }

    @Override
    public GetTransactionsResponse handle(GetTransactionsCommand command) {
        var searchCriteria = new SearchCriteria(
                prepareCreationDateRange(command),
                preparePageable(command)
        );

        var page = repository.findAll(searchCriteria, command.getUserId());

        var accounts = page.get().map(account -> account.mapTo(GetTransactionResponse.class)).toList();
        var pagination = new Pagination(page.getNumber() + 1, page.getSize(), page.getTotalElements(), page.getTotalPages());

        return new GetTransactionsResponse(accounts, pagination);
    }

    private DateRange prepareCreationDateRange(GetTransactionsCommand command) {
        DateRange creationDateRange = null;

        if (Objects.nonNull(command.getCreatedFrom()) || Objects.nonNull(command.getCreatedTo())) {
            var from = Optional
                    .ofNullable(command.getCreatedFrom())
                    .map(LocalDate::atStartOfDay)
                    .map(ld -> ld.toInstant(ZoneOffset.UTC))
                    .orElse(null);
            var to = Optional
                    .ofNullable(command.getCreatedTo())
                    .map(ld -> ld.atTime(LocalTime.of(23, 59, 59)))
                    .map(ld -> ld.toInstant(ZoneOffset.UTC))
                    .orElse(null);

            creationDateRange = new DateRange(from, to);
        }

        return creationDateRange;
    }

    private Pageable preparePageable(GetTransactionsCommand command) {
        return PageRequest.of(command.getPageNumber() - 1, command.getPageSize());
    }
}