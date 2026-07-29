package com.health.app.service;

import com.health.app.model.Appointment;
import com.health.app.model.Cardiologist;
import com.health.app.model.GeneralPractitioner;
import com.health.app.model.HealthProfessional;
import com.health.app.repository.AppointmentRepository;
import com.health.app.repository.DoctorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportService {

    private static final Logger logger = LoggerFactory.getLogger(ReportService.class);
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    public ReportService(DoctorRepository doctorRepository, AppointmentRepository appointmentRepository) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public String generateDoctorSummary() {
        List<HealthProfessional> doctors = doctorRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("=== Doctor Summary Report ===\n");
        sb.append("Total Doctors: ").append(doctors.size()).append("\n");

        long gpCount = doctors.stream().filter(d -> d instanceof GeneralPractitioner).count();
        long cardCount = doctors.stream().filter(d -> d instanceof Cardiologist).count();

        sb.append("  General Practitioners: ").append(gpCount).append("\n");
        sb.append("  Cardiologists: ").append(cardCount).append("\n");

        if (!doctors.isEmpty()) {
            sb.append("\nDoctors by Department:\n");
            Map<String, Long> byDept = doctors.stream()
                    .collect(Collectors.groupingBy(HealthProfessional::getDepartment, Collectors.counting()));
            byDept.forEach((dept, count) -> sb.append("  ").append(dept).append(": ").append(count).append("\n"));
        }
        sb.append("=============================\n");
        return sb.toString();
    }

    public String generateAppointmentSummary() {
        List<Appointment> appointments = appointmentRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("=== Appointment Summary Report ===\n");
        sb.append("Total Appointments: ").append(appointments.size()).append("\n");

        Map<Appointment.AppointmentStatus, Long> byStatus = appointments.stream()
                .collect(Collectors.groupingBy(Appointment::getStatus, Collectors.counting()));

        sb.append("\nBy Status:\n");
        for (Appointment.AppointmentStatus status : Appointment.AppointmentStatus.values()) {
            long count = byStatus.getOrDefault(status, 0L);
            sb.append("  ").append(status).append(": ").append(count).append("\n");
        }

        if (!appointments.isEmpty()) {
            sb.append("\nUpcoming Appointments (Next 7 Days):\n");
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime nextWeek = now.plusDays(7);
            List<Appointment> upcoming = appointments.stream()
                    .filter(a -> a.getStatus() == Appointment.AppointmentStatus.SCHEDULED)
                    .filter(a -> !a.getAppointmentTime().isBefore(now) && !a.getAppointmentTime().isAfter(nextWeek))
                    .sorted(Comparator.comparing(Appointment::getAppointmentTime))
                    .collect(Collectors.toList());

            if (upcoming.isEmpty()) {
                sb.append("  None\n");
            } else {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                for (Appointment a : upcoming) {
                    String doctorName = a.getSelectedDoctor() != null ? a.getSelectedDoctor().getName() : "Unassigned";
                    sb.append("  ").append(a.getAppointmentTime().format(formatter))
                      .append(" - ").append(a.getPatientName())
                      .append(" with Dr. ").append(doctorName)
                      .append("\n");
                }
            }
        }
        sb.append("==================================\n");
        return sb.toString();
    }

    public String generateDoctorWorkloadReport() {
        List<HealthProfessional> doctors = doctorRepository.findAll();
        List<Appointment> appointments = appointmentRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("=== Doctor Workload Report ===\n");

        Map<Integer, Map<Appointment.AppointmentStatus, Long>> statsByDoctor = appointments.stream()
                .filter(a -> a.getSelectedDoctor() != null)
                .collect(Collectors.groupingBy(
                        a -> a.getSelectedDoctor().getId(),
                        Collectors.groupingBy(Appointment::getStatus, Collectors.counting())));

        for (HealthProfessional doctor : doctors) {
            Map<Appointment.AppointmentStatus, Long> stats = statsByDoctor.getOrDefault(doctor.getId(), Map.of());
            long scheduled = stats.getOrDefault(Appointment.AppointmentStatus.SCHEDULED, 0L);
            long completed = stats.getOrDefault(Appointment.AppointmentStatus.COMPLETED, 0L);
            long cancelled = stats.getOrDefault(Appointment.AppointmentStatus.CANCELLED, 0L);

            sb.append(String.format("  %-20s | Scheduled: %2d | Completed: %2d | Cancelled: %2d\n",
                    doctor.getName(), scheduled, completed, cancelled));
        }
        sb.append("==============================\n");
        return sb.toString();
    }

    public List<Map<String, Object>> getDoctorReports() {
        List<HealthProfessional> doctors = doctorRepository.findAll();
        List<Appointment> appointments = appointmentRepository.findAll();
        return doctors.stream().map(d -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", d.getName());
            m.put("department", d.getDepartment());
            m.put("appointmentCount", appointments.stream()
                    .filter(a -> a.getSelectedDoctor() != null && a.getSelectedDoctor().getId() == d.getId())
                    .count());
            return m;
        }).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getAppointmentReports() {
        List<Appointment> appointments = appointmentRepository.findAll();
        return Arrays.stream(Appointment.AppointmentStatus.values()).map(s -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("status", s.name());
            m.put("count", appointments.stream().filter(a -> a.getStatus() == s).count());
            return m;
        }).collect(Collectors.toList());
    }

    public List<Map<String, Object>> getWorkloadReports() {
        List<HealthProfessional> doctors = doctorRepository.findAll();
        List<Appointment> appointments = appointmentRepository.findAll();
        Map<Integer, Long> countByDoctor = appointments.stream()
                .filter(a -> a.getSelectedDoctor() != null)
                .collect(Collectors.groupingBy(a -> a.getSelectedDoctor().getId(), Collectors.counting()));
        return doctors.stream()
                .sorted(Comparator.comparingLong(
                        (HealthProfessional d) -> countByDoctor.getOrDefault(d.getId(), 0L)).reversed())
                .map(d -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("name", d.getName());
                    m.put("workload", countByDoctor.getOrDefault(d.getId(), 0L));
                    return m;
                }).collect(Collectors.toList());
    }

    public void printDoctorSummary() {
        String report = generateDoctorSummary();
        System.out.println(report);
        logger.info("Generated doctor summary report");
    }

    public void printAppointmentSummary() {
        String report = generateAppointmentSummary();
        System.out.println(report);
        logger.info("Generated appointment summary report");
    }

    public void printDoctorWorkloadReport() {
        String report = generateDoctorWorkloadReport();
        System.out.println(report);
        logger.info("Generated doctor workload report");
    }
}
