package com.health.app.repository;

import com.health.app.model.HealthProfessional;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository {
    List<HealthProfessional> findAll();
    Optional<HealthProfessional> findById(int id);
    List<HealthProfessional> findBySpecialty(String specialty);
    void save(HealthProfessional doctor);
    void saveAll(List<HealthProfessional> doctors);
    boolean deleteById(int id);
    boolean existsById(int id);
    void clear();
}
