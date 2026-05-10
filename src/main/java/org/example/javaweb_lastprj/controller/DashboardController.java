package org.example.javaweb_lastprj.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.example.javaweb_lastprj.model.User;
import org.example.javaweb_lastprj.service.IDashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final IDashboardService dashboardService;

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model, HttpSession session) {
        model.addAttribute("currentUser", session.getAttribute("currentUser"));
        model.addAttribute("stats", dashboardService.getAdminStats());
        model.addAttribute("topDoctors", dashboardService.getTopDoctors());
        return "dashboard/admin";
    }

    @GetMapping("/patient/dashboard")
    public String patientDashboard(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("stats", dashboardService.getPatientStats(currentUser));
        model.addAttribute("recentAppointments", dashboardService.getRecentPatientAppointments(currentUser));
        model.addAttribute("recentMedicalRecords", dashboardService.getRecentPatientMedicalRecords(currentUser));
        return "dashboard/patient";
    }
}
