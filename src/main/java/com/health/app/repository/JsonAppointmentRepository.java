package com.health.app.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.health.app.model.Appointment;
import com.health.app.util.JsonUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class JsonAppointmentRepository implements AppointmentRepository {

    private final File dataFile;
    private final List<Appointment> appointments;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public JsonAppointmentRepository(String filePath) {
        this.dataFile = new File(filePath);
        this.appointments = new ArrayList<>(JsonUtil.readFromFile(dataFile, new TypeReference<>() {}));
    }

    @Override
    public List<Appointment> findAll() {
        lock.readLock().lock();
        try {
            return new ArrayList<>(appointments);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public Optional<Appointment> findById(String id) {
        lock.readLock().lock();
        try {
            return appointments.stream()
                    .filter(a -> a.getId().equals(id))
                    .findFirst();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public List<Appointment> findByPatientPhone(String phone) {
        lock.readLock().lock();
        try {
            return appointments.stream()
                    .filter(a -> a.getPatientPhone().equals(phone))
                    .toList();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public List<Appointment> findByDoctorId(int doctorId) {
        lock.readLock().lock();
        try {
            return appointments.stream()
                    .filter(a -> a.getSelectedDoctor() != null && a.getSelectedDoctor().getId() == doctorId)
                    .toList();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public List<Appointment> findByStatus(Appointment.AppointmentStatus status) {
        lock.readLock().lock();
        try {
            return appointments.stream()
                    .filter(a -> a.getStatus() == status)
                    .toList();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void save(Appointment appointment) {
        lock.writeLock().lock();
        try {
            appointments.removeIf(a -> a.getId().equals(appointment.getId()));
            appointments.add(appointment);
            persist();
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public void saveAll(List<Appointment> appointments) {
        lock.writeLock().lock();
        try {
            for (Appointment appointment : appointments) {
                this.appointments.removeIf(a -> a.getId().equals(appointment.getId()));
                this.appointments.add(appointment);
            }
            persist();
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public boolean deleteById(String id) {
        lock.writeLock().lock();
        try {
            boolean removed = appointments.removeIf(a -> a.getId().equals(id));
            if (removed) {
                persist();
            }
            return removed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public boolean deleteByPatientPhone(String phone) {
        lock.writeLock().lock();
        try {
            boolean removed = appointments.removeIf(a -> a.getPatientPhone().equals(phone));
            if (removed) {
                persist();
            }
            return removed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public boolean existsById(String id) {
        lock.readLock().lock();
        try {
            return appointments.stream().anyMatch(a -> a.getId().equals(id));
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void clear() {
        lock.writeLock().lock();
        try {
            appointments.clear();
            persist();
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void persist() {
        JsonUtil.writeToFile(dataFile, appointments);
    }
}
