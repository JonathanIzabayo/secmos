package com.secmos.controller;

import com.secmos.entity.User;
import com.secmos.service.ReportService;
import com.lowagie.text.DocumentException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDate;

@Controller
@RequestMapping("/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping
    public String showReportForm(Model model, @AuthenticationPrincipal User user) {
        model.addAttribute("startDate", LocalDate.now().withDayOfMonth(1));
        model.addAttribute("endDate", LocalDate.now());
        model.addAttribute("isAdmin", user.isAdmin());
        return "reports/index";
    }

    @GetMapping("/pdf")
    public ResponseEntity<InputStreamResource> generatePdfReport(
            @AuthenticationPrincipal User user,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) throws DocumentException {
        
        ByteArrayInputStream bis = reportService.generatePdfReport(user, startDate, endDate);
        
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=secmos_report_" + startDate + "_to_" + endDate + ".pdf");
        
        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(bis));
    }

    @GetMapping("/csv")
    public ResponseEntity<InputStreamResource> generateCsvReport(
            @AuthenticationPrincipal User user,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) throws IOException {
        
        ByteArrayInputStream bis = reportService.generateCsvReport(user, startDate, endDate);
        
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=secmos_report_" + startDate + "_to_" + endDate + ".csv");
        
        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(new InputStreamResource(bis));
    }

    // FIXED: System-Wide Report for Admin only
    @GetMapping("/system/pdf")
    public ResponseEntity<InputStreamResource> generateSystemReport(
            @AuthenticationPrincipal User user,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) throws DocumentException {
        
        // Check if user is admin
        if (!user.isAdmin()) {
            throw new RuntimeException("Access denied. Admin only.");
        }
        
        ByteArrayInputStream bis = reportService.generateFullSystemReport(user, startDate, endDate);
        
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=secmos_system_report_" + startDate + "_to_" + endDate + ".pdf");
        
        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(bis));
    }
}