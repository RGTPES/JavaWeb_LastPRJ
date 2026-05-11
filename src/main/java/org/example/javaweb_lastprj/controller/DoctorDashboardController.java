package org.example.javaweb_lastprj.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.example.javaweb_lastprj.dto.ExaminationRequest;
import org.example.javaweb_lastprj.model.Appointment;
import org.example.javaweb_lastprj.model.MedicalRecord;
import org.example.javaweb_lastprj.model.User;
import org.example.javaweb_lastprj.service.IAppointmentService;
import org.example.javaweb_lastprj.service.IExaminationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/doctor")
public class DoctorDashboardController {

    private final IAppointmentService appointmentService;
    private final IExaminationService examinationService;

    @GetMapping("/dashboard")
    public String dashboard(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model,
            HttpSession session
    ) {
        User currentUser = (User) session.getAttribute("currentUser");
        int pageSize = normalizePageSize(size);
        Pageable pageable = PageRequest.of(Math.max(page, 0), pageSize);
        Page<Appointment> appointmentPage = appointmentService.findPendingAppointmentsForDoctor(currentUser, pageable);

        model.addAttribute("appointmentPage", appointmentPage);
        model.addAttribute("appointments", appointmentPage.getContent());
        model.addAttribute("size", pageSize);
        return "dashboard/doctor";
    }

    @GetMapping("/appointments/{id}/examine")
    public String examinationForm(
            @PathVariable Long id,
            Model model,
            HttpSession session
    ) {
        User currentUser = (User) session.getAttribute("currentUser");
        model.addAttribute("appointment", examinationService.findDoctorAppointment(id, currentUser));
        model.addAttribute("examinationRequest", new ExaminationRequest());
        model.addAttribute("medicines", examinationService.findActiveMedicines());
        return "doctor/examination/form";
    }

    @PostMapping("/appointments/{id}/examine")
    public String completeExamination(
            @PathVariable Long id,
            @ModelAttribute ExaminationRequest examinationRequest,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        User currentUser = (User) session.getAttribute("currentUser");

        try {
            examinationService.completeExamination(id, examinationRequest, currentUser);
            redirectAttributes.addFlashAttribute("success", "Lưu kết quả khám thành công");
            return "redirect:/doctor/examinations/history";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("appointment", examinationService.findDoctorAppointment(id, currentUser));
            model.addAttribute("examinationRequest", examinationRequest);
            model.addAttribute("medicines", examinationService.findActiveMedicines());
            return "doctor/examination/form";
        }
    }

    @GetMapping("/examinations/history")
    public String examinationHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model,
            HttpSession session
    ) {
        User currentUser = (User) session.getAttribute("currentUser");
        int pageSize = normalizePageSize(size);
        Pageable pageable = PageRequest.of(Math.max(page, 0), pageSize);
        Page<MedicalRecord> recordPage = examinationService.findDoctorExaminationHistory(currentUser, pageable);

        model.addAttribute("recordPage", recordPage);
        model.addAttribute("records", recordPage.getContent());
        model.addAttribute("size", pageSize);
        return "doctor/examination/history";
    }

    @GetMapping("/examinations/{id}")
    public String examinationDetail(
            @PathVariable Long id,
            Model model,
            HttpSession session
    ) {
        User currentUser = (User) session.getAttribute("currentUser");
        model.addAttribute("record", examinationService.findDoctorMedicalRecord(id, currentUser));
        return "doctor/examination/detail";
    }

    private int normalizePageSize(int size) {
        return Math.min(Math.max(size, 1), 50);
    }
}
