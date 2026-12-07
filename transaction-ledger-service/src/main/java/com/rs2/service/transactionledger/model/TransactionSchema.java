package com.rs2.service.transactionledger.model;

import com.rs2.service.core.exception.technical.TechnicalException;
import com.rs2.service.core.jackson.deserializer.StringToUpperCaseDeserializer;
import com.rs2.service.transactionledger.validation.group.PatchValidation;
import com.rs2.service.transactionledger.validation.group.PostValidation;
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
            groups = {PostValidation.class})
    @DecimalMin(
            value = "0.01",
            groups = {PostValidation.class, PatchValidation.class})
    @Digits(
            integer = 15,
            fraction = 4,
            groups = {PostValidation.class, PatchValidation.class})
    BigDecimal getAmount();

    @NotNull(
            groups = {PostValidation.class})
    @Pattern(
            regexp = "^[A-Z]{3}$",
            groups = {PostValidation.class, PatchValidation.class})
    String getCurrency();

    @NotBlank(
            groups = {PostValidation.class})
    @Size(
            max = 255,
            groups = {PostValidation.class, PatchValidation.class})
    String getDescription();

    @NotBlank(
            groups = {PostValidation.class})
    @Size(
            min = 15,
            max = 34,
            groups = {PostValidation.class, PatchValidation.class})
    @Pattern(
            regexp = "^[A-Z]{2}[0-9]{2}[A-Z0-9]+$",
            groups = {PostValidation.class, PatchValidation.class})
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
