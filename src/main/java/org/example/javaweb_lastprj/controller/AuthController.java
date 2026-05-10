package org.example.javaweb_lastprj.controller;


import org.example.javaweb_lastprj.dto.LoginRequest;
import org.example.javaweb_lastprj.dto.RegisterRequest;
import org.example.javaweb_lastprj.enums.Role;
import org.example.javaweb_lastprj.model.User;
import org.example.javaweb_lastprj.service.IAuthService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final IAuthService authService;

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @ModelAttribute RegisterRequest registerRequest,
            Model model
    ) {
        try {
            authService.register(registerRequest);
            return "redirect:/login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("registerRequest", registerRequest);
            return "auth/register";
        }
    }

    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("loginRequest", new LoginRequest());
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(
            @ModelAttribute LoginRequest loginRequest,
            HttpSession session,
            Model model
    ) {
        try {
            User user = authService.login(loginRequest);

            session.setAttribute("currentUser", user);
            session.setAttribute("currentRole", user.getRole());

            if (user.getRole() == Role.ADMIN) {
                return "redirect:/admin/dashboard";
            }

            if (user.getRole() == Role.DOCTOR) {
                return "redirect:/doctor/dashboard";
            }

            return "redirect:/patient/dashboard";

        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("loginRequest", loginRequest);
            return "auth/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
