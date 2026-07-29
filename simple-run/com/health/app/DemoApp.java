package com.health.app;

import com.health.app.cli.MenuSystem;
import com.health.app.model.Appointment;
import com.health.app.model.Cardiologist;
import com.health.app.model.GeneralPractitioner;
import com.health.app.model.HealthProfessional;
import com.health.app.repository.AppointmentRepository;
import com.health.app.repository.DoctorRepository;
import com.health.app.service.AppointmentService;
import com.health.app.service.DoctorService;
import com.health.app.service.ReportService;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class DemoApp {

    public static void main(String[] args) {
        System.out.println("============================================");
        System.out.println("   Health Professional Management System");
        System.out.println("   by Yuning Wang (\u738b\u6631\u5b81)");
        System.out.println("============================================");
        System.out.println();

        DoctorRepository doctorRepository = new DoctorRepository();
        AppointmentRepository appointmentRepository = new AppointmentRepository();

        DoctorService doctorService = new DoctorService(doctorRepository);
        AppointmentService appointmentService = new AppointmentService(appointmentRepository);
        ReportService reportService = new ReportService(doctorRepository, appointmentRepository);

        // Initialize sample data
        System.out.println("[INFO] Loading sample data...");
        doctorService.initializeSampleData();
        appointmentService.initializeSampleData(doctorService);
        System.out.println();

        // Screenshot 1: Main Menu
        printSection("SCREENSHOT 1: Main Menu");
        System.out.println("--- Main Menu ---");
        System.out.println("1. Doctor Management");
        System.out.println("2. Appointment Management");
        System.out.println("3. View All Doctors");
        System.out.println("4. View All Appointments");
        System.out.println("5. Reports & Analytics");
        System.out.println("6. Clear All Data");
        System.out.println("0. Exit");
        System.out.println("-----------------");
        System.out.println();

        // Screenshot 2: View All Doctors (Table)
        printSection("SCREENSHOT 2: View All Doctors (ASCII Table)");
        printDoctorsTable(doctorService.listAllDoctorsSorted(Comparator.comparing(HealthProfessional::getId)));
        System.out.println();

        // Screenshot 3: View All Appointments (Table)
        printSection("SCREENSHOT 3: View All Appointments (ASCII Table)");
        printAppointmentsTable(appointmentService.listAllAppointmentsSorted(Comparator.comparing(Appointment::getAppointmentTime)));
        System.out.println();

        // Screenshot 4: Doctor Management Menu
        printSection("SCREENSHOT 4: Doctor Management Sub-menu");
        System.out.println("--- Doctor Management ---");
        System.out.println("1. Add General Practitioner");
        System.out.println("2. Add Cardiologist");
        System.out.println("3. Remove Doctor");
        System.out.println("4. Find Doctor by ID");
        System.out.println("5. Search Doctors by Name");
        System.out.println("6. Search Doctors by Department");
        System.out.println("7. Find Doctors by Specialty");
        System.out.println("8. Back to Main Menu");
        System.out.println("-----------------------");
        System.out.println();

        // Screenshot 5: Find Doctor by ID
        printSection("SCREENSHOT 5: Find Doctor by ID (101)");
        doctorService.findDoctorById(101).ifPresent(HealthProfessional::printDetails);
        System.out.println();

        // Screenshot 6: Appointment Management Menu
        printSection("SCREENSHOT 6: Appointment Management Sub-menu");
        System.out.println("--- Appointment Management ---");
        System.out.println("1. Create Appointment");
        System.out.println("2. Cancel Appointment by ID");
        System.out.println("3. Cancel by Phone Number");
        System.out.println("4. Complete Appointment");
        System.out.println("5. Delete Appointment");
        System.out.println("6. Update Appointment Notes");
        System.out.println("7. Find by Patient Phone");
        System.out.println("8. Find by Doctor ID");
        System.out.println("9. Find Upcoming Appointments");
        System.out.println("10. Back to Main Menu");
        System.out.println("------------------------------");
        System.out.println();

        // Screenshot 7: Reports Menu
        printSection("SCREENSHOT 7: Reports & Analytics Sub-menu");
        System.out.println("--- Reports & Analytics ---");
        System.out.println("1. Doctor Summary Report");
        System.out.println("2. Appointment Summary Report");
        System.out.println("3. Doctor Workload Report");
        System.out.println("4. Back to Main Menu");
        System.out.println("---------------------------");
        System.out.println();

        // Screenshot 8: Doctor Summary Report
        printSection("SCREENSHOT 8: Doctor Summary Report");
        reportService.printDoctorSummary();
        System.out.println();

        // Screenshot 9: Appointment Summary Report
        printSection("SCREENSHOT 9: Appointment Summary Report");
        reportService.printAppointmentSummary();
        System.out.println();

        // Screenshot 10: Doctor Workload Report
        printSection("SCREENSHOT 10: Doctor Workload Report");
        reportService.printDoctorWorkloadReport();
        System.out.println();

        // Screenshot 11: Search by Name
        printSection("SCREENSHOT 11: Search Doctors by Name 'Alice'");
        List<HealthProfessional> searchResults = doctorService.findDoctorsByName("Alice");
        if (searchResults.isEmpty()) {
            System.out.println("No doctors found.");
        } else {
            printDoctorsTable(searchResults);
        }
        System.out.println();

        // Screenshot 12: Find by Specialty
        printSection("SCREENSHOT 12: Find Doctors by Specialty 'Cardiology'");
        List<HealthProfessional> cardiology = doctorService.findDoctorsBySpecialty("Cardiology");
        if (cardiology.isEmpty()) {
            System.out.println("No doctors found for this specialty.");
        } else {
            printDoctorsTable(cardiology);
        }
        System.out.println();

        // Screenshot 13: Upcoming Appointments
        printSection("SCREENSHOT 13: Upcoming Appointments");
        List<Appointment> upcoming = appointmentService.findUpcomingAppointments();
        if (upcoming.isEmpty()) {
            System.out.println("No upcoming appointments.");
        } else {
            printAppointmentsTable(upcoming);
        }
        System.out.println();

        // Screenshot 14: Add New Doctor Demo
        printSection("SCREENSHOT 14: Adding a New Doctor");
        System.out.println("Enter your choice: 1");
        System.out.println("Doctor ID: 301");
        System.out.println("Name: Dr. Emily Chen");
        System.out.println("Department: Pediatrics");
        System.out.println("Family Doctor? (y/n): y");
        doctorService.addGeneralPractitioner(301, "Dr. Emily Chen", "Pediatrics", true);
        System.out.println("General Practitioner added successfully!");
        System.out.println();
        printDoctorsTable(doctorService.listAllDoctorsSorted(Comparator.comparing(HealthProfessional::getId)));
        System.out.println();

        // Screenshot 15: Create New Appointment Demo
        printSection("SCREENSHOT 15: Creating a New Appointment");
        System.out.println("Enter your choice: 1");
        System.out.println("Patient Name: Wang Xiaoming");
        System.out.println("Patient Phone: 13800138000");
        System.out.println("Appointment Time (yyyy-MM-dd HH:mm): 2026-07-20 09:00");
        System.out.println("Doctor ID: 101");
        doctorService.findDoctorById(101).ifPresent(d -> {
            Appointment a = appointmentService.createAppointment("Wang Xiaoming", "13800138000",
                    LocalDateTime.of(2026, 7, 20, 9, 0), d);
            System.out.println("Appointment created successfully! ID: " + a.getId());
        });
        System.out.println();
        printAppointmentsTable(appointmentService.listAllAppointmentsSorted(Comparator.comparing(Appointment::getAppointmentTime)));
        System.out.println();

        System.out.println("============================================");
        System.out.println("   Demo completed! All screenshots shown.");
        System.out.println("   Project by Yuning Wang (\u738b\u6631\u5b81)");
        System.out.println("============================================");
    }

    private static void printSection(String title) {
        System.out.println("╔══════════════════════════════════════════════════════════════════════╗");
        System.out.println("║  " + padRight(title, 66) + "║");
        System.out.println("╚══════════════════════════════════════════════════════════════════════╝");
    }

    private static void printDoctorsTable(List<HealthProfessional> doctors) {
        System.out.println("------------------------------------------------------------------------------------------------------------------------");
        System.out.println(String.format("| %-8s | %-22s | %-22s | %-18s | %-28s |", "ID", "Name", "Department", "Specialty", "Details"));
        System.out.println("------------------------------------------------------------------------------------------------------------------------");
        for (HealthProfessional doctor : doctors) {
            String extra = "";
            if (doctor instanceof GeneralPractitioner) {
                GeneralPractitioner gp = (GeneralPractitioner) doctor;
                extra = "Family Doctor: " + (gp.isFamilyDoctor() ? "Yes" : "No");
            } else if (doctor instanceof Cardiologist) {
                Cardiologist c = (Cardiologist) doctor;
                extra = "Cert: " + c.getBoardCertificationNumber();
            }
            System.out.println(String.format("| %-8d | %-22s | %-22s | %-18s | %-28s |",
                    doctor.getId(), truncate(doctor.getName(), 22), truncate(doctor.getDepartment(), 22),
                    truncate(doctor.getSpecialty(), 18), truncate(extra, 28)));
        }
        System.out.println("------------------------------------------------------------------------------------------------------------------------");
        System.out.println("Total: " + doctors.size() + " doctors");
    }

    private static void printAppointmentsTable(List<Appointment> appointments) {
        System.out.println("----------------------------------------------------------------------------------------------------------------------------------");
        System.out.println(String.format("| %-8s | %-18s | %-14s | %-18s | %-12s | %-20s |",
                "ID", "Patient", "Phone", "Time", "Status", "Doctor"));
        System.out.println("----------------------------------------------------------------------------------------------------------------------------------");
        for (Appointment a : appointments) {
            String doctorName = a.getSelectedDoctor() != null ? a.getSelectedDoctor().getName() : "N/A";
            System.out.println(String.format("| %-8s | %-18s | %-14s | %-18s | %-12s | %-20s |",
                    a.getId(), truncate(a.getPatientName(), 18), a.getPatientPhone(),
                    a.getAppointmentTime().toString().replace("T", " "),
                    a.getStatus().toString(), truncate(doctorName, 20)));
        }
        System.out.println("----------------------------------------------------------------------------------------------------------------------------------");
        System.out.println("Total: " + appointments.size() + " appointments");
    }

    private static String truncate(String s, int width) {
        if (s == null || s.length() <= width) return s != null ? s : "";
        return s.substring(0, width - 3) + "...";
    }

    private static String padRight(String s, int width) {
        if (s.length() > width) return s.substring(0, width - 3) + "...";
        return s + " ".repeat(width - s.length());
    }
}
