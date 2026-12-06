package com.rs2.service.authorization.service.handler.command.account;

import com.rs2.service.authorization.model.dto.account.request.GetAccountsCommand;
import com.rs2.service.authorization.model.dto.account.response.GetAccountResponse;
import com.rs2.service.authorization.model.dto.account.response.GetAccountsResponse;
import com.rs2.service.authorization.repository.AccountRepository;
import com.rs2.service.authorization.repository.criteria.AccountSearchCriteria;
import com.rs2.service.authorization.repository.criteria.DateRange;
import com.rs2.service.core.cqrs.CommandHandler;
import com.rs2.service.core.rest.dto.Pagination;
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
public final class GetAccountsCommandHandler implements CommandHandler<GetAccountsCommand, GetAccountsResponse> {

    private final AccountRepository repository;

    public GetAccountsCommandHandler(AccountRepository repository) {
        this.repository = repository;
    }

    @Override
    public GetAccountsResponse handle(GetAccountsCommand command) {
        var searchCriteria = new AccountSearchCriteria(
                prepareCreationDateRange(command),
                preparePageable(command)
        );

        var page = repository.findAll(searchCriteria, true);

        var accounts = page.get().map(account -> account.mapTo(GetAccountResponse.class)).toList();
        var pagination = new Pagination(page.getNumber() + 1, page.getSize(), page.getTotalElements(), page.getTotalPages());

        return new GetAccountsResponse(accounts, pagination);
    }

    private DateRange prepareCreationDateRange(GetAccountsCommand command) {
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

    private Pageable preparePageable(GetAccountsCommand command) {
        return PageRequest.of(command.getPageNumber() - 1, command.getPageSize());
    }
}