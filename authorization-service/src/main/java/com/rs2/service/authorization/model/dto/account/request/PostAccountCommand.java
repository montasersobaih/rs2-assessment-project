package com.rs2.service.authorization.model.dto.account.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.rs2.service.authorization.model.AccountSchema;
import com.rs2.service.authorization.model.Role;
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

@Schema(name = "PostAccountCommand", description = "Payload for creating an account.")
public class PostAccountCommand extends AccountSchema implements Command<UUID> {

    @Override
    @JsonIgnore
    public UUID getId() {
        return super.getId();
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

    @Override
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    public Boolean isActivated() {
        return super.isActivated();
    }

    @Override
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    public Role getRole() {
        return super.getRole();
    }
}
