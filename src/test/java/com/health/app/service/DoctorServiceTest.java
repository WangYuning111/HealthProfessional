package com.health.app.service;

import com.health.app.exception.ValidationException;
import com.health.app.model.Cardiologist;
import com.health.app.model.GeneralPractitioner;
import com.health.app.model.HealthProfessional;
import com.health.app.repository.JsonDoctorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DoctorServiceTest {

    private DoctorService doctorService;
    private File tempFile;

    @BeforeEach
    void setUp() throws Exception {
        tempFile = File.createTempFile("doctors_test", ".json");
        tempFile.deleteOnExit();
        JsonDoctorRepository repository = new JsonDoctorRepository(tempFile.getAbsolutePath());
        doctorService = new DoctorService(repository);
    }

    @Test
    void addGeneralPractitioner_success() {
        doctorService.addGeneralPractitioner(101, "Dr. Test", "Family", true);
        Optional<HealthProfessional> found = doctorService.findDoctorById(101);
        assertTrue(found.isPresent());
        assertTrue(found.get() instanceof GeneralPractitioner);
        assertEquals("Dr. Test", found.get().getName());
    }

    @Test
    void addCardiologist_success() {
        doctorService.addCardiologist(201, "Dr. Heart", "Cardiology", "CARD-99999");
        Optional<HealthProfessional> found = doctorService.findDoctorById(201);
        assertTrue(found.isPresent());
        assertTrue(found.get() instanceof Cardiologist);
    }

    @Test
    void addDoctor_duplicateId_throws() {
        doctorService.addGeneralPractitioner(101, "Dr. A", "Family", true);
        assertThrows(ValidationException.class, () ->
            doctorService.addGeneralPractitioner(101, "Dr. B", "Primary", false));
    }

    @Test
    void addDoctor_invalidName_throws() {
        assertThrows(ValidationException.class, () ->
            doctorService.addGeneralPractitioner(101, "", "Family", true));
    }

    @Test
    void listAllDoctors_returnsAll() {
        doctorService.addGeneralPractitioner(101, "Dr. A", "Family", true);
        doctorService.addCardiologist(201, "Dr. B", "Cardiology", "CARD-1");
        List<HealthProfessional> doctors = doctorService.listAllDoctors();
        assertEquals(2, doctors.size());
    }

    @Test
    void findBySpecialty_returnsMatching() {
        doctorService.addGeneralPractitioner(101, "Dr. A", "Family", true);
        doctorService.addCardiologist(201, "Dr. B", "Cardiology", "CARD-1");
        List<HealthProfessional> gps = doctorService.findDoctorsBySpecialty("General Practice");
        assertEquals(1, gps.size());
        assertTrue(gps.get(0) instanceof GeneralPractitioner);
    }

    @Test
    void removeDoctor_success() {
        doctorService.addGeneralPractitioner(101, "Dr. A", "Family", true);
        assertTrue(doctorService.removeDoctor(101));
        assertTrue(doctorService.findDoctorById(101).isEmpty());
    }

    @Test
    void removeDoctor_notFound_returnsFalse() {
        assertFalse(doctorService.removeDoctor(999));
    }
}
