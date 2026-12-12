package com.rs2.service.authorization.model;

import com.rs2.service.authorization.validation.group.UserValidation;
import com.rs2.service.core.exception.technical.TechnicalException;
import com.rs2.service.core.validation.group.Full;
import com.rs2.service.core.validation.group.Partial;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.beanutils.BeanUtils;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.deser.jdk.StringDeserializer;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 04-12-2026
 * @since 1.0.0
 */

interface AccountSchemaPropertyDeserialization {

    @JsonDeserialize(
            using = StringDeserializer.class)
    String getPassword();
}

interface AccountSchemaValidation extends AccountSchemaPropertyDeserialization {

    UUID getId();

    @NotNull(
            groups = {Full.class, UserValidation.class})
    @NotEmpty(
            groups = {Full.class, Partial.class, UserValidation.class})
    @NotBlank(
            groups = {Full.class, Partial.class, UserValidation.class})
    @Pattern(
            groups = {Full.class, Partial.class, UserValidation.class},
            regexp = "[a-z]+")
    @Size(
            groups = {Full.class, Partial.class, UserValidation.class},
            max = 20,
            message = "exception.validation.size.max")
    String getUsername();

    @NotNull(
            groups = {Full.class, UserValidation.class})
    @NotBlank(
            groups = {Full.class, Partial.class, UserValidation.class})
    @Size(
            groups = {Full.class, Partial.class, UserValidation.class},
            min = 8,
            message = "exception.validation.size.min")
    String getPassword();

    @NotNull(
            groups = Full.class)
    Boolean getActivated();

    @NotNull(
            groups = Full.class)
    Role getRole();
}

@Data
@NoArgsConstructor
public abstract class AccountSchema implements AccountSchemaValidation, Serializable {

    private UUID id;

    private String username;

    private String password;

    private Boolean activated;

    private Role role;

    private Instant createdAt;

    private Instant updatedAt;

    protected AccountSchema(UUID id, String username, Role role, Instant createdAt) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.createdAt = createdAt;
    }

    protected AccountSchema(AccountSchema schema) {
        try {
            BeanUtils.copyProperties(this, schema);
        } catch (IllegalAccessException | InvocationTargetException exception) {
            exception.printStackTrace();
        }
    }

    public static boolean isActivated(AccountSchema accountSchema) {
        return Optional.ofNullable(accountSchema.getActivated()).orElse(false);
    }

    public <T extends AccountSchema> T mapTo(Class<T> cls) {
        T object;

        try {
            object = cls.getDeclaredConstructor().newInstance();
            BeanUtils.copyProperties(object, this);
        } catch (ReflectiveOperationException ex) {
            throw new TechnicalException(ex);
        }

        return object;
    }
}
