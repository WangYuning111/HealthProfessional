package com.health.app.cli;

import com.health.app.exception.ValidationException;
import com.health.app.model.Appointment;
import com.health.app.model.Cardiologist;
import com.health.app.model.GeneralPractitioner;
import com.health.app.model.HealthProfessional;
import com.health.app.service.AppointmentService;
import com.health.app.service.DoctorService;
import com.health.app.service.ReportService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class MenuSystem {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final ReportService reportService;
    private final Scanner scanner;
    private boolean running = true;

    public MenuSystem(DoctorService doctorService, AppointmentService appointmentService, ReportService reportService) {
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
        this.reportService = reportService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("============================================");
        System.out.println("   Health Professional Management System");
        System.out.println("   by Yuning Wang (王昱宁)");
        System.out.println("============================================");
        System.out.println();

        doctorService.initializeSampleData();
        appointmentService.initializeSampleData(doctorService);

        while (running) {
            printMainMenu();
            String choice = readLine("Enter your choice: ");
            handleMainMenu(choice);
        }

        System.out.println("Thank you for using the Health Professional Management System. Goodbye!");
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("--- Main Menu ---");
        System.out.println("1. Doctor Management");
        System.out.println("2. Appointment Management");
        System.out.println("3. View All Doctors");
        System.out.println("4. View All Appointments");
        System.out.println("5. Reports & Analytics");
        System.out.println("6. Clear All Data");
        System.out.println("0. Exit");
        System.out.println("-----------------");
    }

    private void handleMainMenu(String choice) {
        switch (choice.trim()) {
            case "1" -> doctorManagementMenu();
            case "2" -> appointmentManagementMenu();
            case "3" -> viewAllDoctors();
            case "4" -> viewAllAppointments();
            case "5" -> reportsMenu();
            case "6" -> clearAllData();
            case "0" -> running = false;
            default -> System.out.println("Invalid choice. Please try again.");
        }
    }

    private void doctorManagementMenu() {
        while (true) {
            System.out.println();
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

            String choice = readLine("Enter your choice: ");
            switch (choice.trim()) {
                case "1" -> addGeneralPractitioner();
                case "2" -> addCardiologist();
                case "3" -> removeDoctor();
                case "4" -> findDoctorById();
                case "5" -> searchDoctorsByName();
                case "6" -> searchDoctorsByDepartment();
                case "7" -> findDoctorsBySpecialty();
                case "8" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void appointmentManagementMenu() {
        while (true) {
            System.out.println();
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

            String choice = readLine("Enter your choice: ");
            switch (choice.trim()) {
                case "1" -> createAppointment();
                case "2" -> cancelAppointmentById();
                case "3" -> cancelByPhone();
                case "4" -> completeAppointment();
                case "5" -> deleteAppointment();
                case "6" -> updateAppointmentNotes();
                case "7" -> findByPatientPhone();
                case "8" -> findByDoctorId();
                case "9" -> findUpcomingAppointments();
                case "10" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void reportsMenu() {
        while (true) {
            System.out.println();
            System.out.println("--- Reports & Analytics ---");
            System.out.println("1. Doctor Summary Report");
            System.out.println("2. Appointment Summary Report");
            System.out.println("3. Doctor Workload Report");
            System.out.println("4. Back to Main Menu");
            System.out.println("---------------------------");

            String choice = readLine("Enter your choice: ");
            switch (choice.trim()) {
                case "1" -> reportService.printDoctorSummary();
                case "2" -> reportService.printAppointmentSummary();
                case "3" -> reportService.printDoctorWorkloadReport();
                case "4" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void addGeneralPractitioner() {
        try {
            int id = Integer.parseInt(readLine("Doctor ID: "));
            String name = readLine("Name: ");
            String dept = readLine("Department: ");
            boolean family = readLine("Family Doctor? (y/n): ").trim().equalsIgnoreCase("y");
            doctorService.addGeneralPractitioner(id, name, dept, family);
            System.out.println("General Practitioner added successfully!");
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format. Please enter a number.");
        } catch (ValidationException e) {
            System.out.println("Validation error: " + e.getMessage());
        }
    }

    private void addCardiologist() {
        try {
            int id = Integer.parseInt(readLine("Doctor ID: "));
            String name = readLine("Name: ");
            String dept = readLine("Department: ");
            String cert = readLine("Board Certification Number: ");
            doctorService.addCardiologist(id, name, dept, cert);
            System.out.println("Cardiologist added successfully!");
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format. Please enter a number.");
        } catch (ValidationException e) {
            System.out.println("Validation error: " + e.getMessage());
        }
    }

    private void removeDoctor() {
        try {
            int id = Integer.parseInt(readLine("Doctor ID to remove: "));
            boolean removed = doctorService.removeDoctor(id);
            System.out.println(removed ? "Doctor removed successfully." : "Doctor not found.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format.");
        }
    }

    private void findDoctorById() {
        try {
            int id = Integer.parseInt(readLine("Doctor ID: "));
            Optional<HealthProfessional> doctor = doctorService.findDoctorById(id);
            doctor.ifPresentOrElse(
                HealthProfessional::printDetails,
                () -> System.out.println("Doctor not found.")
            );
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format.");
        }
    }

    private void searchDoctorsByName() {
        String name = readLine("Search name (partial match): ");
        List<HealthProfessional> doctors = doctorService.findDoctorsByName(name);
        if (doctors.isEmpty()) {
            System.out.println("No doctors found.");
        } else {
            printDoctorsTable(doctors);
        }
    }

    private void searchDoctorsByDepartment() {
        String dept = readLine("Search department (partial match): ");
        List<HealthProfessional> doctors = doctorService.findDoctorsByDepartment(dept);
        if (doctors.isEmpty()) {
            System.out.println("No doctors found.");
        } else {
            printDoctorsTable(doctors);
        }
    }

    private void findDoctorsBySpecialty() {
        String specialty = readLine("Specialty (General Practice / Cardiology): ");
        List<HealthProfessional> doctors = doctorService.findDoctorsBySpecialty(specialty);
        if (doctors.isEmpty()) {
            System.out.println("No doctors found for this specialty.");
        } else {
            printDoctorsTable(doctors);
        }
    }

    private void createAppointment() {
        try {
            String patientName = readLine("Patient Name: ");
            String phone = readLine("Patient Phone: ");
            String timeStr = readLine("Appointment Time (yyyy-MM-dd HH:mm): ");
            LocalDateTime time = LocalDateTime.parse(timeStr, TIME_FORMATTER);
            int doctorId = Integer.parseInt(readLine("Doctor ID: "));

            Optional<HealthProfessional> doctorOpt = doctorService.findDoctorById(doctorId);
            if (doctorOpt.isEmpty()) {
                System.out.println("Doctor not found.");
                return;
            }

            Appointment appointment = appointmentService.createAppointment(patientName, phone, time, doctorOpt.get());
            System.out.println("Appointment created successfully! ID: " + appointment.getId());
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Use yyyy-MM-dd HH:mm (e.g., 2024-12-25 14:30)");
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format.");
        } catch (ValidationException e) {
            System.out.println("Validation error: " + e.getMessage());
        }
    }

    private void cancelAppointmentById() {
        String id = readLine("Appointment ID: ");
        boolean cancelled = appointmentService.cancelAppointment(id);
        System.out.println(cancelled ? "Appointment cancelled." : "Appointment not found.");
    }

    private void cancelByPhone() {
        try {
            String phone = readLine("Patient Phone: ");
            boolean cancelled = appointmentService.cancelByPhone(phone);
            System.out.println(cancelled ? "Appointments cancelled." : "No appointments found.");
        } catch (ValidationException e) {
            System.out.println("Validation error: " + e.getMessage());
        }
    }

    private void completeAppointment() {
        String id = readLine("Appointment ID: ");
        try {
            boolean completed = appointmentService.completeAppointment(id);
            System.out.println(completed ? "Appointment marked as completed." : "Appointment not found.");
        } catch (ValidationException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void deleteAppointment() {
        String id = readLine("Appointment ID to delete: ");
        boolean deleted = appointmentService.deleteAppointment(id);
        System.out.println(deleted ? "Appointment deleted." : "Appointment not found.");
    }

    private void updateAppointmentNotes() {
        String id = readLine("Appointment ID: ");
        String notes = readLine("New notes: ");
        boolean updated = appointmentService.updateNotes(id, notes);
        System.out.println(updated ? "Notes updated." : "Appointment not found.");
    }

    private void findByPatientPhone() {
        try {
            String phone = readLine("Patient Phone: ");
            List<Appointment> appointments = appointmentService.findByPatientPhone(phone);
            if (appointments.isEmpty()) {
                System.out.println("No appointments found.");
            } else {
                printAppointmentsTable(appointments);
            }
        } catch (ValidationException e) {
            System.out.println("Validation error: " + e.getMessage());
        }
    }

    private void findByDoctorId() {
        try {
            int doctorId = Integer.parseInt(readLine("Doctor ID: "));
            List<Appointment> appointments = appointmentService.findByDoctorId(doctorId);
            if (appointments.isEmpty()) {
                System.out.println("No appointments found.");
            } else {
                printAppointmentsTable(appointments);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID format.");
        }
    }

    private void findUpcomingAppointments() {
        List<Appointment> appointments = appointmentService.findUpcomingAppointments();
        if (appointments.isEmpty()) {
            System.out.println("No upcoming appointments.");
        } else {
            printAppointmentsTable(appointments);
        }
    }

    private void viewAllDoctors() {
        List<HealthProfessional> doctors = doctorService.listAllDoctorsSorted(
                Comparator.comparing(HealthProfessional::getId));
        if (doctors.isEmpty()) {
            System.out.println("No doctors registered.");
        } else {
            printDoctorsTable(doctors);
        }
    }

    private void viewAllAppointments() {
        List<Appointment> appointments = appointmentService.listAllAppointmentsSorted(
                Comparator.comparing(Appointment::getAppointmentTime));
        if (appointments.isEmpty()) {
            System.out.println("No appointments scheduled.");
        } else {
            printAppointmentsTable(appointments);
        }
    }

    private void clearAllData() {
        String confirm = readLine("Are you sure? This will delete ALL data. (yes/no): ");
        if (confirm.equalsIgnoreCase("yes")) {
            appointmentService.clearAll();
            doctorService.clearAll();
            System.out.println("All data cleared.");
        } else {
            System.out.println("Operation cancelled.");
        }
    }

    private void printDoctorsTable(List<HealthProfessional> doctors) {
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

    private void printAppointmentsTable(List<Appointment> appointments) {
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

    private String truncate(String s, int width) {
        if (s == null || s.length() <= width) return s != null ? s : "";
        return s.substring(0, width - 3) + "...";
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
