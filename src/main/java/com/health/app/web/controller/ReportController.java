package com.health.app.web.controller;

import com.health.app.service.ReportService;
import com.health.app.web.dto.ApiResponse;
import io.javalin.http.Context;

import java.util.Map;

public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    public void doctorReport(Context ctx) {
        ctx.json(ApiResponse.ok(reportService.getDoctorReports()));
    }

    public void appointmentReport(Context ctx) {
        ctx.json(ApiResponse.ok(reportService.getAppointmentReports()));
    }

    public void workloadReport(Context ctx) {
        ctx.json(ApiResponse.ok(reportService.getWorkloadReports()));
    }
}
