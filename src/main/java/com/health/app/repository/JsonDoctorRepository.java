package com.health.app.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.health.app.model.HealthProfessional;
import com.health.app.util.JsonUtil;

import java.io.File;
import java.util.*;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class JsonDoctorRepository implements DoctorRepository {

    private final File dataFile;
    private final List<HealthProfessional> doctors;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public JsonDoctorRepository(String filePath) {
        this.dataFile = new File(filePath);
        this.doctors = new ArrayList<>(JsonUtil.readFromFile(dataFile, new TypeReference<>() {}));
    }

    @Override
    public List<HealthProfessional> findAll() {
        lock.readLock().lock();
        try {
            return new ArrayList<>(doctors);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public Optional<HealthProfessional> findById(int id) {
        lock.readLock().lock();
        try {
            return doctors.stream()
                    .filter(d -> d.getId() == id)
                    .findFirst();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public List<HealthProfessional> findBySpecialty(String specialty) {
        lock.readLock().lock();
        try {
            return doctors.stream()
                    .filter(d -> d.getSpecialty().equalsIgnoreCase(specialty))
                    .toList();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void save(HealthProfessional doctor) {
        lock.writeLock().lock();
        try {
            doctors.removeIf(d -> d.getId() == doctor.getId());
            doctors.add(doctor);
            persist();
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public void saveAll(List<HealthProfessional> doctors) {
        lock.writeLock().lock();
        try {
            for (HealthProfessional doctor : doctors) {
                this.doctors.removeIf(d -> d.getId() == doctor.getId());
                this.doctors.add(doctor);
            }
            persist();
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public boolean deleteById(int id) {
        lock.writeLock().lock();
        try {
            boolean removed = doctors.removeIf(d -> d.getId() == id);
            if (removed) {
                persist();
            }
            return removed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public boolean existsById(int id) {
        lock.readLock().lock();
        try {
            return doctors.stream().anyMatch(d -> d.getId() == id);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void clear() {
        lock.writeLock().lock();
        try {
            doctors.clear();
            persist();
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void persist() {
        JsonUtil.writeToFile(dataFile, doctors);
    }
}
