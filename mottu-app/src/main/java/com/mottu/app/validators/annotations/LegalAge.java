package com.mottu.app.validators.annotations;

import com.mottu.app.validators.LegalAgeValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = LegalAgeValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface LegalAge {
    String message() default "O cliente deve ser maior de idade!";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}