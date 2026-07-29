package com.health.app.web.dto;

public record CreateDoctorRequest(
        Integer id,
        String name,
        String department,
        String specialty,
        String type,
        Boolean familyDoctor,
        String boardCertificationNumber
) {}
