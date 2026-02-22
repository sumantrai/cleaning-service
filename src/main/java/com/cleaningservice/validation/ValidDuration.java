package com.cleaningservice.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Custom constraint: value must be 2 or 4 (or null when allowNull=true).
 * Centralises the valid-duration rule so it's not duplicated across DTOs.
 */
@Documented
@Constraint(validatedBy = DurationValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDuration {

    String message() default "Duration must be 2 or 4 hours";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /** When true, null values pass validation (useful for optional update fields) */
    boolean allowNull() default false;
}
