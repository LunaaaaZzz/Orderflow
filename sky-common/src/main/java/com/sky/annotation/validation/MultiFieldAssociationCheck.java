package com.sky.annotation.validation;

import com.sky.validator.MultiFieldAssociationCheckValidator;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MultiFieldAssociationCheckValidator.class) // The validator class must be specified
@Repeatable(MultiFieldAssociationCheck.List.class) // Container for repeated annotations
public @interface MultiFieldAssociationCheck {

    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @interface List {
        MultiFieldAssociationCheck[] value() default {};
    }

    /**
     * Condition under which to validate,must be a SpEL expression
     */
    String when();

    /**
     * Condition that must be satisfied,must be a SpEL expression
     */
    String must();

    /**
     * validation Default error message, required
     */
    String message();

    /**
     * Name of the field that gets the error
     */
    String errorField();

    /**
     * validation Validation groups
     */
    Class<?>[] groups() default {};

    /**
     * Payload
     */
    Class<? extends Payload>[] payload() default {};
}
