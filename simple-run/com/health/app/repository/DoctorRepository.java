package com.health.app.repository;

import com.health.app.model.HealthProfessional;
import java.util.*;
import java.util.stream.Collectors;

public class DoctorRepository {

    private final List<HealthProfessional> doctors = new ArrayList<>();

    public List<HealthProfessional> findAll() {
        return new ArrayList<>(doctors);
    }

    public Optional<HealthProfessional> findById(int id) {
        return doctors.stream().filter(d -> d.getId() == id).findFirst();
    }

    public List<HealthProfessional> findBySpecialty(String specialty) {
        return doctors.stream()
                .filter(d -> d.getSpecialty().equalsIgnoreCase(specialty))
                .collect(Collectors.toList());
    }

    public void save(HealthProfessional doctor) {
        doctors.removeIf(d -> d.getId() == doctor.getId());
        doctors.add(doctor);
    }

    public boolean deleteById(int id) {
        return doctors.removeIf(d -> d.getId() == id);
    }

    public boolean existsById(int id) {
        return doctors.stream().anyMatch(d -> d.getId() == id);
    }

    public void clear() {
        doctors.clear();
    }
}
