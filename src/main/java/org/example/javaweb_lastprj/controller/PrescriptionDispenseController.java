package org.example.javaweb_lastprj.controller;

import lombok.RequiredArgsConstructor;
import org.example.javaweb_lastprj.enums.PrescriptionStatus;
import org.example.javaweb_lastprj.model.Prescription;
import org.example.javaweb_lastprj.service.IPrescriptionDispenseService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/prescriptions")
public class PrescriptionDispenseController {

    private final IPrescriptionDispenseService prescriptionDispenseService;

    @GetMapping
    public String list(
            @RequestParam(required = false) PrescriptionStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model
    ) {
        int pageSize = normalizePageSize(size);
        Pageable pageable = PageRequest.of(Math.max(page, 0), pageSize);
        Page<Prescription> prescriptionPage = prescriptionDispenseService.findPrescriptions(status, pageable);

        model.addAttribute("prescriptionPage", prescriptionPage);
        model.addAttribute("prescriptions", prescriptionPage.getContent());
        model.addAttribute("statuses", PrescriptionStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("size", pageSize);
        return "admin/prescription/list";
    }

    @PostMapping("/{id}/dispense")
    public String dispense(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        try {
            prescriptionDispenseService.dispensePrescription(id);
            redirectAttributes.addFlashAttribute("success", "Cấp phát thuốc thành công");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/prescriptions";
    }

    private int normalizePageSize(int size) {
        return Math.min(Math.max(size, 1), 50);
    }
}
