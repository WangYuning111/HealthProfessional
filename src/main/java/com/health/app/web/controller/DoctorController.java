package com.health.app.web.controller;

import com.health.app.model.Cardiologist;
import com.health.app.model.GeneralPractitioner;
import com.health.app.model.HealthProfessional;
import com.health.app.service.DoctorService;
import com.health.app.web.dto.ApiResponse;
import com.health.app.web.dto.CreateDoctorRequest;
import com.health.app.web.dto.DoctorDto;
import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class DoctorController {
    private static final Logger logger = LoggerFactory.getLogger(DoctorController.class);
    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    public void getAll(Context ctx) {
        List<DoctorDto> list = doctorService.listAllDoctors().stream().map(this::toDto).toList();
        ctx.json(ApiResponse.ok(list));
    }

    public void getById(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        HealthProfessional doctor = doctorService.findDoctorById(id)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
        ctx.json(ApiResponse.ok(toDto(doctor)));
    }

    public void getBySpecialty(Context ctx) {
        String specialty = ctx.pathParam("specialty");
        List<DoctorDto> list = doctorService.findDoctorsBySpecialty(specialty).stream().map(this::toDto).toList();
        ctx.json(ApiResponse.ok(list));
    }

    public void create(Context ctx) {
        CreateDoctorRequest req = ctx.bodyAsClass(CreateDoctorRequest.class);
        if (req.name() == null || req.name().trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (req.department() == null || req.department().trim().isEmpty()) {
            throw new IllegalArgumentException("Department is required");
        }
        if (req.specialty() == null || req.specialty().trim().isEmpty()) {
            throw new IllegalArgumentException("Specialty is required");
        }
        if (req.type() == null || req.type().trim().isEmpty()) {
            throw new IllegalArgumentException("Type is required (GP or CARDIOLOGIST)");
        }

        int id = req.id() != null ? req.id() : doctorService.generateNextId();

        HealthProfessional doctor;
        if ("GP".equalsIgnoreCase(req.type())) {
            boolean family = req.familyDoctor() != null && req.familyDoctor();
            doctor = new GeneralPractitioner(id, req.name(), req.department(), family);
        } else if ("CARDIOLOGIST".equalsIgnoreCase(req.type())) {
            String cert = req.boardCertificationNumber() != null && !req.boardCertificationNumber().trim().isEmpty()
                    ? req.boardCertificationNumber() : "N/A";
            doctor = new Cardiologist(id, req.name(), req.department(), cert);
        } else {
            throw new IllegalArgumentException("Invalid type: " + req.type());
        }

        doctorService.addDoctor(doctor);
        logger.info("Created doctor: {}", doctor.getId());
        ctx.json(ApiResponse.ok("Doctor created", toDto(doctor)));
    }

    public void delete(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        doctorService.removeDoctor(id);
        logger.info("Deleted doctor: {}", id);
        ctx.json(ApiResponse.ok("Doctor deleted", null));
    }

    private DoctorDto toDto(HealthProfessional d) {
        String type = d instanceof GeneralPractitioner ? "GP" : d instanceof Cardiologist ? "Cardiologist" : "Unknown";
        String extra = "";
        if (d instanceof GeneralPractitioner gp) {
            extra = gp.isFamilyDoctor() ? "Family Doctor" : "Regular";
        } else if (d instanceof Cardiologist c) {
            extra = c.getBoardCertificationNumber();
        }
        return new DoctorDto(d.getId(), d.getName(), d.getDepartment(), d.getSpecialty(), type, extra);
    }
}
