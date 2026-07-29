package com.health.app.cli;

import com.health.app.exception.ValidationException;
import com.health.app.model.Appointment;
import com.health.app.model.HealthProfessional;
import com.health.app.service.AppointmentService;
import com.health.app.service.DoctorService;
import com.health.app.service.ReportService;
import com.health.app.util.BackupManager;
import com.health.app.util.CsvExporter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class MenuSystem {

    private static final Logger logger = LoggerFactory.getLogger(MenuSystem.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final ReportService reportService;
    private final BackupManager backupManager;
    private final Scanner scanner;
    private boolean running = true;

    public MenuSystem(DoctorService doctorService, AppointmentService appointmentService,
                      ReportService reportService, BackupManager backupManager) {
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
        this.reportService = reportService;
        this.backupManager = backupManager;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("============================================");
        System.out.println("   Health Professional Management System");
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
        System.out.println("6. Data Export");
        System.out.println("7. Backup & Restore");
        System.out.println("8. Initialize Sample Data");
        System.out.println("9. Clear All Data");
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
            case "6" -> dataExportMenu();
            case "7" -> backupRestoreMenu();
            case "8" -> initializeData();
            case "9" -> clearAllData();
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

    private void dataExportMenu() {
        while (true) {
            System.out.println();
            System.out.println("--- Data Export ---");
            System.out.println("1. Export Doctors to CSV");
            System.out.println("2. Export Appointments to CSV");
            System.out.println("3. Back to Main Menu");
            System.out.println("-------------------");

            String choice = readLine("Enter your choice: ");
            switch (choice.trim()) {
                case "1" -> exportDoctorsCsv();
                case "2" -> exportAppointmentsCsv();
                case "3" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void backupRestoreMenu() {
        while (true) {
            System.out.println();
            System.out.println("--- Backup & Restore ---");
            System.out.println("1. Create Backup");
            System.out.println("2. List Backups");
            System.out.println("3. Restore from Backup");
            System.out.println("4. Back to Main Menu");
            System.out.println("------------------------");

            String choice = readLine("Enter your choice: ");
            switch (choice.trim()) {
                case "1" -> createBackup();
                case "2" -> listBackups();
                case "3" -> restoreBackup();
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
            TablePrinter.printDoctors(doctors);
        }
    }

    private void searchDoctorsByDepartment() {
        String dept = readLine("Search department (partial match): ");
        List<HealthProfessional> doctors = doctorService.findDoctorsByDepartment(dept);
        if (doctors.isEmpty()) {
            System.out.println("No doctors found.");
        } else {
            TablePrinter.printDoctors(doctors);
        }
    }

    private void findDoctorsBySpecialty() {
        String specialty = readLine("Specialty (General Practice / Cardiology): ");
        List<HealthProfessional> doctors = doctorService.findDoctorsBySpecialty(specialty);
        if (doctors.isEmpty()) {
            System.out.println("No doctors found for this specialty.");
        } else {
            TablePrinter.printDoctors(doctors);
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
                TablePrinter.printAppointments(appointments);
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
                TablePrinter.printAppointments(appointments);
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
            TablePrinter.printAppointments(appointments);
        }
    }

    private void viewAllDoctors() {
        List<HealthProfessional> doctors = doctorService.listAllDoctorsSorted(
                Comparator.comparing(HealthProfessional::getId));
        if (doctors.isEmpty()) {
            System.out.println("No doctors registered.");
        } else {
            TablePrinter.printDoctors(doctors);
        }
    }

    private void viewAllAppointments() {
        List<Appointment> appointments = appointmentService.listAllAppointmentsSorted(
                Comparator.comparing(Appointment::getAppointmentTime));
        if (appointments.isEmpty()) {
            System.out.println("No appointments scheduled.");
        } else {
            TablePrinter.printAppointments(appointments);
        }
    }

    private void exportDoctorsCsv() {
        try {
            String filename = readLine("Output filename (e.g., doctors.csv): ");
            File file = new File(System.getProperty("user.dir"), filename);
            CsvExporter.exportDoctors(file, doctorService.listAllDoctors());
            System.out.println("Exported to: " + file.getAbsolutePath());
        } catch (Exception e) {
            System.out.println("Export failed: " + e.getMessage());
        }
    }

    private void exportAppointmentsCsv() {
        try {
            String filename = readLine("Output filename (e.g., appointments.csv): ");
            File file = new File(System.getProperty("user.dir"), filename);
            CsvExporter.exportAppointments(file, appointmentService.listAllAppointments());
            System.out.println("Exported to: " + file.getAbsolutePath());
        } catch (Exception e) {
            System.out.println("Export failed: " + e.getMessage());
        }
    }

    private void createBackup() {
        try {
            File backupDir = backupManager.backup();
            System.out.println("Backup created at: " + backupDir.getName());
        } catch (Exception e) {
            System.out.println("Backup failed: " + e.getMessage());
        }
    }

    private void listBackups() {
        List<File> backups = backupManager.listBackups();
        if (backups.isEmpty()) {
            System.out.println("No backups found.");
        } else {
            System.out.println("Available backups:");
            backups.forEach(b -> System.out.println("  " + b.getName()));
        }
    }

    private void restoreBackup() {
        List<File> backups = backupManager.listBackups();
        if (backups.isEmpty()) {
            System.out.println("No backups available.");
            return;
        }
        System.out.println("Available backups:");
        for (int i = 0; i < backups.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + backups.get(i).getName());
        }
        try {
            int choice = Integer.parseInt(readLine("Select backup number: "));
            if (choice < 1 || choice > backups.size()) {
                System.out.println("Invalid selection.");
                return;
            }
            String confirm = readLine("This will overwrite current data. Continue? (yes/no): ");
            if (confirm.equalsIgnoreCase("yes")) {
                backupManager.restore(backups.get(choice - 1));
                System.out.println("Restore completed. Please restart the application.");
                running = false;
            } else {
                System.out.println("Restore cancelled.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
        } catch (Exception e) {
            System.out.println("Restore failed: " + e.getMessage());
        }
    }

    private void initializeData() {
        doctorService.initializeSampleData();
        appointmentService.initializeSampleData(doctorService);
        System.out.println("Sample data initialized.");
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

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
