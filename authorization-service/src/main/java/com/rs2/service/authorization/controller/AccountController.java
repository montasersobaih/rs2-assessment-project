package com.rs2.service.authorization.controller;

import com.rs2.service.authorization.model.dto.account.request.DeleteAccountCommand;
import com.rs2.service.authorization.model.dto.account.request.GetAccountCommand;
import com.rs2.service.authorization.model.dto.account.request.GetAccountsCommand;
import com.rs2.service.authorization.model.dto.account.request.PatchAccountCommand;
import com.rs2.service.authorization.model.dto.account.request.PostAccountCommand;
import com.rs2.service.authorization.model.dto.account.response.GetAccountResponse;
import com.rs2.service.authorization.model.dto.account.response.GetAccountsResponse;
import com.rs2.service.authorization.model.dto.account.response.PostAccountResponse;
import com.rs2.service.authorization.validation.group.PatchValidation;
import com.rs2.service.authorization.validation.group.PostValidation;
import com.rs2.service.core.cqrs.CommandExecutor;
import com.rs2.service.core.rest.dto.RestMetadata;
import com.rs2.service.core.rest.dto.RestResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import java.util.UUID;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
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

@Tag(name = "Accounts", description = "Account management endpoints")
interface AccountControllerDocumentation {

    @Operation(
            operationId = "getAccounts",
            summary = "List accounts",
            description = "Returns a page of accounts filtered by creation date.")
    @ApiResponse(responseCode = "200", description = "Accounts retrieved successfully")
    RestResponse<GetAccountsResponse> getAccounts(
            @ParameterObject GetAccountsCommand command);

    @Operation(
            operationId = "postAccount",
            summary = "Create account",
            description = "Creates a new account with applying PostValidation group to ensure security.")
    @ApiResponse(responseCode = "200", description = "Account created successfully")
    RestResponse<PostAccountResponse> postAccount(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Account creation payload.",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = PostAccountCommand.class)))
            PostAccountCommand command);

    @Operation(
            operationId = "getAccount",
            summary = "Get account details",
            description = "Retrieves an account using its uuid.")
    @ApiResponse(responseCode = "200", description = "Account retrieved successfully")
    RestResponse<GetAccountResponse> getAccount(
            @Parameter(
                    name = "id",
                    in = ParameterIn.PATH,
                    required = true,
                    description = "Unique identifier of the account to retrieve.",
                    schema = @Schema(
                            type = "string",
                            format = "uuid",
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"))
            UUID id);

    @Operation(
            operationId = "patchAccount",
            summary = "Update account",
            description = "Partially updates an account using the PatchValidation group.")
    @ApiResponse(responseCode = "200", description = "Account updated successfully")
    RestResponse<Void> patchAccount(
            @Parameter(
                    name = "id",
                    in = ParameterIn.PATH,
                    required = true,
                    description = "Unique identifier of the account to update.",
                    schema = @Schema(
                            type = "string",
                            format = "uuid",
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"))
            UUID id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Account update payload.",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = PatchAccountCommand.class)))
            @RequestBody PatchAccountCommand command);
}

@Validated
@RestController
@RolesAllowed({"SUPER_ADMIN"})
@ResponseStatus(HttpStatus.OK)
@RequestMapping(
        path = "/v1/accounts",
        headers = HttpHeaders.AUTHORIZATION,
        produces = MediaType.APPLICATION_JSON_VALUE)
public class AccountController implements AccountControllerDocumentation {

    private final CommandExecutor cExecutor;

    @Autowired
    public AccountController(CommandExecutor cExecutor) {
        this.cExecutor = cExecutor;
    }

    @GetMapping
    public RestResponse<GetAccountsResponse> getAccounts(
            @ModelAttribute GetAccountsCommand command) {
        var response = cExecutor.execute(command);
        return new RestResponse<>(response, new RestMetadata(response.pagination()));
    }

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<PostAccountResponse> postAccount(
            @Validated(PostValidation.class)
            @RequestBody PostAccountCommand command) {
        var id = cExecutor.execute(command);
        return new RestResponse<>(new PostAccountResponse(id));
    }

    @GetMapping(
            path = "/{id}")
    public RestResponse<GetAccountResponse> getAccount(
            @PathVariable("id") UUID id) {

        var account = cExecutor.execute(new GetAccountCommand(id));
        return new RestResponse<>(account);
    }

    @PatchMapping(
            path = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<Void> patchAccount(
            @PathVariable("id") UUID id,
            @Validated(PatchValidation.class)
            @RequestBody PatchAccountCommand command) {
        command.setId(id);
        cExecutor.execute(command);
        return new RestResponse<>((Void) null);
    }

    @DeleteMapping(
            path = "/{id}")
    public RestResponse<Void> deleteAccount(
            @PathVariable("id") UUID id) {

        cExecutor.execute(new DeleteAccountCommand(id));
        return new RestResponse<>((Void) null);
    }
}
