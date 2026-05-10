package org.example.javaweb_lastprj.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.javaweb_lastprj.model.Medicine;
import org.example.javaweb_lastprj.service.IMedicineService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/medicines")
public class MedicineController {

    private final IMedicineService medicineService;

    @GetMapping
    public String list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model
    ) {
        int pageSize = normalizePageSize(size);
        Pageable pageable = PageRequest.of(Math.max(page, 0), pageSize, Sort.by("id").descending());
        Page<Medicine> medicinePage = medicineService.findPage(keyword, pageable);

        model.addAttribute("medicinePage", medicinePage);
        model.addAttribute("medicines", medicinePage.getContent());
        model.addAttribute("keyword", keyword);
        model.addAttribute("size", pageSize);
        return "admin/medicine/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("medicine", new Medicine());
        return "admin/medicine/form";
    }

    @PostMapping("/save")
    public String save(
            @Valid @ModelAttribute Medicine medicine,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("medicine", medicine);
            return "admin/medicine/form";
        }

        try {
            medicineService.save(medicine);
            redirectAttributes.addFlashAttribute("success", "Lưu thuốc thành công");
            return "redirect:/admin/medicines";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("medicine", medicine);
            return "admin/medicine/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String editForm(
            @PathVariable Long id,
            Model model
    ) {
        Medicine medicine = medicineService.findById(id);
        model.addAttribute("medicine", medicine);
        return "admin/medicine/form";
    }

    @PostMapping("/delete/{id}")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes
    ) {
        try {
            medicineService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Xóa thuốc thành công");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/medicines";
    }

    private int normalizePageSize(int size) {
        return Math.min(Math.max(size, 1), 50);
    }
}
