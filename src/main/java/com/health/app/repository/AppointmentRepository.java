package com.health.app.repository;

import com.health.app.model.Appointment;

import java.util.List;
import java.util.Optional;

public interface AppointmentRepository {
    List<Appointment> findAll();
    Optional<Appointment> findById(String id);
    List<Appointment> findByPatientPhone(String phone);
    List<Appointment> findByDoctorId(int doctorId);
    List<Appointment> findByStatus(Appointment.AppointmentStatus status);
    void save(Appointment appointment);
    void saveAll(List<Appointment> appointments);
    boolean deleteById(String id);
    boolean deleteByPatientPhone(String phone);
    boolean existsById(String id);
    void clear();
}
