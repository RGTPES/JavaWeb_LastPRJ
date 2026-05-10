package org.example.javaweb_lastprj.dto;

public record PatientDashboardStats(
        long totalAppointments,
        long upcomingAppointments,
        long completedAppointments,
        long cancelledAppointments,
        long medicalRecords
) {
}
