package com.rs2.service.authorization.controller;

import com.rs2.service.authorization.model.dto.user.request.ActivateUserCommand;
import com.rs2.service.authorization.model.dto.user.request.LoginUserCommand;
import com.rs2.service.authorization.model.dto.user.request.RegisterUserCommand;
import com.rs2.service.authorization.model.dto.user.response.LoginUserResponse;
import com.rs2.service.authorization.model.dto.user.response.RegisterUserResponse;
import com.rs2.service.authorization.utilities.validation.group.UserValidation;
import com.rs2.service.core.cqrs.CommandExecutor;
import com.rs2.service.core.rest.dto.RestResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

@Tag(name = "Users", description = "User registration and activation endpoints")
interface UserControllerDocumentation {

    @Operation(
            operationId = "registerUser",
            summary = "Create user",
            description = "Creates a new user with applying RegisterValidation group to ensure security.")
    @ApiResponse(responseCode = "200", description = "User created successfully")
    RestResponse<RegisterUserResponse> registerUser(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "User creation payload.",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = RegisterUserCommand.class)))
            RegisterUserCommand command);

    @Operation(
            operationId = "activateUser",
            summary = "Activate user",
            description = "Activates a registered user.")
    @ApiResponse(responseCode = "200", description = "User activated successfully")
    String activateUser(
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
@RequestMapping(path = "/v1/users", produces = MediaType.APPLICATION_JSON_VALUE)
public class UserController implements UserControllerDocumentation {

    private final CommandExecutor cExecutor;

    @Autowired
    public UserController(CommandExecutor cExecutor) {
        this.cExecutor = cExecutor;
    }

    @PostMapping(
            path = "/registration",
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<RegisterUserResponse> registerUser(
            @Validated(UserValidation.class)
            @RequestBody RegisterUserCommand command) {
        var response = cExecutor.execute(command);
        return new RestResponse<>(response);
    }

    @GetMapping(
            path = "/activation",
            produces = MediaType.TEXT_HTML_VALUE)
    public String activateUser(
            @RequestParam("token") String token) {
        var text = cExecutor.execute(new ActivateUserCommand(token));
        return "<h1>%s</h1>".formatted(text);
    }

    @PostMapping(
            path = "/login",
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public RestResponse<LoginUserResponse> loginUser(
            @Validated(UserValidation.class)
            @RequestBody LoginUserCommand command) {
        var response = cExecutor.execute(command);
        return new RestResponse<>(response);
    }
}
