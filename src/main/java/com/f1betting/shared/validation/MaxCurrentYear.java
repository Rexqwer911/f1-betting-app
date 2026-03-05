package com.f1betting.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = MaxCurrentYearValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface MaxCurrentYear {

    String message() default "Year must not be in the future";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

