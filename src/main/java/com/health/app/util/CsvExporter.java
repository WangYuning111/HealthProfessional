package com.health.app.util;

import com.health.app.exception.DataAccessException;
import com.health.app.model.Appointment;
import com.health.app.model.HealthProfessional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CsvExporter {

    private static final Logger logger = LoggerFactory.getLogger(CsvExporter.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private CsvExporter() {}

    public static void exportDoctors(File file, List<HealthProfessional> doctors) {
        try (Writer writer = new FileWriter(file)) {
            writer.write("ID,Name,Department,Specialty,Extra\n");
            for (HealthProfessional doctor : doctors) {
                String extra = "";
                if (doctor instanceof com.health.app.model.GeneralPractitioner gp) {
                    extra = "Family Doctor: " + gp.isFamilyDoctor();
                } else if (doctor instanceof com.health.app.model.Cardiologist c) {
                    extra = "Certification: " + c.getBoardCertificationNumber();
                }
                writer.write(String.format("%d,\"%s\",\"%s\",\"%s\",\"%s\"\n",
                        doctor.getId(), doctor.getName(), doctor.getDepartment(), doctor.getSpecialty(), extra));
            }
            logger.info("Exported {} doctors to {}", doctors.size(), file.getAbsolutePath());
        } catch (IOException e) {
            throw new DataAccessException("Failed to export doctors to CSV", e);
        }
    }

    public static void exportAppointments(File file, List<Appointment> appointments) {
        try (Writer writer = new FileWriter(file)) {
            writer.write("ID,Patient Name,Patient Phone,Appointment Time,Status,Doctor Name,Doctor Specialty,Notes\n");
            for (Appointment a : appointments) {
                String doctorName = a.getSelectedDoctor() != null ? a.getSelectedDoctor().getName() : "None";
                String doctorSpec = a.getSelectedDoctor() != null ? a.getSelectedDoctor().getSpecialty() : "None";
                writer.write(String.format("%s,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"\n",
                        a.getId(), a.getPatientName(), a.getPatientPhone(),
                        a.getAppointmentTime().format(FORMATTER), a.getStatus(),
                        doctorName, doctorSpec,
                        a.getNotes() != null ? a.getNotes().replace("\"", "\"\"") : ""));
            }
            logger.info("Exported {} appointments to {}", appointments.size(), file.getAbsolutePath());
        } catch (IOException e) {
            throw new DataAccessException("Failed to export appointments to CSV", e);
        }
    }
}
