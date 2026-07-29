package com.health.app;

import com.health.app.cli.MenuSystem;
import com.health.app.repository.JsonAppointmentRepository;
import com.health.app.repository.JsonDoctorRepository;
import com.health.app.service.AppointmentService;
import com.health.app.service.DoctorService;
import com.health.app.service.ReportService;
import com.health.app.util.AppConfig;
import com.health.app.util.BackupManager;
import com.health.app.web.WebServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HealthApp {

    private static final Logger logger = LoggerFactory.getLogger(HealthApp.class);

    public static void main(String[] args) {
        boolean cliMode = false;
        for (String arg : args) {
            if ("--cli".equalsIgnoreCase(arg)) {
                cliMode = true;
                break;
            }
        }

        if (cliMode) {
            logger.info("Starting in CLI mode...");
            String dataDir = AppConfig.getDataDir();
            var doctorRepo = new JsonDoctorRepository(dataDir + "/doctors.json");
            var appointmentRepo = new JsonAppointmentRepository(dataDir + "/appointments.json");
            var doctorService = new DoctorService(doctorRepo);
            var appointmentService = new AppointmentService(appointmentRepo, doctorService);
            var reportService = new ReportService(doctorRepo, appointmentRepo);
            var backupManager = new BackupManager(dataDir);
            new MenuSystem(doctorService, appointmentService, reportService, backupManager).start();
        } else {
            logger.info("Starting in Web mode...");
            WebServer.start();
        }
    }
}
