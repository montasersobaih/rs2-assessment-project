package com.rs2.service.authorization.controller;

import com.rs2.service.authorization.model.dto.token.request.RefreshAccessTokenCommand;
import com.rs2.service.authorization.model.dto.token.request.VerifyAccessTokenCommand;
import com.rs2.service.authorization.model.dto.token.response.RefreshAccessTokenResponse;
import com.rs2.service.authorization.model.dto.token.response.VerifyAccessTokenResponse;
import com.rs2.service.core.cqrs.CommandExecutor;
import com.rs2.service.core.rest.dto.RestResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

@Tag(name = "Tokens", description = "Token verification and refreshing endpoints")
interface TokenControllerDocumentation {

    @Operation(
            operationId = "verifyAccessToken",
            summary = "Verify access token",
            description = "Verifies user's access token validity.")
    @ApiResponse(responseCode = "200", description = "Access token is verified successfully")
    RestResponse<VerifyAccessTokenResponse> verifyAccessToken(
            @Parameter(
                    name = "token",
                    in = ParameterIn.DEFAULT,
                    required = true,
                    description = "User's access token.",
                    schema = @Schema(
                            type = "string",
                            format = "token",
                            example = "a8f3c91d7e2b4f609a5c1d8e3f7b2a6c"))
            String token);

    @Operation(
            operationId = "refreshAccessToken",
            summary = "Refresh access token",
            description = "Refreshes a new access token.")
    @ApiResponse(responseCode = "200", description = "A refreshed access token is generated successfully")
    RestResponse<RefreshAccessTokenResponse> refreshAccessToken(
            @Parameter(
                    name = "token",
                    in = ParameterIn.DEFAULT,
                    required = true,
                    description = "Token of the user to activate.",
                    schema = @Schema(
                            type = "string",
                            format = "token",
                            example = "a8f3c91d7e2b4f609a5c1d8e3f7b2a6c"))
            String token);
}

@Validated
@RestController
@ResponseStatus(HttpStatus.OK)
@RequestMapping(path = "/v1/token", produces = MediaType.APPLICATION_JSON_VALUE)
public class TokenController implements TokenControllerDocumentation {

    private final CommandExecutor cExecutor;

    @Autowired
    public TokenController(CommandExecutor cExecutor) {
        this.cExecutor = cExecutor;
    }

    @PostMapping(
            path = "/verify",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public RestResponse<VerifyAccessTokenResponse> verifyAccessToken(
            @RequestParam("access_token") String token) {
        var response = cExecutor.execute(new VerifyAccessTokenCommand(token));
        return new RestResponse<>(response);
    }

    @PostMapping(
            path = "/refresh",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public RestResponse<RefreshAccessTokenResponse> refreshAccessToken(
            @RequestParam("refresh_token") String token) {
        var response = cExecutor.execute(new RefreshAccessTokenCommand(token));
        return new RestResponse<>(response);
    }
}
