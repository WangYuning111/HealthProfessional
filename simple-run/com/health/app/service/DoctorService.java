package com.health.app.service;

import com.health.app.exception.ValidationException;
import com.health.app.model.Cardiologist;
import com.health.app.model.GeneralPractitioner;
import com.health.app.model.HealthProfessional;
import com.health.app.repository.DoctorRepository;
import com.health.app.util.Validator;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class DoctorService {

    private final DoctorRepository repository;

    public DoctorService(DoctorRepository repository) {
        this.repository = repository;
    }

    public void addGeneralPractitioner(int id, String name, String department, boolean isFamilyDoctor) {
        Validator.validateDoctorId(id);
        Validator.validateName(name);
        Validator.validateNotEmpty(department, "Department");
        if (repository.existsById(id)) {
            throw new ValidationException("Doctor with ID " + id + " already exists.");
        }
        GeneralPractitioner gp = new GeneralPractitioner(id, name, department, isFamilyDoctor);
        repository.save(gp);
        System.out.println("[INFO] Added General Practitioner: " + gp);
    }

    public void addCardiologist(int id, String name, String department, String certification) {
        Validator.validateDoctorId(id);
        Validator.validateName(name);
        Validator.validateNotEmpty(department, "Department");
        Validator.validateNotEmpty(certification, "Board certification number");
        if (repository.existsById(id)) {
            throw new ValidationException("Doctor with ID " + id + " already exists.");
        }
        Cardiologist cardiologist = new Cardiologist(id, name, department, certification);
        repository.save(cardiologist);
        System.out.println("[INFO] Added Cardiologist: " + cardiologist);
    }

    public List<HealthProfessional> listAllDoctors() {
        return repository.findAll();
    }

    public List<HealthProfessional> listAllDoctorsSorted(Comparator<HealthProfessional> comparator) {
        return repository.findAll().stream().sorted(comparator).toList();
    }

    public Optional<HealthProfessional> findDoctorById(int id) {
        return repository.findById(id);
    }

    public int generateNextId() {
        return repository.findAll().stream()
                .mapToInt(HealthProfessional::getId)
                .max()
                .orElse(100) + 1;
    }

    public List<HealthProfessional> findDoctorsBySpecialty(String specialty) {
        return repository.findBySpecialty(specialty);
    }

    public List<HealthProfessional> findDoctorsByName(String name) {
        return repository.findAll().stream()
                .filter(d -> d.getName().toLowerCase().contains(name.toLowerCase()))
                .toList();
    }

    public List<HealthProfessional> findDoctorsByDepartment(String department) {
        return repository.findAll().stream()
                .filter(d -> d.getDepartment().toLowerCase().contains(department.toLowerCase()))
                .toList();
    }

    public boolean removeDoctor(int id) {
        boolean removed = repository.deleteById(id);
        System.out.println(removed ? "[INFO] Removed doctor with ID: " + id : "[WARN] Doctor with ID " + id + " not found.");
        return removed;
    }

    public void saveDoctor(HealthProfessional doctor) {
        Validator.validateDoctorId(doctor.getId());
        Validator.validateName(doctor.getName());
        Validator.validateNotEmpty(doctor.getDepartment(), "Department");
        if (doctor instanceof Cardiologist c) {
            Validator.validateNotEmpty(c.getBoardCertificationNumber(), "Board certification number");
        }
        repository.save(doctor);
        System.out.println("[INFO] Saved doctor: " + doctor);
    }

    public void initializeSampleData() {
        if (!repository.findAll().isEmpty()) {
            System.out.println("[INFO] Sample data already exists. Skipping initialization.");
            return;
        }
        addGeneralPractitioner(101, "Dr. Alice Smith", "Family Medicine", true);
        addGeneralPractitioner(102, "Dr. Bob Johnson", "Primary Care", false);
        addGeneralPractitioner(103, "Dr. Charlie Brown", "Community Health", true);
        addCardiologist(201, "Dr. David Wilson", "Cardiology", "CARD-12345");
        addCardiologist(202, "Dr. Eva Davis", "Cardiovascular Surgery", "CARD-67890");
    }

    public void clearAll() {
        repository.clear();
        System.out.println("[INFO] All doctors cleared.");
    }
}
