package com.health.app.cli;

import com.health.app.model.Appointment;
import com.health.app.model.Cardiologist;
import com.health.app.model.GeneralPractitioner;
import com.health.app.model.HealthProfessional;

import java.util.List;

public class TablePrinter {

    private static final int ID_WIDTH = 8;
    private static final int NAME_WIDTH = 22;
    private static final int DEPT_WIDTH = 22;
    private static final int SPEC_WIDTH = 18;
    private static final int EXTRA_WIDTH = 28;
    private static final int PATIENT_WIDTH = 18;
    private static final int PHONE_WIDTH = 14;
    private static final int TIME_WIDTH = 18;
    private static final int STATUS_WIDTH = 12;
    private static final int DOCTOR_WIDTH = 20;
    private static final int NOTES_WIDTH = 24;

    private TablePrinter() {}

    public static void printDoctors(List<HealthProfessional> doctors) {
        if (doctors == null || doctors.isEmpty()) {
            System.out.println("No doctors to display.");
            return;
        }

        String header = formatRow("ID", ID_WIDTH, "Name", NAME_WIDTH, "Department", DEPT_WIDTH,
                "Specialty", SPEC_WIDTH, "Details", EXTRA_WIDTH);
        String separator = repeat("-", header.length());

        System.out.println(separator);
        System.out.println(header);
        System.out.println(separator);

        for (HealthProfessional doctor : doctors) {
            String extra = "";
            if (doctor instanceof GeneralPractitioner gp) {
                extra = "Family Doctor: " + (gp.isFamilyDoctor() ? "Yes" : "No");
            } else if (doctor instanceof Cardiologist c) {
                extra = "Cert: " + truncate(c.getBoardCertificationNumber(), EXTRA_WIDTH - 6);
            }

            System.out.println(formatRow(
                    String.valueOf(doctor.getId()), ID_WIDTH,
                    doctor.getName(), NAME_WIDTH,
                    doctor.getDepartment(), DEPT_WIDTH,
                    doctor.getSpecialty(), SPEC_WIDTH,
                    extra, EXTRA_WIDTH
            ));
        }
        System.out.println(separator);
        System.out.println("Total: " + doctors.size() + " doctors");
    }

    public static void printAppointments(List<Appointment> appointments) {
        if (appointments == null || appointments.isEmpty()) {
            System.out.println("No appointments to display.");
            return;
        }

        String header = formatRow("ID", ID_WIDTH, "Patient", PATIENT_WIDTH, "Phone", PHONE_WIDTH,
                "Time", TIME_WIDTH, "Status", STATUS_WIDTH, "Doctor", DOCTOR_WIDTH, "Notes", NOTES_WIDTH);
        String separator = repeat("-", header.length());

        System.out.println(separator);
        System.out.println(header);
        System.out.println(separator);

        for (Appointment a : appointments) {
            String doctorName = a.getSelectedDoctor() != null ? a.getSelectedDoctor().getName() : "N/A";
            String notes = a.getNotes() != null && !a.getNotes().isEmpty() ? truncate(a.getNotes(), NOTES_WIDTH) : "";

            System.out.println(formatRow(
                    a.getId(), ID_WIDTH,
                    a.getPatientName(), PATIENT_WIDTH,
                    a.getPatientPhone(), PHONE_WIDTH,
                    a.getAppointmentTime().toString().replace("T", " "), TIME_WIDTH,
                    a.getStatus().toString(), STATUS_WIDTH,
                    doctorName, DOCTOR_WIDTH,
                    notes, NOTES_WIDTH
            ));
        }
        System.out.println(separator);
        System.out.println("Total: " + appointments.size() + " appointments");
    }

    private static String formatRow(String c1, int w1, String c2, int w2, String c3, int w3,
                                     String c4, int w4, String c5, int w5) {
        return "| " + padRight(c1, w1) + " | " + padRight(c2, w2) + " | " + padRight(c3, w3)
                + " | " + padRight(c4, w4) + " | " + padRight(c5, w5) + " |";
    }

    private static String formatRow(String c1, int w1, String c2, int w2, String c3, int w3,
                                     String c4, int w4, String c5, int w5, String c6, int w6, String c7, int w7) {
        return "| " + padRight(c1, w1) + " | " + padRight(c2, w2) + " | " + padRight(c3, w3)
                + " | " + padRight(c4, w4) + " | " + padRight(c5, w5) + " | " + padRight(c6, w6)
                + " | " + padRight(c7, w7) + " |";
    }

    private static String padRight(String s, int width) {
        if (s == null) s = "";
        if (s.length() > width) {
            return s.substring(0, width - 3) + "...";
        }
        return s + " ".repeat(width - s.length());
    }

    private static String truncate(String s, int width) {
        if (s == null || s.length() <= width) return s != null ? s : "";
        return s.substring(0, width - 3) + "...";
    }

    private static String repeat(String s, int count) {
        return s.repeat(count);
    }
}
