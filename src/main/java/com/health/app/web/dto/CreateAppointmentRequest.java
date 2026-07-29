package com.health.app.web.dto;

import java.time.LocalDateTime;

public record CreateAppointmentRequest(
        String patientName,
        String patientPhone,
        LocalDateTime appointmentTime,
        int doctorId,
        String notes
) {}
