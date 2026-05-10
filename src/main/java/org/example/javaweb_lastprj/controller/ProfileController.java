package org.example.javaweb_lastprj.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.example.javaweb_lastprj.dto.ProfileRequest;
import org.example.javaweb_lastprj.enums.Role;
import org.example.javaweb_lastprj.model.User;
import org.example.javaweb_lastprj.service.IProfileService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/profile")
public class ProfileController {

    private final IProfileService profileService;

    @GetMapping
    public String profile(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("dashboardUrl", dashboardUrl(currentUser));
        return "profile/view";
    }

    @GetMapping("/edit")
    public String editProfile(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        model.addAttribute("profileRequest", profileService.getProfileRequest(currentUser));
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("dashboardUrl", dashboardUrl(currentUser));
        return "profile/form";
    }

    @PostMapping("/update")
    public String updateProfile(
            @ModelAttribute ProfileRequest profileRequest,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        User currentUser = (User) session.getAttribute("currentUser");

        try {
            User updatedUser = profileService.updateProfile(currentUser, profileRequest);
            session.setAttribute("currentUser", updatedUser);
            session.setAttribute("currentRole", updatedUser.getRole());
            redirectAttributes.addFlashAttribute("success", "Cập nhật hồ sơ thành công");
            return "redirect:/profile";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("profileRequest", profileRequest);
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("dashboardUrl", dashboardUrl(currentUser));
            return "profile/form";
        }
    }

    private String dashboardUrl(User user) {
        if (user.getRole() == Role.ADMIN) {
            return "/admin/dashboard";
        }

        if (user.getRole() == Role.DOCTOR) {
            return "/doctor/dashboard";
        }

        return "/patient/dashboard";
    }
}
