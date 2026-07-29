package com.health.app.web;

import com.health.app.exception.DataAccessException;
import com.health.app.exception.ValidationException;
import com.health.app.repository.JsonAppointmentRepository;
import com.health.app.repository.JsonDoctorRepository;
import com.health.app.service.AppointmentService;
import com.health.app.service.DoctorService;
import com.health.app.service.ReportService;
import com.health.app.util.AppConfig;
import com.health.app.util.BackupManager;
import com.health.app.web.controller.AppointmentController;
import com.health.app.web.controller.DoctorController;
import com.health.app.web.controller.ReportController;
import com.health.app.web.controller.SystemController;
import com.health.app.web.dto.ApiResponse;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WebServer {
    private static final Logger logger = LoggerFactory.getLogger(WebServer.class);
    private static final int PORT = AppConfig.getInt("app.web.port", 8080);

    public static void start() {
        String dataDir = AppConfig.getDataDir();
        var doctorRepo = new JsonDoctorRepository(dataDir + "/doctors.json");
        var appointmentRepo = new JsonAppointmentRepository(dataDir + "/appointments.json");
        var doctorService = new DoctorService(doctorRepo);
        var appointmentService = new AppointmentService(appointmentRepo, doctorService);
        var reportService = new ReportService(doctorRepo, appointmentRepo);
        var backupManager = new BackupManager(dataDir);

        var doctorController = new DoctorController(doctorService);
        var appointmentController = new AppointmentController(appointmentService, doctorService);
        var reportController = new ReportController(reportService);
        var systemController = new SystemController(backupManager, doctorService, appointmentService, dataDir);

        var app = Javalin.create(config -> {
            config.staticFiles.add(staticFiles -> {
                staticFiles.directory = "/public";
                staticFiles.location = Location.CLASSPATH;
            });
            config.http.defaultContentType = "application/json";
        });

        app.before(ctx -> {
            logger.info("{} {}", ctx.method(), ctx.path());
            ctx.header("X-Content-Type-Options", "nosniff");
            ctx.header("X-Frame-Options", "DENY");
            ctx.header("X-XSS-Protection", "1; mode=block");
            ctx.header("Referrer-Policy", "strict-origin-when-cross-origin");
        });

        app.exception(ValidationException.class, (e, ctx) -> {
            logger.warn("Validation error: {}", e.getMessage());
            ctx.status(400).json(ApiResponse.fail(e.getMessage()));
        });
        app.exception(IllegalArgumentException.class, (e, ctx) -> {
            logger.warn("Bad request: {}", e.getMessage());
            ctx.status(400).json(ApiResponse.fail(e.getMessage()));
        });
        app.exception(DataAccessException.class, (e, ctx) -> {
            logger.error("Data access error", e);
            ctx.status(500).json(ApiResponse.fail("Internal data error: " + e.getMessage()));
        });
        app.exception(Exception.class, (e, ctx) -> {
            logger.error("Unexpected error", e);
            ctx.status(500).json(ApiResponse.fail("Internal server error"));
        });

        // Doctor routes
        app.get("/api/doctors", doctorController::getAll);
        app.get("/api/doctors/{id}", doctorController::getById);
        app.get("/api/doctors/specialty/{specialty}", doctorController::getBySpecialty);
        app.post("/api/doctors", doctorController::create);
        app.delete("/api/doctors/{id}", doctorController::delete);

        // Appointment routes
        app.get("/api/appointments", appointmentController::getAll);
        app.post("/api/appointments", appointmentController::create);
        app.put("/api/appointments/{id}/cancel", appointmentController::cancel);
        app.put("/api/appointments/{id}/complete", appointmentController::complete);
        app.put("/api/appointments/{id}/notes", appointmentController::updateNotes);
        app.delete("/api/appointments/{id}", appointmentController::delete);

        // Report routes
        app.get("/api/reports/doctors", reportController::doctorReport);
        app.get("/api/reports/appointments", reportController::appointmentReport);
        app.get("/api/reports/workload", reportController::workloadReport);

        // System routes
        app.get("/api/health", systemController::health);
        app.post("/api/backup", systemController::backup);
        app.get("/api/backups", systemController::listBackups);
        app.post("/api/restore", systemController::restore);
        app.post("/api/export/doctors", systemController::exportDoctors);
        app.post("/api/export/appointments", systemController::exportAppointments);

        app.start(PORT);
        logger.info("Web server started at http://localhost:{}", PORT);
    }
}
