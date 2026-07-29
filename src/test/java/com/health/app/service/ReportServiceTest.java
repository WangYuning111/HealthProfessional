package com.health.app.service;

import com.health.app.model.Appointment;
import com.health.app.model.Cardiologist;
import com.health.app.model.GeneralPractitioner;
import com.health.app.repository.JsonAppointmentRepository;
import com.health.app.repository.JsonDoctorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ReportServiceTest {

    private ReportService reportService;
    private DoctorService doctorService;
    private AppointmentService appointmentService;
    private File doctorFile;
    private File appointmentFile;

    @BeforeEach
    void setUp() throws Exception {
        doctorFile = File.createTempFile("doctors_report", ".json");
        appointmentFile = File.createTempFile("appointments_report", ".json");
        doctorFile.deleteOnExit();
        appointmentFile.deleteOnExit();

        JsonDoctorRepository doctorRepo = new JsonDoctorRepository(doctorFile.getAbsolutePath());
        JsonAppointmentRepository appointmentRepo = new JsonAppointmentRepository(appointmentFile.getAbsolutePath());

        doctorService = new DoctorService(doctorRepo);
        appointmentService = new AppointmentService(appointmentRepo);
        reportService = new ReportService(doctorRepo, appointmentRepo);
    }

    @Test
    void generateDoctorSummary_withDoctors() {
        doctorService.addGeneralPractitioner(101, "Dr. A", "Family", true);
        doctorService.addCardiologist(201, "Dr. B", "Cardiology", "CARD-1");

        String summary = reportService.generateDoctorSummary();
        assertTrue(summary.contains("Total Doctors: 2"));
        assertTrue(summary.contains("General Practitioners: 1"));
        assertTrue(summary.contains("Cardiologists: 1"));
    }

    @Test
    void generateDoctorSummary_noDoctors() {
        String summary = reportService.generateDoctorSummary();
        assertTrue(summary.contains("Total Doctors: 0"));
    }

    @Test
    void generateAppointmentSummary_withAppointments() {
        doctorService.addGeneralPractitioner(101, "Dr. A", "Family", true);
        GeneralPractitioner doctor = (GeneralPractitioner) doctorService.findDoctorById(101).get();

        LocalDateTime time = LocalDateTime.now().plusDays(1);
        Appointment a1 = appointmentService.createAppointment("John", "0412345678", time, doctor);
        Appointment a2 = appointmentService.createAppointment("Jane", "0423456789", time.plusHours(1), doctor);
        appointmentService.cancelAppointment(a2.getId());

        String summary = reportService.generateAppointmentSummary();
        assertTrue(summary.contains("Total Appointments: 2"));
        assertTrue(summary.contains("SCHEDULED: 1"));
        assertTrue(summary.contains("CANCELLED: 1"));
    }

    @Test
    void generateDoctorWorkloadReport() {
        doctorService.addGeneralPractitioner(101, "Dr. A", "Family", true);
        doctorService.addCardiologist(201, "Dr. B", "Cardiology", "CARD-1");
        GeneralPractitioner gp = (GeneralPractitioner) doctorService.findDoctorById(101).get();
        Cardiologist card = (Cardiologist) doctorService.findDoctorById(201).get();

        LocalDateTime time = LocalDateTime.now().plusDays(1);
        appointmentService.createAppointment("John", "0412345678", time, gp);
        appointmentService.createAppointment("Jane", "0423456789", time.plusHours(1), gp);
        appointmentService.createAppointment("Bob", "0434567890", time.plusHours(2), card);

        String report = reportService.generateDoctorWorkloadReport();
        assertTrue(report.contains("Dr. A"));
        assertTrue(report.contains("Dr. B"));
        assertTrue(report.contains("2"));
        assertTrue(report.contains("1"));
    }

    @Test
    void printDoctorSummary_doesNotThrow() {
        assertDoesNotThrow(() -> reportService.printDoctorSummary());
    }

    @Test
    void printAppointmentSummary_doesNotThrow() {
        assertDoesNotThrow(() -> reportService.printAppointmentSummary());
    }

    @Test
    void printDoctorWorkloadReport_doesNotThrow() {
        assertDoesNotThrow(() -> reportService.printDoctorWorkloadReport());
    }
}
