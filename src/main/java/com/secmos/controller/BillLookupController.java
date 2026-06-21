package com.secmos.controller;

import com.secmos.entity.BillReference;
import com.secmos.service.BillReferenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class BillLookupController {

    @Autowired
    private BillReferenceService billReferenceService;

    // Show the lookup page (public - no login required)
    @GetMapping("/bill-lookup")
    public String showLookupPage() {
        return "bill-lookup";
    }

    // Handle the lookup form submission
    @PostMapping("/bill-lookup")
    public String lookupBill(@RequestParam("referenceNumber") String referenceNumber, Model model) {
        Optional<BillReference> billOpt = billReferenceService.findByReferenceNumber(referenceNumber);
        
        if (billOpt.isPresent()) {
            BillReference bill = billOpt.get();
            model.addAttribute("bill", bill);
            model.addAttribute("found", true);
        } else {
            model.addAttribute("error", "Invalid Reference Number. Please check and try again.");
            model.addAttribute("found", false);
        }
        
        // Keep the reference number in the form
        model.addAttribute("referenceNumber", referenceNumber);
        
        return "bill-lookup";
    }
}