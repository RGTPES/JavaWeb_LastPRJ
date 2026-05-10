package org.example.javaweb_lastprj.dto;

public record AdminDashboardStats(
        long totalPatients,
        long totalDoctors,
        long totalMedicines,
        long lowStockMedicines,
        long todayAppointments,
        long pendingAppointments,
        long completedAppointments,
        long pendingPrescriptions,
        double totalRevenue,
        double monthlyRevenue
) {
}
