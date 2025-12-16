package vn.hanu.fit.ati.sandra.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDateTime;

public class FutureOrPresentLocalDateTimeValidator
    implements ConstraintValidator<FutureOrPresentLocalDateTime, LocalDateTime> {
    @Override
    public boolean isValid(LocalDateTime value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // @NotNull handles null
        }
        return !value.isBefore(LocalDateTime.now());
    }
}
