package com.rs2.service.transactionledger.model;

import com.rs2.service.core.exception.technical.TechnicalException;
import com.rs2.service.core.jackson.deserializer.StringToUpperCaseDeserializer;
import com.rs2.service.core.validation.group.Full;
import com.rs2.service.core.validation.group.Partial;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.beanutils.BeanUtils;
import tools.jackson.databind.annotation.JsonDeserialize;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 04-12-2026
 * @since 1.0.0
 */

interface TransactionSchemaPropertyDeserialization {

    @JsonDeserialize(
            using = StringToUpperCaseDeserializer.class)
    String getCurrency();

    @JsonDeserialize(
            using = StringToUpperCaseDeserializer.class)
    String getIban();
}

interface TransactionSchemaValidation extends TransactionSchemaPropertyDeserialization {

    UUID getId();

    @NotNull(
            groups = {Full.class})
    @DecimalMin(
            value = "0.01",
            groups = {Full.class, Partial.class})
    @Digits(
            integer = 15,
            fraction = 4,
            groups = {Full.class, Partial.class})
    BigDecimal getAmount();

    @NotNull(
            groups = {Full.class})
    @Pattern(
            regexp = "^[A-Z]{3}$",
            groups = {Full.class, Partial.class})
    String getCurrency();

    @NotBlank(
            groups = {Full.class})
    @Size(
            max = 255,
            groups = {Full.class, Partial.class})
    String getDescription();

    @NotBlank(
            groups = {Full.class})
    @Size(
            min = 15,
            max = 34,
            groups = {Full.class, Partial.class})
    @Pattern(
            regexp = "^[A-Z]{2}[0-9]{2}[A-Z0-9]+$",
            groups = {Full.class, Partial.class})
    String getIban();
}

@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class TransactionSchema implements TransactionSchemaValidation, Serializable {

    private UUID id;

    private BigDecimal amount;

    private String currency;

    private String description;

    private String iban;

    private UUID userId;

    private Instant createdAt;

    protected TransactionSchema(TransactionSchema schema) {
        try {
            BeanUtils.copyProperties(this, schema);
        } catch (IllegalAccessException | InvocationTargetException exception) {
            exception.printStackTrace();
        }
    }

    public <T extends TransactionSchema> T mapTo(Class<T> cls) {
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
