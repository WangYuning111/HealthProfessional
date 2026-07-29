package com.health.app.util;

import com.health.app.exception.DataAccessException;
import com.health.app.model.Appointment;
import com.health.app.model.HealthProfessional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BackupManager {

    private static final Logger logger = LoggerFactory.getLogger(BackupManager.class);
    private static final DateTimeFormatter BACKUP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final File dataDir;

    public BackupManager(String dataDirPath) {
        this.dataDir = new File(dataDirPath);
    }

    public File backup() {
        String timestamp = LocalDateTime.now().format(BACKUP_FORMAT);
        File backupDir = new File(dataDir, "backup_" + timestamp);
        if (!backupDir.mkdirs()) {
            throw new DataAccessException("Failed to create backup directory: " + backupDir.getAbsolutePath());
        }

        File doctorsFile = new File(dataDir, "doctors.json");
        File appointmentsFile = new File(dataDir, "appointments.json");

        try {
            if (doctorsFile.exists()) {
                Files.copy(doctorsFile.toPath(), new File(backupDir, "doctors.json").toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            if (appointmentsFile.exists()) {
                Files.copy(appointmentsFile.toPath(), new File(backupDir, "appointments.json").toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            logger.info("Backup created at: {}", backupDir.getAbsolutePath());
            return backupDir;
        } catch (IOException e) {
            throw new DataAccessException("Failed to create backup", e);
        }
    }

    public void restore(File backupDir) {
        if (!backupDir.exists() || !backupDir.isDirectory()) {
            throw new DataAccessException("Invalid backup directory: " + backupDir.getAbsolutePath());
        }

        File doctorsBackup = new File(backupDir, "doctors.json");
        File appointmentsBackup = new File(backupDir, "appointments.json");

        try {
            if (doctorsBackup.exists()) {
                Files.copy(doctorsBackup.toPath(), new File(dataDir, "doctors.json").toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            if (appointmentsBackup.exists()) {
                Files.copy(appointmentsBackup.toPath(), new File(dataDir, "appointments.json").toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            logger.info("Restored from backup: {}", backupDir.getAbsolutePath());
        } catch (IOException e) {
            throw new DataAccessException("Failed to restore from backup", e);
        }
    }

    public List<File> listBackups() {
        File[] files = dataDir.listFiles((dir, name) -> name.startsWith("backup_"));
        if (files == null) return List.of();
        return List.of(files);
    }
}
