package com.health.app.service;

import com.health.app.exception.ValidationException;
import com.health.app.model.Appointment;
import com.health.app.model.HealthProfessional;
import com.health.app.repository.AppointmentRepository;
import com.health.app.util.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class AppointmentService {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentService.class);
    private final AppointmentRepository repository;
    private final DoctorService doctorService;

    public AppointmentService(AppointmentRepository repository) {
        this(repository, null);
    }

    public AppointmentService(AppointmentRepository repository, DoctorService doctorService) {
        this.repository = repository;
        this.doctorService = doctorService;
    }

    public Appointment createAppointment(String patientName, String patientPhone, LocalDateTime time, HealthProfessional doctor) {
        Appointment appointment = new Appointment(patientName, patientPhone, time, doctor);
        Validator.validateAppointment(appointment);
        repository.save(appointment);
        logger.info("Created appointment: {}", appointment);
        return appointment;
    }

    public Appointment createAppointment(Appointment appointment) {
        Validator.validateAppointment(appointment);
        repository.save(appointment);
        logger.info("Created appointment: {}", appointment);
        return appointment;
    }

    public List<Appointment> listAllAppointments() {
        return repository.findAll();
    }

    public List<Appointment> listAllAppointmentsSorted(Comparator<Appointment> comparator) {
        return repository.findAll().stream().sorted(comparator).toList();
    }

    public List<Appointment> searchAppointments(Predicate<Appointment> predicate) {
        return repository.findAll().stream().filter(predicate).toList();
    }

    public List<Appointment> findAppointmentsByDateRange(LocalDateTime start, LocalDateTime end) {
        return repository.findAll().stream()
                .filter(a -> !a.getAppointmentTime().isBefore(start) && !a.getAppointmentTime().isAfter(end))
                .toList();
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

    public List<Appointment> findByStatus(Appointment.AppointmentStatus status) {
        return repository.findByStatus(status);
    }

    public boolean cancelAppointment(String id) {
        Optional<Appointment> opt = repository.findById(id);
        if (opt.isPresent()) {
            Appointment appointment = opt.get();
            appointment.setStatus(Appointment.AppointmentStatus.CANCELLED);
            repository.save(appointment);
            logger.info("Cancelled appointment: {}", id);
            return true;
        }
        logger.warn("Appointment not found for cancellation: {}", id);
        return false;
    }

    public boolean cancelByPhone(String phone) {
        Validator.validatePhone(phone);
        List<Appointment> appointments = repository.findByPatientPhone(phone);
        if (appointments.isEmpty()) {
            logger.warn("No appointments found for phone: {}", phone);
            return false;
        }
        appointments.forEach(a -> {
            a.setStatus(Appointment.AppointmentStatus.CANCELLED);
            repository.save(a);
        });
        logger.info("Cancelled {} appointments for phone: {}", appointments.size(), phone);
        return true;
    }

    public boolean deleteAppointment(String id) {
        boolean removed = repository.deleteById(id);
        if (removed) {
            logger.info("Deleted appointment: {}", id);
        } else {
            logger.warn("Appointment not found for deletion: {}", id);
        }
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
            logger.info("Completed appointment: {}", id);
            return true;
        }
        logger.warn("Appointment not found for completion: {}", id);
        return false;
    }

    public boolean updateNotes(String id, String notes) {
        Optional<Appointment> opt = repository.findById(id);
        if (opt.isPresent()) {
            Appointment appointment = opt.get();
            appointment.setNotes(notes);
            repository.save(appointment);
            logger.info("Updated notes for appointment: {}", id);
            return true;
        }
        return false;
    }

    public void initializeSampleData(DoctorService doctorService) {
        if (doctorService == null) {
            throw new IllegalArgumentException("DoctorService is required for sample data initialization.");
        }
        if (!repository.findAll().isEmpty()) {
            logger.info("Sample appointments already exist. Skipping initialization.");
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
        logger.info("All appointments cleared.");
    }
}
