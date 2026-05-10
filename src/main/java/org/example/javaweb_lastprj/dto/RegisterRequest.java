package org.example.javaweb_lastprj.dto;

import org.example.javaweb_lastprj.enums.Role;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {

    private String email;

    private String password;

    private String confirmPassword;

    private String fullName;

    private String phone;

    private String gender;

    private String address;

    private Role role;
}
