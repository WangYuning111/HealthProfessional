package com.health.app.repository;

import com.health.app.model.Appointment;
import java.util.*;
import java.util.stream.Collectors;

public class AppointmentRepository {

    private final List<Appointment> appointments = new ArrayList<>();

    public List<Appointment> findAll() {
        return new ArrayList<>(appointments);
    }

    public Optional<Appointment> findById(String id) {
        return appointments.stream().filter(a -> a.getId().equals(id)).findFirst();
    }

    public List<Appointment> findByPatientPhone(String phone) {
        return appointments.stream().filter(a -> a.getPatientPhone().equals(phone)).collect(Collectors.toList());
    }

    public List<Appointment> findByDoctorId(int doctorId) {
        return appointments.stream()
                .filter(a -> a.getSelectedDoctor() != null && a.getSelectedDoctor().getId() == doctorId)
                .collect(Collectors.toList());
    }

    public List<Appointment> findByStatus(Appointment.AppointmentStatus status) {
        return appointments.stream().filter(a -> a.getStatus() == status).collect(Collectors.toList());
    }

    public void save(Appointment appointment) {
        appointments.removeIf(a -> a.getId().equals(appointment.getId()));
        appointments.add(appointment);
    }

    public boolean deleteById(String id) {
        return appointments.removeIf(a -> a.getId().equals(id));
    }

    public void clear() {
        appointments.clear();
    }
}
