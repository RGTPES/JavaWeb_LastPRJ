package org.example.javaweb_lastprj.dto;

public record DoctorDashboardItem(
        Long doctorId,
        String doctorName,
        String specialtyName,
        long appointmentCount
) {
}
