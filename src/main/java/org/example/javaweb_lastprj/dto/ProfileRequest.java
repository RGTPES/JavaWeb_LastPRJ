package org.example.javaweb_lastprj.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfileRequest {

    private String fullName;

    private String phone;

    private String gender;

    private LocalDate dateOfBirth;

    private String address;
}
