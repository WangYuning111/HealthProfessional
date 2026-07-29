package com.health.app.service;

import com.health.app.model.Appointment;
import com.health.app.model.Cardiologist;
import com.health.app.model.GeneralPractitioner;
import com.health.app.model.HealthProfessional;
import com.health.app.repository.AppointmentRepository;
import com.health.app.repository.DoctorRepository;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    public ReportService(DoctorRepository doctorRepository, AppointmentRepository appointmentRepository) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public String generateDoctorSummary() {
        List<HealthProfessional> doctors = doctorRepository.findAll();
        long gpCount = doctors.stream().filter(d -> d instanceof GeneralPractitioner).count();
        long cardCount = doctors.stream().filter(d -> d instanceof Cardiologist).count();

        Map<String, Long> deptCounts = doctors.stream()
                .collect(Collectors.groupingBy(HealthProfessional::getDepartment, Collectors.counting()));

        StringBuilder sb = new StringBuilder();
        sb.append("========== Doctor Summary Report ==========\n");
        sb.append("Total Doctors: ").append(doctors.size()).append("\n");
        sb.append("  - General Practitioners: ").append(gpCount).append("\n");
        sb.append("  - Cardiologists: ").append(cardCount).append("\n");
        sb.append("Departments:\n");
        deptCounts.forEach((dept, count) -> sb.append("  - ").append(dept).append(": ").append(count).append("\n"));
        sb.append("===========================================");
        return sb.toString();
    }

    public String generateAppointmentSummary() {
        List<Appointment> appointments = appointmentRepository.findAll();
        Map<Appointment.AppointmentStatus, Long> statusCounts = appointments.stream()
                .collect(Collectors.groupingBy(Appointment::getStatus, Collectors.counting()));

        StringBuilder sb = new StringBuilder();
        sb.append("========== Appointment Summary Report ==========\n");
        sb.append("Total Appointments: ").append(appointments.size()).append("\n");
        for (Appointment.AppointmentStatus status : Appointment.AppointmentStatus.values()) {
            sb.append("  - ").append(status).append(": ")
              .append(statusCounts.getOrDefault(status, 0L)).append("\n");
        }
        sb.append("================================================");
        return sb.toString();
    }

    public String generateDoctorWorkloadReport() {
        List<HealthProfessional> doctors = doctorRepository.findAll();
        List<Appointment> appointments = appointmentRepository.findAll();
        Map<Integer, List<Appointment>> apptsByDoctor = appointments.stream()
                .filter(a -> a.getSelectedDoctor() != null)
                .collect(Collectors.groupingBy(a -> a.getSelectedDoctor().getId()));
        StringBuilder sb = new StringBuilder();
        sb.append("========== Doctor Workload Report ==========\n");

        for (HealthProfessional doctor : doctors.stream().sorted(Comparator.comparing(HealthProfessional::getId)).toList()) {
            List<Appointment> appts = apptsByDoctor.getOrDefault(doctor.getId(), List.of());
            sb.append(doctor.getName()).append(" (").append(doctor.getSpecialty()).append(")\n");
            sb.append("  Total Appointments: ").append(appts.size()).append("\n");
            if (!appts.isEmpty()) {
                sb.append("  Patients: ");
                sb.append(appts.stream().map(Appointment::getPatientName).collect(Collectors.joining(", ")));
                sb.append("\n");
            }
        }
        sb.append("============================================");
        return sb.toString();
    }

    public void printDoctorSummary() {
        System.out.println(generateDoctorSummary());
    }

    public void printAppointmentSummary() {
        System.out.println(generateAppointmentSummary());
    }

    public void printDoctorWorkloadReport() {
        System.out.println(generateDoctorWorkloadReport());
    }

    public List<Map<String, Object>> getDoctorSummaryList() {
        List<Appointment> appointments = appointmentRepository.findAll();
        return doctorRepository.findAll().stream()
                .map(d -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("name", d.getName());
                    m.put("department", d.getDepartment());
                    m.put("appointmentCount", (int) appointments.stream()
                            .filter(a -> a.getSelectedDoctor() != null && a.getSelectedDoctor().getId() == d.getId())
                            .count());
                    return m;
                })
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getAppointmentSummaryList() {
        return appointmentRepository.findAll().stream()
                .collect(Collectors.groupingBy(Appointment::getStatus, Collectors.counting()))
                .entrySet().stream()
                .map(e -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("status", e.getKey().name());
                    m.put("count", e.getValue());
                    return m;
                })
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getWorkloadReportList() {
        List<Appointment> appointments = appointmentRepository.findAll();
        Map<Integer, Long> countByDoctor = appointments.stream()
                .filter(a -> a.getSelectedDoctor() != null)
                .collect(Collectors.groupingBy(a -> a.getSelectedDoctor().getId(), Collectors.counting()));
        return doctorRepository.findAll().stream()
                .sorted(Comparator.comparingLong(
                        (HealthProfessional d) -> countByDoctor.getOrDefault(d.getId(), 0L)).reversed())
                .map(d -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("name", d.getName());
                    m.put("workload", countByDoctor.getOrDefault(d.getId(), 0L));
                    return m;
                })
                .collect(Collectors.toList());
    }
}
