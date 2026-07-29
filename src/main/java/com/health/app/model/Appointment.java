package com.health.app.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Appointment {

    private String id;
    private String patientName;
    private String patientPhone;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime appointmentTime;

    private HealthProfessional selectedDoctor;
    private String notes;
    private AppointmentStatus status;

    public enum AppointmentStatus {
        SCHEDULED, COMPLETED, CANCELLED, NO_SHOW
    }

    public Appointment() {
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.patientName = "Unknown";
        this.patientPhone = "No phone";
        this.appointmentTime = LocalDateTime.now().plusDays(1);
        this.selectedDoctor = null;
        this.notes = "";
        this.status = AppointmentStatus.SCHEDULED;
    }

    public Appointment(String patientName, String patientPhone, LocalDateTime appointmentTime, HealthProfessional selectedDoctor) {
        this(patientName, patientPhone, appointmentTime, selectedDoctor, "");
    }

    public Appointment(String patientName, String patientPhone, LocalDateTime appointmentTime,
                       HealthProfessional selectedDoctor, String notes) {
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.patientName = patientName;
        this.patientPhone = patientPhone;
        this.appointmentTime = appointmentTime;
        this.selectedDoctor = selectedDoctor;
        this.notes = notes == null ? "" : notes;
        this.status = AppointmentStatus.SCHEDULED;
    }

    public void printAppointmentDetails() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        System.out.println("=== Appointment Details ===");
        System.out.println("  ID: " + this.id);
        System.out.println("  Patient: " + this.patientName);
        System.out.println("  Phone: " + this.patientPhone);
        System.out.println("  Time: " + this.appointmentTime.format(formatter));
        System.out.println("  Status: " + this.status);
        if (this.selectedDoctor != null) {
            System.out.println("  Doctor: " + this.selectedDoctor.getName() + " (" + this.selectedDoctor.getSpecialty() + ")");
        } else {
            System.out.println("  Doctor: Not assigned");
        }
        if (!this.notes.isEmpty()) {
            System.out.println("  Notes: " + this.notes);
        }
        System.out.println("---------------------------");
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format("Appointment{id='%s', patient='%s', time='%s', status=%s, doctor=%s}",
                id, patientName, appointmentTime.format(formatter), status,
                selectedDoctor != null ? selectedDoctor.getName() : "None");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Appointment that = (Appointment) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getPatientPhone() { return patientPhone; }
    public void setPatientPhone(String patientPhone) { this.patientPhone = patientPhone; }

    public LocalDateTime getAppointmentTime() { return appointmentTime; }
    public void setAppointmentTime(LocalDateTime appointmentTime) { this.appointmentTime = appointmentTime; }

    public HealthProfessional getSelectedDoctor() { return selectedDoctor; }
    public void setSelectedDoctor(HealthProfessional selectedDoctor) { this.selectedDoctor = selectedDoctor; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }
}
