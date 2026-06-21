package com.secmos.controller;

import com.secmos.entity.BillReference;
import com.secmos.service.BillReferenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/admin/api")
public class BillReferenceController {

    @Autowired
    private BillReferenceService billReferenceService;

    /**
     * Get bill reference by reference number
     * GET /admin/api/bill-reference/REF-202606-8F4K92
     */
    @GetMapping("/bill-reference/{referenceNumber}")
    public ResponseEntity<Map<String, Object>> getBillReference(@PathVariable String referenceNumber) {
        Optional<BillReference> billReferenceOpt = billReferenceService.findByReferenceNumber(referenceNumber);
        
        Map<String, Object> response = new HashMap<>();
        
        if (billReferenceOpt.isPresent()) {
            BillReference billReference = billReferenceOpt.get();
            response.put("success", true);
            response.put("referenceNumber", billReference.getReferenceNumber());
            response.put("billMonth", billReference.getBillMonth());
            response.put("totalCost", billReference.getTotalCost());
            response.put("totalEnergy", billReference.getTotalEnergy());
            response.put("status", billReference.getStatus());
            response.put("isPaid", billReference.isPaid());
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("error", "Invalid Reference Number");
            return ResponseEntity.status(404).body(response);
        }
    }
}