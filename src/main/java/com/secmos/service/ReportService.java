package com.secmos.service;

import com.secmos.entity.User;
import com.secmos.entity.UsageRecord;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.opencsv.CSVWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReportService {

    @Autowired
    private UsageService usageService;

    @Autowired
    private AlertService alertService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public ByteArrayInputStream generatePdfReport(User user, LocalDate startDate, LocalDate endDate) {
        try {
            List<UsageRecord> usageRecords = usageService.getUserUsage(user, startDate, endDate);
            Double totalKwh = usageService.getTotalEnergy(user, startDate, endDate);
            Double totalCost = usageService.getTotalCost(user, startDate, endDate);
            
            if (totalKwh == null) totalKwh = 0.0;
            if (totalCost == null) totalCost = 0.0;
            
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, out);
            
            document.open();
            
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("SECMOS Energy Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            
            document.add(new Paragraph(" "));
            
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            document.add(new Paragraph("User: " + user.getFullName(), headerFont));
            document.add(new Paragraph("Period: " + startDate.format(DATE_FORMATTER) + " to " + endDate.format(DATE_FORMATTER)));
            document.add(new Paragraph("Generated: " + LocalDate.now().format(DATE_FORMATTER)));
            document.add(new Paragraph(" "));
            
            document.add(new Paragraph("Summary", headerFont));
            document.add(new Paragraph("Total Energy Consumption: " + String.format("%.2f", totalKwh) + " kWh"));
            document.add(new Paragraph("Total Cost: " + String.format("%.2f", totalCost) + " RWF"));
            document.add(new Paragraph(" "));
            
            document.add(new Paragraph("Daily Usage Details", headerFont));
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10);
            
            String[] headers = {"Date", "Device", "Hours", "kWh"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                table.addCell(cell);
            }
            
            for (UsageRecord record : usageRecords) {
                table.addCell(record.getUsageDate().format(DATE_FORMATTER));
                table.addCell(record.getDevice().getDeviceName());
                table.addCell(String.format("%.1f", record.getHoursUsed()));
                table.addCell(String.format("%.2f", record.getEnergyKwh()));
            }
            
            document.add(table);
            document.close();
            
            return new ByteArrayInputStream(out.toByteArray());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ByteArrayInputStream generateCsvReport(User user, LocalDate startDate, LocalDate endDate) {
        try {
            List<UsageRecord> usageRecords = usageService.getUserUsage(user, startDate, endDate);
            
            StringWriter stringWriter = new StringWriter();
            CSVWriter csvWriter = new CSVWriter(stringWriter);
            
            String[] headers = {"Date", "Device", "Category", "Hours Used", "Energy (kWh)", "Cost (RWF)"};
            csvWriter.writeNext(headers);
            
            for (UsageRecord record : usageRecords) {
                String[] row = {
                    record.getUsageDate().format(DATE_FORMATTER),
                    record.getDevice().getDeviceName(),
                    record.getDevice().getCategory(),
                    String.format("%.1f", record.getHoursUsed()),
                    String.format("%.2f", record.getEnergyKwh()),
                    String.format("%.2f", record.getEstimatedCost())
                };
                csvWriter.writeNext(row);
            }
            
            csvWriter.close();
            return new ByteArrayInputStream(stringWriter.toString().getBytes());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ByteArrayInputStream generateFullSystemReport(User admin, LocalDate startDate, LocalDate endDate) throws DocumentException {
        if (!admin.isAdmin()) {
            throw new RuntimeException("Access denied. Admin only.");
        }
        
        List<UsageRecord> usageRecords = usageService.getUserUsage(admin, startDate, endDate);
        
        List<Long> userIds = new ArrayList<>();
        List<User> allUsers = new ArrayList<>();
        
        for (UsageRecord record : usageRecords) {
            User recordUser = record.getDevice().getUser();
            Long userId = recordUser.getUserId();
            if (!userIds.contains(userId)) {
                userIds.add(userId);
                allUsers.add(recordUser);
            }
        }
        
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, out);
        
        document.open();
        
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Paragraph title = new Paragraph("SECMOS System-Wide Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        
        document.add(new Paragraph(" "));
        
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        document.add(new Paragraph("Generated by: " + admin.getFullName() + " (Admin)", headerFont));
        document.add(new Paragraph("Period: " + startDate + " to " + endDate));
        document.add(new Paragraph("Generated: " + LocalDate.now()));
        document.add(new Paragraph(" "));
        
        document.add(new Paragraph("User Consumption Summary", headerFont));
        PdfPTable summaryTable = new PdfPTable(4);
        summaryTable.setWidthPercentage(100);
        summaryTable.setSpacingBefore(10);
        
        String[] summaryHeaders = {"User", "Total kWh", "Total Cost (RWF)", "Alert Count"};
        for (String header : summaryHeaders) {
            PdfPCell cell = new PdfPCell(new Phrase(header, FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
            summaryTable.addCell(cell);  // FIXED: Changed from 'table' to 'summaryTable'
        }
        
        double systemTotalKwh = 0;
        double systemTotalCost = 0;
        
        for (User user : allUsers) {
            Double totalKwh = usageService.getTotalEnergy(user, startDate, endDate);
            Double totalCost = usageService.getTotalCost(user, startDate, endDate);
            long alertCount = alertService.getUnreadCount(user);
            
            if (totalKwh == null) totalKwh = 0.0;
            if (totalCost == null) totalCost = 0.0;
            
            systemTotalKwh += totalKwh;
            systemTotalCost += totalCost;
            
            summaryTable.addCell(user.getFullName());
            summaryTable.addCell(String.format("%.2f", totalKwh));
            summaryTable.addCell(String.format("%.2f", totalCost));
            summaryTable.addCell(String.valueOf(alertCount));
        }
        
        document.add(summaryTable);
        document.add(new Paragraph(" "));
        
        document.add(new Paragraph("System Totals", headerFont));
        document.add(new Paragraph("Total Energy Consumption: " + String.format("%.2f", systemTotalKwh) + " kWh"));
        document.add(new Paragraph("Total Cost: " + String.format("%.2f", systemTotalCost) + " RWF"));
        document.add(new Paragraph("Total Active Users: " + allUsers.size()));
        
        document.close();
        
        return new ByteArrayInputStream(out.toByteArray());
    }
}