package org.example.javaweb_lastprj.service;


import org.example.javaweb_lastprj.dto.LoginRequest;
import org.example.javaweb_lastprj.dto.RegisterRequest;
import org.example.javaweb_lastprj.model.User;

public interface IAuthService {

    User register(RegisterRequest request);

    User login(LoginRequest request);
}
