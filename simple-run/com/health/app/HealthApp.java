package com.health.app;

import com.health.app.cli.MenuSystem;
import com.health.app.repository.AppointmentRepository;
import com.health.app.repository.DoctorRepository;
import com.health.app.service.AppointmentService;
import com.health.app.service.DoctorService;
import com.health.app.service.ReportService;

public class HealthApp {

    public static void main(String[] args) {
        DoctorRepository doctorRepository = new DoctorRepository();
        AppointmentRepository appointmentRepository = new AppointmentRepository();

        DoctorService doctorService = new DoctorService(doctorRepository);
        AppointmentService appointmentService = new AppointmentService(appointmentRepository);
        ReportService reportService = new ReportService(doctorRepository, appointmentRepository);

        MenuSystem menu = new MenuSystem(doctorService, appointmentService, reportService);
        menu.start();
    }
}
