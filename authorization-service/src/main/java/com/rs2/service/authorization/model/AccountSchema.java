package com.rs2.service.authorization.model;

import com.rs2.service.core.exception.technical.TechnicalException;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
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

@Data
@NoArgsConstructor
public abstract class AccountSchema implements AccountSchemaPropertyDeserialization, Serializable {

    private UUID id;

    private String username;

    private String password;

    @Getter(AccessLevel.PRIVATE)
    private Boolean activated;

    private Role role;

    private Instant createdAt;

    private Instant activatedAt;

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

    public Boolean isActivated() {
        return Optional.ofNullable(activated).orElse(false);
    }

    @SuppressWarnings("unchecked")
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
