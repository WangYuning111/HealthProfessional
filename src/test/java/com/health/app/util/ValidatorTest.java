package com.health.app.util;

import com.health.app.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {

    @Test
    void validateNotNull_passesForNonNull() {
        assertDoesNotThrow(() -> Validator.validateNotNull("value", "field"));
    }

    @Test
    void validateNotNull_throwsForNull() {
        assertThrows(ValidationException.class, () -> Validator.validateNotNull(null, "field"));
    }

    @Test
    void validateNotEmpty_passesForValidString() {
        assertDoesNotThrow(() -> Validator.validateNotEmpty("hello", "field"));
    }

    @Test
    void validateNotEmpty_throwsForEmptyString() {
        assertThrows(ValidationException.class, () -> Validator.validateNotEmpty("", "field"));
    }

    @Test
    void validatePhone_passesForValidPhone() {
        assertDoesNotThrow(() -> Validator.validatePhone("0412345678"));
        assertDoesNotThrow(() -> Validator.validatePhone("+61 412 345 678"));
    }

    @Test
    void validatePhone_throwsForInvalidPhone() {
        assertThrows(ValidationException.class, () -> Validator.validatePhone("abc"));
        assertThrows(ValidationException.class, () -> Validator.validatePhone("123"));
    }

    @Test
    void validateName_passesForValidName() {
        assertDoesNotThrow(() -> Validator.validateName("John Doe"));
        assertDoesNotThrow(() -> Validator.validateName("Mary-Jane O'Brien"));
    }

    @Test
    void validateName_throwsForInvalidName() {
        assertThrows(ValidationException.class, () -> Validator.validateName(""));
        assertThrows(ValidationException.class, () -> Validator.validateName("A"));
    }

    @Test
    void validateDoctorId_passesForPositiveId() {
        assertDoesNotThrow(() -> Validator.validateDoctorId(1));
    }

    @Test
    void validateDoctorId_throwsForZeroOrNegative() {
        assertThrows(ValidationException.class, () -> Validator.validateDoctorId(0));
        assertThrows(ValidationException.class, () -> Validator.validateDoctorId(-1));
    }

    @Test
    void validateAppointmentTime_passesForFutureTime() {
        assertDoesNotThrow(() -> Validator.validateAppointmentTime(LocalDateTime.now().plusMinutes(1)));
    }

    @Test
    void validateAppointmentTime_throwsForPastTime() {
        assertThrows(ValidationException.class, () -> Validator.validateAppointmentTime(LocalDateTime.now().minusMinutes(1)));
    }
}
