package com.health.app.web.controller;

import com.health.app.model.Appointment;
import com.health.app.model.HealthProfessional;
import com.health.app.service.AppointmentService;
import com.health.app.service.DoctorService;
import com.health.app.web.dto.ApiResponse;
import com.health.app.web.dto.CreateAppointmentRequest;
import com.health.app.web.dto.UpdateNotesRequest;
import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

public class AppointmentController {
    private static final Logger logger = LoggerFactory.getLogger(AppointmentController.class);
    private final AppointmentService appointmentService;
    private final DoctorService doctorService;

    public AppointmentController(AppointmentService appointmentService, DoctorService doctorService) {
        this.appointmentService = appointmentService;
        this.doctorService = doctorService;
    }

    public void getAll(Context ctx) {
        List<Appointment> list = appointmentService.listAllAppointments();
        ctx.json(ApiResponse.ok(list));
    }

    public void create(Context ctx) {
        CreateAppointmentRequest req = ctx.bodyAsClass(CreateAppointmentRequest.class);
        HealthProfessional doctor = doctorService.findDoctorById(req.doctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
        Appointment appointment = new Appointment(req.patientName(), req.patientPhone(), req.appointmentTime(), doctor, req.notes());
        appointmentService.createAppointment(appointment);
        logger.info("Created appointment: {}", appointment.getId());
        ctx.json(ApiResponse.ok("Appointment created", appointment));
    }

    public void cancel(Context ctx) {
        String id = ctx.pathParam("id");
        appointmentService.cancelAppointment(id);
        logger.info("Cancelled appointment: {}", id);
        ctx.json(ApiResponse.ok("Appointment cancelled", null));
    }

    public void complete(Context ctx) {
        String id = ctx.pathParam("id");
        appointmentService.completeAppointment(id);
        logger.info("Completed appointment: {}", id);
        ctx.json(ApiResponse.ok("Appointment completed", null));
    }

    public void updateNotes(Context ctx) {
        String id = ctx.pathParam("id");
        UpdateNotesRequest req = ctx.bodyAsClass(UpdateNotesRequest.class);
        appointmentService.updateNotes(id, req.notes());
        logger.info("Updated notes for appointment: {}", id);
        ctx.json(ApiResponse.ok("Notes updated", null));
    }

    public void delete(Context ctx) {
        String id = ctx.pathParam("id");
        appointmentService.deleteAppointment(id);
        logger.info("Deleted appointment: {}", id);
        ctx.json(ApiResponse.ok("Appointment deleted", null));
    }
}
