package com.health.app.web.controller;

import com.health.app.service.AppointmentService;
import com.health.app.service.DoctorService;
import com.health.app.util.BackupManager;
import com.health.app.util.CsvExporter;
import com.health.app.web.dto.ApiResponse;
import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SystemController {
    private static final Logger logger = LoggerFactory.getLogger(SystemController.class);
    private final BackupManager backupManager;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final String dataDir;

    public SystemController(BackupManager backupManager, DoctorService doctorService, AppointmentService appointmentService, String dataDir) {
        this.backupManager = backupManager;
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
        this.dataDir = dataDir;
    }

    public void health(Context ctx) {
        ctx.json(ApiResponse.ok(Map.of(
            "status", "UP",
            "doctors", doctorService.listAllDoctors().size(),
            "appointments", appointmentService.listAllAppointments().size()
        )));
    }

    public void backup(Context ctx) {
        File dir = backupManager.backup();
        ctx.json(ApiResponse.ok("Backup created", Map.of("path", dir.getName())));
    }

    public void listBackups(Context ctx) {
        List<String> names = backupManager.listBackups().stream()
                .map(File::getName)
                .sorted()
                .collect(Collectors.toList());
        ctx.json(ApiResponse.ok(names));
    }

    public void restore(Context ctx) {
        String name = ctx.bodyAsClass(Map.class).get("name").toString();
        File dir = new File(dataDir, name);
        backupManager.restore(dir);
        ctx.json(ApiResponse.ok("Restored from " + name, null));
    }

    public void exportDoctors(Context ctx) {
        String fileName = "doctors_export_" + System.currentTimeMillis() + ".csv";
        File file = new File(dataDir, fileName);
        CsvExporter.exportDoctors(file, doctorService.listAllDoctors());
        ctx.json(ApiResponse.ok("Exported", Map.of("fileName", fileName, "path", file.getAbsolutePath())));
    }

    public void exportAppointments(Context ctx) {
        String fileName = "appointments_export_" + System.currentTimeMillis() + ".csv";
        File file = new File(dataDir, fileName);
        CsvExporter.exportAppointments(file, appointmentService.listAllAppointments());
        ctx.json(ApiResponse.ok("Exported", Map.of("fileName", fileName, "path", file.getAbsolutePath())));
    }
}
