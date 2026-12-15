package com.rs2.service.transactionledger.controller;

import com.rs2.service.core.cqrs.CommandExecutor;
import com.rs2.service.core.rest.dto.RestMetadata;
import com.rs2.service.core.rest.dto.RestResponse;
import com.rs2.service.core.security.jwt.dto.JwtVerificationResponse;
import com.rs2.service.core.validation.group.Full;
import com.rs2.service.transactionledger.model.dto.transaction.request.GetTransactionCommand;
import com.rs2.service.transactionledger.model.dto.transaction.request.GetTransactionsCommand;
import com.rs2.service.transactionledger.model.dto.transaction.request.PostTransactionCommand;
import com.rs2.service.transactionledger.model.dto.transaction.response.GetTransactionResponse;
import com.rs2.service.transactionledger.model.dto.transaction.response.GetTransactionsResponse;
import com.rs2.service.transactionledger.model.dto.transaction.response.PostTransactionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Optional;
import java.util.UUID;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 05-12-2026
 * @since 1.0.0
 */

@Tag(name = "Transactions", description = "Transactions management endpoints")
interface TransactionControllerDocumentation {

    @Operation(
            operationId = "getTransactions",
            summary = "List transactions",
            description = "Returns a page of transactions filtered by creation date.")
    @ApiResponse(responseCode = "200", description = "Transactions retrieved successfully")
    RestResponse<GetTransactionsResponse> getTransactions(
            @ParameterObject GetTransactionsCommand command,
            JwtVerificationResponse principal);

    @Operation(
            operationId = "postTransaction",
            summary = "Create transaction",
            description = "Creates a new transaction with applying PostValidation group to ensure security.")
    @ApiResponse(responseCode = "200", description = "Transaction created successfully")
    RestResponse<PostTransactionResponse> postTransaction(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Transaction creation payload.",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = PostTransactionCommand.class)))
            PostTransactionCommand command,
            JwtVerificationResponse principal);

    @Operation(
            operationId = "getTransaction",
            summary = "Get transaction details",
            description = "Retrieves an transaction using its uuid.")
    @ApiResponse(responseCode = "200", description = "Transaction retrieved successfully")
    RestResponse<GetTransactionResponse> getTransaction(
            @Parameter(
                    name = "id",
                    in = ParameterIn.PATH,
                    required = true,
                    description = "Unique identifier of the transaction to retrieve.",
                    schema = @Schema(
                            type = "string",
                            format = "uuid",
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"))
            UUID id,
            JwtVerificationResponse principal);
}

@Validated
@RestController
@ResponseStatus(HttpStatus.OK)
@RequestMapping(
        path = "/v1/transactions",
        headers = HttpHeaders.AUTHORIZATION,
        produces = MediaType.APPLICATION_JSON_VALUE)
public class TransactionController implements TransactionControllerDocumentation {

    private final CommandExecutor cExecutor;

    @Autowired
    public TransactionController(CommandExecutor cExecutor) {
        this.cExecutor = cExecutor;
    }

    @GetMapping
    public RestResponse<GetTransactionsResponse> getTransactions(
            @ModelAttribute GetTransactionsCommand command,
            @AuthenticationPrincipal JwtVerificationResponse principal) {

        Optional.of(principal)
                .map(JwtVerificationResponse::getId)
                .ifPresent(command::setUserId);

        var response = cExecutor.execute(command);
        return new RestResponse<>(response, new RestMetadata(response.pagination()));
    }

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<PostTransactionResponse> postTransaction(
            @Validated(Full.class)
            @RequestBody PostTransactionCommand command,
            @AuthenticationPrincipal JwtVerificationResponse principal) {

        Optional.of(principal)
                .map(JwtVerificationResponse::getId)
                .ifPresent(command::setUserId);

        var transactionResponse = cExecutor.execute(command);
        return new RestResponse<>(transactionResponse);
    }

    @GetMapping(
            path = "/{id}")
    public RestResponse<GetTransactionResponse> getTransaction(
            @PathVariable("id") UUID id,
            @AuthenticationPrincipal JwtVerificationResponse principal) {

        var userId = Optional
                .of(principal)
                .map(JwtVerificationResponse::getId)
                .get();

        var transaction = cExecutor.execute(new GetTransactionCommand(id, userId));
        return new RestResponse<>(transaction);
    }
}
