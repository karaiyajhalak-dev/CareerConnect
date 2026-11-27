
package org.example.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Year;

public class PassingYearValidator
        implements ConstraintValidator<ValidPassingYear, Integer> {

    @Override
    public boolean isValid(
            Integer passingYear,
            ConstraintValidatorContext context) {

        // Allow empty values because the field is optional
        if (passingYear == null) {
            return true;
        }

        // Passing year cannot be negative
        if (passingYear < 0) {
            return false;
        }

        // Passing year cannot be in the future
        return passingYear <= Year.now().getValue();
    }
}
