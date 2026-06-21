package com.secmos.controller;

import com.secmos.entity.Tariff;
import com.secmos.entity.User;
import com.secmos.entity.CompanyBill;
import com.secmos.entity.BillReference;
import com.secmos.service.*;
import com.secmos.repository.CompanyBillRepository;
import com.secmos.util.ReferenceNumberGenerator;
import com.stripe.model.PaymentIntent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private TariffService tariffService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private UsageService usageService;

    @Autowired
    private IntelligenceService intelligenceService;
    
    @Autowired
    private AlertService alertService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private CompanyBillRepository companyBillRepository;
    
    @Autowired
    private StripeService stripeService;

    @Autowired
    private BillReferenceService billReferenceService;

    @GetMapping("/dashboard")
    public String adminDashboard(Model model, @AuthenticationPrincipal User admin) {
        long totalUsers = userService.getTotalUserCount();
        long totalDevices = deviceService.getAllActiveDevices().size();
        LocalDate now = LocalDate.now();
        
        // ============================================
        // Calculate last month's totals
        // ============================================
        
        // Get last month's date range
        LocalDate firstDayOfLastMonth = now.minusMonths(1).withDayOfMonth(1);
        LocalDate lastDayOfLastMonth = firstDayOfLastMonth.withDayOfMonth(firstDayOfLastMonth.lengthOfMonth());
        String lastMonthName = firstDayOfLastMonth.getMonth().toString() + " " + firstDayOfLastMonth.getYear();
        
        // Get all users
        List<User> allUsers = userService.getAllUsers();
        
        double totalEnergyLastMonth = 0;
        double totalCostLastMonth = 0;
        int totalActiveUsers = 0;
        
        // List to store user consumption for ranking
        List<Map<String, Object>> userRanking = new ArrayList<>();
        
        for (User user : allUsers) {
            if (!user.isEnabled()) continue; // Skip inactive users
            totalActiveUsers++;
            
            // Get user's consumption for last month
            Double userEnergy = usageService.getTotalEnergy(user, firstDayOfLastMonth, lastDayOfLastMonth);
            Double userCost = usageService.getTotalCost(user, firstDayOfLastMonth, lastDayOfLastMonth);
            
            if (userEnergy == null) userEnergy = 0.0;
            if (userCost == null) userCost = 0.0;
            
            totalEnergyLastMonth += userEnergy;
            totalCostLastMonth += userCost;
            
            // Add to ranking list
            Map<String, Object> userStat = new HashMap<>();
            userStat.put("userId", user.getUserId());
            userStat.put("fullName", user.getFullName());
            userStat.put("email", user.getEmail());
            userStat.put("energy", userEnergy);
            userStat.put("cost", userCost);
            userRanking.add(userStat);
        }
        
        // Sort users by consumption (highest first)
        userRanking.sort((a, b) -> Double.compare((Double) b.get("energy"), (Double) a.get("energy")));
        
        // Get top 5 users
        List<Map<String, Object>> top5Users = userRanking.size() > 5 ? userRanking.subList(0, 5) : userRanking;
        
        // Get monthly data for chart (last 12 months)
        List<Map<String, Object>> monthlyData = new ArrayList<>();
        for (int i = 11; i >= 0; i--) {
            LocalDate monthDate = now.minusMonths(i);
            LocalDate monthStart = monthDate.withDayOfMonth(1);
            LocalDate monthEnd = monthDate.withDayOfMonth(monthDate.lengthOfMonth());
            String monthLabel = monthDate.getMonth().toString().substring(0, 3) + " " + monthDate.getYear();
            
            double monthlyEnergy = 0;
            for (User user : allUsers) {
                if (!user.isEnabled()) continue;
                Double userEnergy = usageService.getTotalEnergy(user, monthStart, monthEnd);
                if (userEnergy != null) monthlyEnergy += userEnergy;
            }
            
            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", monthLabel);
            monthData.put("energy", monthlyEnergy);
            monthData.put("cost", monthlyEnergy * 200);
            monthlyData.add(monthData);
        }
        
        // Get total alerts count
        long totalAlerts = 0;
        for (User user : allUsers) {
            totalAlerts += alertService.getUnreadCount(user);
        }
        
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalDevices", totalDevices);
        model.addAttribute("totalAlerts", totalAlerts);
        model.addAttribute("currentTariff", tariffService.getCurrentTariff().getPricePerKwh());
        model.addAttribute("adminName", admin.getFullName());
        
        // Last month summary
        model.addAttribute("lastMonthName", lastMonthName);
        model.addAttribute("totalEnergyLastMonth", String.format("%.2f", totalEnergyLastMonth));
        model.addAttribute("totalCostLastMonth", String.format("%.2f", totalCostLastMonth));
        model.addAttribute("totalActiveUsers", totalActiveUsers);
        model.addAttribute("averagePerUser", String.format("%.2f", totalActiveUsers > 0 ? totalCostLastMonth / totalActiveUsers : 0));
        
        // User ranking
        model.addAttribute("top5Users", top5Users);
        
        // Monthly chart data
        model.addAttribute("monthlyData", monthlyData);
        
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        return "admin/users";
    }
    
    // ============================================
    // USER MANAGEMENT METHODS
    // ============================================
    
    @GetMapping("/users/add")
    public String showAddUserForm(Model model) {
        model.addAttribute("user", new User());
        return "admin/user-add";
    }
    
    @PostMapping("/users/add")
    public String addUser(@RequestParam String fullName,
                          @RequestParam String email,
                          @RequestParam String password,
                          @RequestParam String role,
                          RedirectAttributes redirectAttributes) {
        try {
            if (userService.findByEmail(email) != null) {
                redirectAttributes.addFlashAttribute("error", "Email already exists!");
                return "redirect:/admin/users/add";
            }
            
            User newUser = new User();
            newUser.setFullName(fullName);
            newUser.setEmail(email);
            newUser.setPassword(passwordEncoder.encode(password));
            newUser.setRole(role);
            newUser.setActive(true);
            newUser.setCreatedAt(LocalDateTime.now());
            
            userService.save(newUser);
            redirectAttributes.addFlashAttribute("success", "User created successfully!");
            return "redirect:/admin/users";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error creating user: " + e.getMessage());
            return "redirect:/admin/users/add";
        }
    }
    
    @GetMapping("/users/edit/{id}")
    public String showEditUserForm(@PathVariable Long id, Model model) {
        User user = userService.findById(id);
        model.addAttribute("user", user);
        return "admin/user-edit";
    }
    
    @PostMapping("/users/edit/{id}")
    public String updateUser(@PathVariable Long id,
                             @RequestParam String fullName,
                             @RequestParam String email,
                             @RequestParam String role,
                             RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findById(id);
            user.setFullName(fullName);
            user.setEmail(email);
            user.setRole(role);
            userService.update(user);
            redirectAttributes.addFlashAttribute("success", "User updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating user: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }
    
    @PostMapping("/users/reset-password/{id}")
    public String resetPassword(@PathVariable Long id,
                                @RequestParam String newPassword,
                                RedirectAttributes redirectAttributes) {
        try {
            userService.changePassword(id, newPassword);
            redirectAttributes.addFlashAttribute("success", "Password reset successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error resetting password: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }
    
    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("success", "User deleted permanently!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting user: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/deactivate/{id}")
    public String deactivateUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deactivateUser(id);
            redirectAttributes.addFlashAttribute("success", "User deactivated successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/activate/{id}")
    public String activateUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.activateUser(id);
            redirectAttributes.addFlashAttribute("success", "User activated successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/make-admin/{id}")
    public String makeAdmin(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.updateUserRole(id, "ADMIN");
            redirectAttributes.addFlashAttribute("success", "User promoted to ADMIN");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/tariffs")
    public String manageTariffs(Model model) {
        List<Tariff> tariffs = tariffService.getAllTariffs();
        Tariff currentTariff = tariffService.getCurrentTariff();
        
        model.addAttribute("tariffs", tariffs);
        model.addAttribute("currentTariff", currentTariff);
        model.addAttribute("newTariff", new Tariff());
        return "admin/tariffs";
    }

    @PostMapping("/tariffs/set")
    public String setNewTariff(@RequestParam Double pricePerKwh,
                               @AuthenticationPrincipal User admin,
                               RedirectAttributes redirectAttributes) {
        try {
            tariffService.setNewTariff(pricePerKwh, admin);
            redirectAttributes.addFlashAttribute("success", "New tariff set successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error setting tariff: " + e.getMessage());
        }
        return "redirect:/admin/tariffs";
    }

    @PostMapping("/intelligence/run")
    public String runIntelligenceForAllUsers(@AuthenticationPrincipal User admin,
                                             RedirectAttributes redirectAttributes) {
        try {
            List<User> users = userService.getAllActiveUsers();
            int count = 0;
            for (User user : users) {
                intelligenceService.runFullIntelligenceForUser(user);
                count++;
            }
            redirectAttributes.addFlashAttribute("success", "Intelligence engine ran for " + count + " users");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    // ============================================
    // COMPANY BILL PAYMENT METHODS
    // ============================================

    @GetMapping("/bill-payment")
    public String showBillPaymentPage(Model model,
                                      @RequestParam(required = false) Integer year,
                                      @RequestParam(required = false) Integer month,
                                      @RequestParam(required = false) String referenceNumber,
                                      @AuthenticationPrincipal User admin) {
        
        LocalDate now = LocalDate.now();
        if (year == null) year = now.getYear();
        if (month == null) month = now.getMonthValue();
        
        LocalDate selectedDate = LocalDate.of(year, month, 1);
        LocalDate monthStart = selectedDate.withDayOfMonth(1);
        LocalDate monthEnd = selectedDate.withDayOfMonth(selectedDate.lengthOfMonth());
        String monthLabel = selectedDate.getMonth().toString() + " " + year;
        String monthKey = String.format("%d-%02d", year, month);
        
        List<User> allUsers = userService.getAllActiveUsers();
        
        double totalEnergy = 0;
        double totalCost = 0;
        List<Map<String, Object>> userBreakdown = new ArrayList<>();
        
        for (User user : allUsers) {
            Double userEnergy = usageService.getTotalEnergy(user, monthStart, monthEnd);
            Double userCost = usageService.getTotalCost(user, monthStart, monthEnd);
            
            if (userEnergy == null) userEnergy = 0.0;
            if (userCost == null) userCost = 0.0;
            
            totalEnergy += userEnergy;
            totalCost += userCost;
            
            Map<String, Object> userData = new HashMap<>();
            userData.put("userId", user.getUserId());
            userData.put("fullName", user.getFullName());
            userData.put("email", user.getEmail());
            userData.put("energy", userEnergy);
            userData.put("cost", userCost);
            userBreakdown.add(userData);
        }
        
        userBreakdown.sort((a, b) -> Double.compare((Double) b.get("cost"), (Double) a.get("cost")));
        
        Optional<CompanyBill> existingBill = companyBillRepository.findByBillMonth(monthKey);
        boolean isPaid = existingBill.isPresent() && existingBill.get().isPaid();
        CompanyBill billRecord = existingBill.orElse(null);
        
        // Generate or retrieve reference number for this bill month
        String generatedReferenceNumber = null;
        if (!isPaid) {
            Optional<BillReference> existingReference = billReferenceService.findByBillMonth(monthKey);
            if (existingReference.isPresent()) {
                generatedReferenceNumber = existingReference.get().getReferenceNumber();
            } else {
                // Create new bill reference
                BillReference newReference = billReferenceService.createBillReference(monthKey, totalCost, totalEnergy);
                generatedReferenceNumber = newReference.getReferenceNumber();
            }
        }
        
        List<CompanyBill> paymentHistory = companyBillRepository.findAllByOrderByBillMonthDesc();
        
        Double totalPaidToCompany = companyBillRepository.getTotalPaidToCompany();
        Double totalPendingToCompany = companyBillRepository.getTotalPendingToCompany();
        if (totalPaidToCompany == null) totalPaidToCompany = 0.0;
        if (totalPendingToCompany == null) totalPendingToCompany = 0.0;
        
        model.addAttribute("selectedYear", year);
        model.addAttribute("selectedMonth", month);
        model.addAttribute("monthLabel", monthLabel);
        model.addAttribute("monthKey", monthKey);
        model.addAttribute("totalEnergy", String.format("%,.2f", totalEnergy));
        model.addAttribute("totalCost", String.format("%,.2f", totalCost));
        model.addAttribute("totalCostRaw", totalCost);
        model.addAttribute("userBreakdown", userBreakdown);
        model.addAttribute("userCount", userBreakdown.size());
        model.addAttribute("isPaid", isPaid);
        model.addAttribute("billRecord", billRecord);
        model.addAttribute("paymentHistory", paymentHistory);
        model.addAttribute("totalPaidToCompany", String.format("%,.2f", totalPaidToCompany));
        model.addAttribute("totalPendingToCompany", String.format("%,.2f", totalPendingToCompany));
        model.addAttribute("generatedReferenceNumber", generatedReferenceNumber);
        
        List<Map<String, Object>> availableMonths = new ArrayList<>();
        for (int i = 11; i >= 0; i--) {
            LocalDate date = now.minusMonths(i);
            Map<String, Object> monthOption = new HashMap<>();
            monthOption.put("year", date.getYear());
            monthOption.put("month", date.getMonthValue());
            monthOption.put("label", date.getMonth().toString() + " " + date.getYear());
            monthOption.put("value", String.format("%d-%02d", date.getYear(), date.getMonthValue()));
            availableMonths.add(monthOption);
        }
        model.addAttribute("availableMonths", availableMonths);
        
        return "admin/bill-payment";
    }

    @PostMapping("/bill-payment/mark-paid")
    public String markBillAsPaid(@RequestParam String billMonth,
                                  @RequestParam String referenceNumber,
                                  @RequestParam(required = false) String notes,
                                  RedirectAttributes redirectAttributes) {
        int year = 0;
        int month = 0;
        
        try {
            String[] parts = billMonth.split("-");
            year = Integer.parseInt(parts[0]);
            month = Integer.parseInt(parts[1]);
            
            // Verify reference number exists and is not already paid
            Optional<BillReference> billReferenceOpt = billReferenceService.findByReferenceNumber(referenceNumber);
            if (billReferenceOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "❌ Invalid Reference Number: " + referenceNumber);
                return "redirect:/admin/bill-payment?year=" + year + "&month=" + month;
            }
            
            BillReference billReference = billReferenceOpt.get();
            
            if (billReference.isPaid()) {
                redirectAttributes.addFlashAttribute("error", "⚠️ Bill " + referenceNumber + " has already been paid!");
                return "redirect:/admin/bill-payment?year=" + year + "&month=" + month;
            }
            
            LocalDate selectedDate = LocalDate.of(year, month, 1);
            LocalDate monthStart = selectedDate.withDayOfMonth(1);
            LocalDate monthEnd = selectedDate.withDayOfMonth(selectedDate.lengthOfMonth());
            
            List<User> allUsers = userService.getAllActiveUsers();
            double totalEnergy = 0;
            double totalCost = 0;
            
            for (User user : allUsers) {
                Double userEnergy = usageService.getTotalEnergy(user, monthStart, monthEnd);
                Double userCost = usageService.getTotalCost(user, monthStart, monthEnd);
                if (userEnergy != null) totalEnergy += userEnergy;
                if (userCost != null) totalCost += userCost;
            }
            
            // Check if company bill already exists
            CompanyBill bill = companyBillRepository.findByBillMonth(billMonth).orElse(new CompanyBill());
            bill.setBillMonth(billMonth);
            bill.setTotalEnergyKwh(totalEnergy);
            bill.setTotalCostRwf(totalCost);
            bill.setStatus("PAID");
            bill.setPaymentDate(LocalDate.now());
            bill.setReferenceNumber(referenceNumber);
            bill.setNotes(notes != null ? notes : "Paid via manual entry");
            
            companyBillRepository.save(bill);
            
            // Mark the reference as paid
            billReferenceService.markAsPaid(referenceNumber);
            
            redirectAttributes.addFlashAttribute("success", 
                "✅ Bill " + referenceNumber + " paid successfully!");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error marking bill as paid: " + e.getMessage());
        }
        
        return "redirect:/admin/bill-payment?year=" + year + "&month=" + month;
    }

    // ============================================
    // STRIPE PAYMENT METHODS
    // ============================================

    @PostMapping("/bill-payment/create-payment-intent")
    @ResponseBody
    public Map<String, Object> createPaymentIntent(@RequestParam Double amount,
                                                    @RequestParam String billMonth,
                                                    @RequestParam String description) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long amountInRwf = amount.longValue();
            
            PaymentIntent paymentIntent = stripeService.createPaymentIntent(amountInRwf, billMonth, description);
            
            response.put("success", true);
            response.put("clientSecret", paymentIntent.getClientSecret());
            response.put("paymentIntentId", paymentIntent.getId());
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
        }
        return response;
    }

    @GetMapping("/bill-payment/success")
    public String paymentSuccess(@RequestParam String payment_intent,
                                 @RequestParam String payment_intent_client_secret,
                                 RedirectAttributes redirectAttributes) {
        try {
            PaymentIntent paymentIntent = stripeService.retrievePaymentIntent(payment_intent);
            String billMonth = paymentIntent.getMetadata().get("billMonth");
            String paymentIntentId = paymentIntent.getId();
            
            String[] parts = billMonth.split("-");
            int year = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            
            LocalDate selectedDate = LocalDate.of(year, month, 1);
            LocalDate monthStart = selectedDate.withDayOfMonth(1);
            LocalDate monthEnd = selectedDate.withDayOfMonth(selectedDate.lengthOfMonth());
            
            List<User> allUsers = userService.getAllActiveUsers();
            double totalEnergy = 0;
            double totalCost = 0;
            
            for (User user : allUsers) {
                Double userEnergy = usageService.getTotalEnergy(user, monthStart, monthEnd);
                Double userCost = usageService.getTotalCost(user, monthStart, monthEnd);
                if (userEnergy != null) totalEnergy += userEnergy;
                if (userCost != null) totalCost += userCost;
            }
            
            // Get or create bill reference
            Optional<BillReference> existingReference = billReferenceService.findByBillMonth(billMonth);
            BillReference billReference;
            if (existingReference.isPresent()) {
                billReference = existingReference.get();
            } else {
                billReference = billReferenceService.createBillReference(billMonth, totalCost, totalEnergy);
            }
            
            // Mark reference as paid
            billReferenceService.markAsPaid(billReference.getReferenceNumber());
            
            // Save company bill record
            CompanyBill bill = companyBillRepository.findByBillMonth(billMonth).orElse(new CompanyBill());
            bill.setBillMonth(billMonth);
            bill.setTotalEnergyKwh(totalEnergy);
            bill.setTotalCostRwf(totalCost);
            bill.setStatus("PAID");
            bill.setPaymentDate(LocalDate.now());
            bill.setReferenceNumber(billReference.getReferenceNumber());
            bill.setNotes("Paid via Stripe - Intent ID: " + paymentIntentId);
            
            companyBillRepository.save(bill);
            
            redirectAttributes.addFlashAttribute("success", 
                "✅ Payment successful! Bill " + billReference.getReferenceNumber() + " has been paid.");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Payment verification failed: " + e.getMessage());
        }
        
        return "redirect:/admin/bill-payment";
    }

    @GetMapping("/bill-payment/cancel")
    public String paymentCancel(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", "Payment was cancelled.");
        return "redirect:/admin/bill-payment";
    }
}