package org.example.javaweb_lastprj.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.example.javaweb_lastprj.dto.AppointmentBookingRequest;
import org.example.javaweb_lastprj.model.Appointment;
import org.example.javaweb_lastprj.model.MedicalRecord;
import org.example.javaweb_lastprj.model.User;
import org.example.javaweb_lastprj.service.IAppointmentService;
import org.example.javaweb_lastprj.service.IMedicalRecordService;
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
@RequestMapping("/patient")
public class PatientAppointmentController {

    private final IAppointmentService appointmentService;
    private final IMedicalRecordService medicalRecordService;

    @GetMapping("/appointments/book")
    public String bookingForm(
            @RequestParam(required = false) Long specialtyId,
            Model model
    ) {
        AppointmentBookingRequest request = new AppointmentBookingRequest();
        request.setSpecialtyId(specialtyId);
        addBookingModel(model, request);
        return "patient/appointment/form";
    }

    @PostMapping("/appointments/book")
    public String bookAppointment(
            @ModelAttribute AppointmentBookingRequest bookingRequest,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            User currentUser = (User) session.getAttribute("currentUser");
            appointmentService.bookAppointment(bookingRequest, currentUser);
            redirectAttributes.addFlashAttribute("success", "Đặt lịch khám thành công");
            return "redirect:/patient/appointments";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            addBookingModel(model, bookingRequest);
            return "patient/appointment/form";
        }
    }

    @GetMapping("/appointments")
    public String appointments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model,
            HttpSession session
    ) {
        User currentUser = (User) session.getAttribute("currentUser");
        int pageSize = normalizePageSize(size);
        Pageable pageable = PageRequest.of(Math.max(page, 0), pageSize);
        Page<Appointment> appointmentPage = appointmentService.findPatientAppointments(currentUser, pageable);

        model.addAttribute("appointmentPage", appointmentPage);
        model.addAttribute("appointments", appointmentPage.getContent());
        model.addAttribute("size", pageSize);
        return "patient/appointment/list";
    }

    @PostMapping("/appointments/{id}/cancel")
    public String cancelAppointment(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        try {
            User currentUser = (User) session.getAttribute("currentUser");
            appointmentService.cancelAppointment(id, currentUser);
            redirectAttributes.addFlashAttribute("success", "Hủy lịch khám thành công");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/patient/appointments";
    }

    @GetMapping("/medical-records")
    public String medicalRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model,
            HttpSession session
    ) {
        User currentUser = (User) session.getAttribute("currentUser");
        int pageSize = normalizePageSize(size);
        Pageable pageable = PageRequest.of(Math.max(page, 0), pageSize);
        Page<MedicalRecord> recordPage = medicalRecordService.findPatientRecords(currentUser, pageable);

        model.addAttribute("recordPage", recordPage);
        model.addAttribute("records", recordPage.getContent());
        model.addAttribute("size", pageSize);
        return "patient/medical-record/list";
    }

    @GetMapping("/medical-records/{id}")
    public String medicalRecordDetail(
            @PathVariable Long id,
            Model model,
            HttpSession session
    ) {
        User currentUser = (User) session.getAttribute("currentUser");
        model.addAttribute("record", medicalRecordService.findPatientRecord(id, currentUser));
        return "patient/medical-record/detail";
    }

    private void addBookingModel(Model model, AppointmentBookingRequest request) {
        model.addAttribute("bookingRequest", request);
        model.addAttribute("specialties", appointmentService.findAllSpecialties());
        model.addAttribute("doctors", appointmentService.findDoctors(request.getSpecialtyId()));
    }

    private int normalizePageSize(int size) {
        return Math.min(Math.max(size, 1), 50);
    }
}
