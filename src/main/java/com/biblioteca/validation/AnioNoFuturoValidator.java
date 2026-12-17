package com.biblioteca.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Year;

/** Lógica de la validación {@link AnioNoFuturo}. */
public class AnioNoFuturoValidator implements ConstraintValidator<AnioNoFuturo, Integer> {

    @Override
    public boolean isValid(Integer anio, ConstraintValidatorContext context) {
        return anio == null || anio <= Year.now().getValue();
    }
}
