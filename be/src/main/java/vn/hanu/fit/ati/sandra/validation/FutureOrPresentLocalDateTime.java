// src/main/java/vn/hanu/fit/ati/sandra/validation/FutureOrPresentLocalDateTime.java
package vn.hanu.fit.ati.sandra.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = FutureOrPresentLocalDateTimeValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface FutureOrPresentLocalDateTime {
    String message() default "Reminder time must not be in the past";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
