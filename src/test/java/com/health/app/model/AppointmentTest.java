package com.health.app.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentTest {

    @Test
    void testAppointmentCreation() {
        GeneralPractitioner gp = new GeneralPractitioner(1, "Dr. Test", "Family", true);
        LocalDateTime time = LocalDateTime.now().plusDays(1);
        Appointment appointment = new Appointment("John Doe", "0412345678", time, gp);

        assertEquals("John Doe", appointment.getPatientName());
        assertEquals("0412345678", appointment.getPatientPhone());
        assertEquals(time, appointment.getAppointmentTime());
        assertEquals(gp, appointment.getSelectedDoctor());
        assertEquals(Appointment.AppointmentStatus.SCHEDULED, appointment.getStatus());
        assertNotNull(appointment.getId());
        assertFalse(appointment.getId().isEmpty());
    }

    @Test
    void testAppointmentStatusTransition() {
        GeneralPractitioner gp = new GeneralPractitioner(1, "Dr. Test", "Family", true);
        Appointment appointment = new Appointment("John Doe", "0412345678", LocalDateTime.now().plusDays(1), gp);

        assertEquals(Appointment.AppointmentStatus.SCHEDULED, appointment.getStatus());
        appointment.setStatus(Appointment.AppointmentStatus.COMPLETED);
        assertEquals(Appointment.AppointmentStatus.COMPLETED, appointment.getStatus());
    }

    @Test
    void testAppointmentEquals() {
        GeneralPractitioner gp = new GeneralPractitioner(1, "Dr. Test", "Family", true);
        Appointment a1 = new Appointment("John", "0412345678", LocalDateTime.now().plusDays(1), gp);
        Appointment a2 = new Appointment("Jane", "0423456789", LocalDateTime.now().plusDays(2), gp);

        a2.setId(a1.getId());
        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());
    }

    @Test
    void testAppointmentNotEquals() {
        GeneralPractitioner gp = new GeneralPractitioner(1, "Dr. Test", "Family", true);
        Appointment a1 = new Appointment("John", "0412345678", LocalDateTime.now().plusDays(1), gp);
        Appointment a2 = new Appointment("Jane", "0423456789", LocalDateTime.now().plusDays(2), gp);

        assertNotEquals(a1, a2);
    }
}
