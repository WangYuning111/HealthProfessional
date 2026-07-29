package com.health.app.service;

import com.health.app.exception.ValidationException;
import com.health.app.model.Appointment;
import com.health.app.model.GeneralPractitioner;
import com.health.app.repository.JsonAppointmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentServiceTest {

    private AppointmentService appointmentService;
    private GeneralPractitioner doctor;
    private File tempFile;

    @BeforeEach
    void setUp() throws Exception {
        tempFile = File.createTempFile("appointments_test", ".json");
        tempFile.deleteOnExit();
        JsonAppointmentRepository repository = new JsonAppointmentRepository(tempFile.getAbsolutePath());
        appointmentService = new AppointmentService(repository);
        doctor = new GeneralPractitioner(101, "Dr. Test", "Family", true);
    }

    @Test
    void createAppointment_success() {
        LocalDateTime time = LocalDateTime.now().plusDays(1);
        Appointment appointment = appointmentService.createAppointment("John Doe", "0412345678", time, doctor);

        assertNotNull(appointment.getId());
        assertEquals("John Doe", appointment.getPatientName());
        assertEquals(Appointment.AppointmentStatus.SCHEDULED, appointment.getStatus());
    }

    @Test
    void createAppointment_invalidPhone_throws() {
        LocalDateTime time = LocalDateTime.now().plusDays(1);
        assertThrows(ValidationException.class, () ->
            appointmentService.createAppointment("John", "invalid", time, doctor));
    }

    @Test
    void createAppointment_pastTime_throws() {
        LocalDateTime time = LocalDateTime.now().minusDays(1);
        assertThrows(ValidationException.class, () ->
            appointmentService.createAppointment("John", "0412345678", time, doctor));
    }

    @Test
    void cancelAppointment_success() {
        LocalDateTime time = LocalDateTime.now().plusDays(1);
        Appointment appointment = appointmentService.createAppointment("John", "0412345678", time, doctor);

        boolean cancelled = appointmentService.cancelAppointment(appointment.getId());
        assertTrue(cancelled);

        Optional<Appointment> found = appointmentService.findById(appointment.getId());
        assertTrue(found.isPresent());
        assertEquals(Appointment.AppointmentStatus.CANCELLED, found.get().getStatus());
    }

    @Test
    void cancelAppointment_notFound_returnsFalse() {
        assertFalse(appointmentService.cancelAppointment("nonexistent"));
    }

    @Test
    void completeAppointment_success() {
        LocalDateTime time = LocalDateTime.now().plusDays(1);
        Appointment appointment = appointmentService.createAppointment("John", "0412345678", time, doctor);

        boolean completed = appointmentService.completeAppointment(appointment.getId());
        assertTrue(completed);

        Optional<Appointment> found = appointmentService.findById(appointment.getId());
        assertTrue(found.isPresent());
        assertEquals(Appointment.AppointmentStatus.COMPLETED, found.get().getStatus());
    }

    @Test
    void completeAppointment_alreadyCancelled_throws() {
        LocalDateTime time = LocalDateTime.now().plusDays(1);
        Appointment appointment = appointmentService.createAppointment("John", "0412345678", time, doctor);
        appointmentService.cancelAppointment(appointment.getId());

        assertThrows(ValidationException.class, () ->
            appointmentService.completeAppointment(appointment.getId()));
    }

    @Test
    void findByPatientPhone_returnsMatching() {
        LocalDateTime time = LocalDateTime.now().plusDays(1);
        appointmentService.createAppointment("John", "0412345678", time, doctor);
        appointmentService.createAppointment("Jane", "0412345678", time.plusHours(1), doctor);
        appointmentService.createAppointment("Bob", "0499999999", time.plusHours(2), doctor);

        List<Appointment> found = appointmentService.findByPatientPhone("0412345678");
        assertEquals(2, found.size());
    }

    @Test
    void findByDoctorId_returnsMatching() {
        LocalDateTime time = LocalDateTime.now().plusDays(1);
        GeneralPractitioner doctor2 = new GeneralPractitioner(102, "Dr. Other", "Primary", false);
        appointmentService.createAppointment("John", "0412345678", time, doctor);
        appointmentService.createAppointment("Jane", "0423456789", time.plusHours(1), doctor2);

        List<Appointment> found = appointmentService.findByDoctorId(101);
        assertEquals(1, found.size());
        assertEquals("John", found.get(0).getPatientName());
    }

    @Test
    void findUpcomingAppointments_excludesPastAndCancelled() {
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        Appointment a1 = appointmentService.createAppointment("John", "0412345678", future, doctor);
        Appointment a2 = appointmentService.createAppointment("Jane", "0423456789", future.plusHours(2), doctor);
        appointmentService.cancelAppointment(a2.getId());

        List<Appointment> upcoming = appointmentService.findUpcomingAppointments();
        assertEquals(1, upcoming.size());
        assertEquals("John", upcoming.get(0).getPatientName());
    }

    @Test
    void updateNotes_success() {
        LocalDateTime time = LocalDateTime.now().plusDays(1);
        Appointment appointment = appointmentService.createAppointment("John", "0412345678", time, doctor);

        boolean updated = appointmentService.updateNotes(appointment.getId(), "Patient has allergies");
        assertTrue(updated);

        Optional<Appointment> found = appointmentService.findById(appointment.getId());
        assertTrue(found.isPresent());
        assertEquals("Patient has allergies", found.get().getNotes());
    }

    @Test
    void deleteAppointment_success() {
        LocalDateTime time = LocalDateTime.now().plusDays(1);
        Appointment appointment = appointmentService.createAppointment("John", "0412345678", time, doctor);

        boolean deleted = appointmentService.deleteAppointment(appointment.getId());
        assertTrue(deleted);
        assertTrue(appointmentService.findById(appointment.getId()).isEmpty());
    }

    @Test
    void clearAll_removesAll() {
        LocalDateTime time = LocalDateTime.now().plusDays(1);
        appointmentService.createAppointment("John", "0412345678", time, doctor);
        appointmentService.createAppointment("Jane", "0423456789", time.plusHours(1), doctor);

        appointmentService.clearAll();
        assertTrue(appointmentService.listAllAppointments().isEmpty());
    }
}
