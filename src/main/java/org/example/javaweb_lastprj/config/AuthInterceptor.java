package org.example.javaweb_lastprj.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.javaweb_lastprj.enums.Role;
import org.example.javaweb_lastprj.model.User;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) throws Exception {

        String uri = request.getRequestURI();

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("currentUser") == null) {
            response.sendRedirect("/login");
            return false;
        }

        User currentUser = (User) session.getAttribute("currentUser");
        Role role = currentUser.getRole();

        if (uri.startsWith("/admin") && role != Role.ADMIN) {
            response.sendRedirect("/access-denied");
            return false;
        }

        if (uri.startsWith("/doctor") && role != Role.DOCTOR) {
            response.sendRedirect("/access-denied");
            return false;
        }

        if (uri.startsWith("/patient") && role != Role.PATIENT) {
            response.sendRedirect("/access-denied");
            return false;
        }

        return true;
    }
}