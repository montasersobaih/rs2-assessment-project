package com.rs2.service.authorization.model.dto.user.request;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.rs2.service.authorization.model.AccountSchema;
import com.rs2.service.authorization.model.Role;
import com.rs2.service.authorization.model.dto.user.response.RegisterUserResponse;
import com.rs2.service.core.cqrs.Command;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 05-12-2026
 * @since 1.0.0
 */

@Schema(name = "RegisterUserCommand", description = "Payload for creating a user.")
public class RegisterUserCommand extends AccountSchema implements Command<RegisterUserResponse> {

    @Override
    @JsonIgnore
    public UUID getId() {
        return super.getId();
    }

    @Override
    @JsonIgnore
    public Boolean getActivated() {
        return super.getActivated();
    }

    @Override
    @JsonIgnore
    public Role getRole() {
        return super.getRole();
    }

    @Override
    @JacksonInject("defaultRole")
    public void setRole(Role role) {
        super.setRole(role);
    }

    @Override
    @JsonIgnore
    public Instant getCreatedAt() {
        return super.getCreatedAt();
    }

    @Override
    @JsonIgnore
    public Instant getUpdatedAt() {
        return super.getUpdatedAt();
    }
}
