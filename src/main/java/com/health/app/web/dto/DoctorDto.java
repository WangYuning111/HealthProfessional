package com.health.app.web.dto;

public record DoctorDto(
        int id,
        String name,
        String department,
        String specialty,
        String type,
        String extra
) {}
