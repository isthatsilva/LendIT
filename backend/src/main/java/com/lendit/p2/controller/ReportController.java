package com.lendit.p2.controller;

import com.lendit.p2.dto.MonthlyReportDto;
import com.lendit.p2.model.User;
import com.lendit.p2.service.AuthService;
import com.lendit.p2.service.ReportService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;
    private final AuthService authService;

    public ReportController(ReportService reportService, AuthService authService) {
        this.reportService = reportService;
        this.authService = authService;
    }

    @GetMapping("/monthly")
    public MonthlyReportDto monthly(@RequestHeader("Authorization") String auth) {
        authService.requireRole(auth, User.Role.STAFF);
        return reportService.generateMonthlyReport();
    }
}
