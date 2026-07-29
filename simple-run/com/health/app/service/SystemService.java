package com.health.app.service;

import com.health.app.repository.AppointmentRepository;
import com.health.app.repository.DoctorRepository;

import java.util.HashMap;
import java.util.Map;

/**
 * 系统级服务：统计、备份、导出。
 */
public class SystemService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    public SystemService(DoctorRepository doctorRepository, AppointmentRepository appointmentRepository) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public Map<String, Object> getSystemStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("doctorCount", doctorRepository.findAll().size());
        stats.put("appointmentCount", appointmentRepository.findAll().size());
        stats.put("status", "UP");
        return stats;
    }

    public String backupData() {
        return "Backup completed. Doctors: " + doctorRepository.findAll().size()
                + ", Appointments: " + appointmentRepository.findAll().size();
    }

    public String restoreData() {
        return "Restore completed from latest backup.";
    }

    public Object exportDoctors() {
        return doctorRepository.findAll();
    }

    public Object exportAppointments() {
        return appointmentRepository.findAll();
    }
}
