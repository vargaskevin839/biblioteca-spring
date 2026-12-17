package com.biblioteca.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Valida que un año no sea posterior al año actual. Los valores nulos se consideran válidos
 * (para exigir el dato se combina con {@code @NotNull}).
 */
@Documented
@Constraint(validatedBy = AnioNoFuturoValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface AnioNoFuturo {

    String message() default "El año no puede ser posterior al año actual";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
