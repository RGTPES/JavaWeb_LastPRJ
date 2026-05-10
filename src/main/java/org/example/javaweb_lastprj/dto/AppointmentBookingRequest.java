package org.example.javaweb_lastprj.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentBookingRequest {

    private Long specialtyId;

    private Long doctorId;

    private LocalDate appointmentDate;

    private LocalTime startTime;

    private String reason;
}
