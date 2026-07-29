package com.health.app.service;

import com.health.app.exception.ValidationException;
import com.health.app.model.Appointment;
import com.health.app.model.HealthProfessional;
import com.health.app.repository.AppointmentRepository;
import com.health.app.util.Validator;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class AppointmentService {

    private final AppointmentRepository repository;

    public AppointmentService(AppointmentRepository repository) {
        this.repository = repository;
    }

    public Appointment createAppointment(String patientName, String patientPhone, LocalDateTime time, HealthProfessional doctor) {
        Appointment appointment = new Appointment(patientName, patientPhone, time, doctor);
        Validator.validateAppointment(appointment);
        repository.save(appointment);
        System.out.println("[INFO] Created appointment: " + appointment);
        return appointment;
    }

    public List<Appointment> listAllAppointments() {
        return repository.findAll();
    }

    public List<Appointment> listAllAppointmentsSorted(Comparator<Appointment> comparator) {
        return repository.findAll().stream().sorted(comparator).toList();
    }

    public List<Appointment> findUpcomingAppointments() {
        LocalDateTime now = LocalDateTime.now();
        return repository.findAll().stream()
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.SCHEDULED)
                .filter(a -> a.getAppointmentTime().isAfter(now))
                .sorted(Comparator.comparing(Appointment::getAppointmentTime))
                .toList();
    }

    public Optional<Appointment> findById(String id) {
        return repository.findById(id);
    }

    public List<Appointment> findByPatientPhone(String phone) {
        Validator.validatePhone(phone);
        return repository.findByPatientPhone(phone);
    }

    public List<Appointment> findByDoctorId(int doctorId) {
        return repository.findByDoctorId(doctorId);
    }

    public boolean cancelAppointment(String id) {
        Optional<Appointment> opt = repository.findById(id);
        if (opt.isPresent()) {
            Appointment appointment = opt.get();
            appointment.setStatus(Appointment.AppointmentStatus.CANCELLED);
            repository.save(appointment);
            System.out.println("[INFO] Cancelled appointment: " + id);
            return true;
        }
        System.out.println("[WARN] Appointment not found for cancellation: " + id);
        return false;
    }

    public boolean cancelByPhone(String phone) {
        Validator.validatePhone(phone);
        List<Appointment> appointments = repository.findByPatientPhone(phone);
        if (appointments.isEmpty()) {
            System.out.println("[WARN] No appointments found for phone: " + phone);
            return false;
        }
        appointments.forEach(a -> {
            a.setStatus(Appointment.AppointmentStatus.CANCELLED);
            repository.save(a);
        });
        System.out.println("[INFO] Cancelled " + appointments.size() + " appointments for phone: " + phone);
        return true;
    }

    public boolean deleteAppointment(String id) {
        boolean removed = repository.deleteById(id);
        System.out.println(removed ? "[INFO] Deleted appointment: " + id : "[WARN] Appointment not found for deletion: " + id);
        return removed;
    }

    public boolean completeAppointment(String id) {
        Optional<Appointment> opt = repository.findById(id);
        if (opt.isPresent()) {
            Appointment appointment = opt.get();
            if (appointment.getStatus() != Appointment.AppointmentStatus.SCHEDULED) {
                throw new ValidationException("Cannot complete appointment. Current status: " + appointment.getStatus());
            }
            appointment.setStatus(Appointment.AppointmentStatus.COMPLETED);
            repository.save(appointment);
            System.out.println("[INFO] Completed appointment: " + id);
            return true;
        }
        System.out.println("[WARN] Appointment not found for completion: " + id);
        return false;
    }

    public boolean updateNotes(String id, String notes) {
        Optional<Appointment> opt = repository.findById(id);
        if (opt.isPresent()) {
            Appointment appointment = opt.get();
            appointment.setNotes(notes);
            repository.save(appointment);
            System.out.println("[INFO] Updated notes for appointment: " + id);
            return true;
        }
        return false;
    }

    public void initializeSampleData(DoctorService doctorService) {
        if (!repository.findAll().isEmpty()) {
            System.out.println("[INFO] Sample appointments already exist. Skipping initialization.");
            return;
        }
        doctorService.findDoctorById(101).ifPresent(d ->
            createAppointment("John Smith", "0412345678", LocalDateTime.now().plusDays(1).withHour(10).withMinute(0), d));
        doctorService.findDoctorById(102).ifPresent(d ->
            createAppointment("Mary Johnson", "0423456789", LocalDateTime.now().plusDays(2).withHour(14).withMinute(30), d));
        doctorService.findDoctorById(201).ifPresent(d ->
            createAppointment("Robert Brown", "0434567890", LocalDateTime.now().plusDays(1).withHour(11).withMinute(15), d));
        doctorService.findDoctorById(202).ifPresent(d ->
            createAppointment("Lisa Davis", "0445678901", LocalDateTime.now().plusDays(3).withHour(15).withMinute(45), d));
    }

    public void clearAll() {
        repository.clear();
        System.out.println("[INFO] All appointments cleared.");
    }
}
