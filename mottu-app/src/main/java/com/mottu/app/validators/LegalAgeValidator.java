package com.mottu.app.validators;

import com.mottu.app.validators.annotations.LegalAge;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;
import java.time.Period;
import java.util.Date;
import java.time.ZoneId;

public class LegalAgeValidator implements ConstraintValidator<LegalAge, Date> {

    @Override
    public boolean isValid(Date dateBirth, ConstraintValidatorContext context) {
        if (dateBirth == null) {
            return true;
        }

        LocalDate birthLocalDate = dateBirth.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        return Period.between(birthLocalDate, LocalDate.now()).getYears() >= 18;
    }
}