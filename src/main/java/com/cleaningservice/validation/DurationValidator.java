package com.cleaningservice.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Set;

public class DurationValidator implements ConstraintValidator<ValidDuration, Integer> {

    private static final Set<Integer> VALID = Set.of(2, 4);
    private boolean allowNull;

    @Override
    public void initialize(ValidDuration annotation) {
        this.allowNull = annotation.allowNull();
    }

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        if (value == null) {
            return allowNull;
        }
        return VALID.contains(value);
    }
}
