package com.health.app.util;

import com.health.app.exception.ValidationException;
import com.health.app.model.Appointment;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

public class Validator {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^(\\+?\\d{1,3}[-.\\s]?)?\\d{10,11}$|^(0\\d{9,10})$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\p{L}\\s.'-]{2,50}$");

    private Validator() {}

    public static void validateNotNull(Object value, String fieldName) {
        if (value == null) {
            throw new ValidationException(fieldName + " cannot be null.");
        }
    }

    public static void validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be empty.");
        }
    }

    public static void validatePhone(String phone) {
        validateNotEmpty(phone, "Phone number");
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new ValidationException("Invalid phone number format: " + phone + ". Expected 10-11 digits.");
        }
    }

    public static void validateName(String name) {
        validateNotEmpty(name, "Name");
        if (!NAME_PATTERN.matcher(name).matches()) {
            throw new ValidationException("Invalid name format: " + name + ". Use 2-50 letters, spaces, hyphens or apostrophes.");
        }
    }

    public static void validateDoctorId(int id) {
        if (id <= 0) {
            throw new ValidationException("Doctor ID must be positive. Provided: " + id);
        }
    }

    public static void validateAppointmentTime(LocalDateTime time) {
        if (time == null) {
            throw new ValidationException("Appointment time cannot be null.");
        }
        if (time.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Appointment time cannot be in the past: " + time);
        }
    }

    public static void validateAppointment(Appointment appointment) {
        validateNotNull(appointment, "Appointment");
        validateName(appointment.getPatientName());
        validatePhone(appointment.getPatientPhone());
        validateAppointmentTime(appointment.getAppointmentTime());
        validateNotNull(appointment.getSelectedDoctor(), "Selected doctor");
        validateDoctorId(appointment.getSelectedDoctor().getId());
    }
}
