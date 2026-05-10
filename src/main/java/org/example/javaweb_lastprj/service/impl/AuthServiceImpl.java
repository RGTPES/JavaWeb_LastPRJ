package org.example.javaweb_lastprj.service.impl;


import org.example.javaweb_lastprj.dto.LoginRequest;
import org.example.javaweb_lastprj.dto.RegisterRequest;
import org.example.javaweb_lastprj.enums.Role;
import org.example.javaweb_lastprj.enums.UserStatus;
import org.example.javaweb_lastprj.model.User;
import org.example.javaweb_lastprj.model.UserProfile;
import org.example.javaweb_lastprj.repository.UserRepository;
import org.example.javaweb_lastprj.service.IAuthService;
import org.example.javaweb_lastprj.utils.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private final UserRepository userRepository;
    private static final String EMAIL_REGEX =
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    @Override
    public User register(RegisterRequest request) {
        validateRegister(request);

        String hashedPassword = PasswordUtil.hashPassword(request.getPassword());

        User user = User.builder()
                .email(request.getEmail().trim().toLowerCase())
                .passwordHash(hashedPassword)
                .role(Role.PATIENT)
                .status(UserStatus.ACTIVE)
                .build();
        UserProfile profile = UserProfile.builder()
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .gender(request.getGender())
                .address(request.getAddress())
                .user(user)
                .build();

        user.setProfile(profile);

        return userRepository.save(user);
    }

    @Override
    public User login(LoginRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new RuntimeException("Email không được để trống");
        }

        String email = request.getEmail().trim().toLowerCase();

        if (!email.matches(EMAIL_REGEX)) {
            throw new RuntimeException("Email không đúng định dạng");
        }

        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new RuntimeException("Mật khẩu không được để trống");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email hoặc mật khẩu không đúng"));

        if (user.getStatus() == UserStatus.BLOCKED) {
            throw new RuntimeException("Tài khoản đã bị khóa");
        }

        boolean passwordMatched = PasswordUtil.checkPassword(
                request.getPassword(),
                user.getPasswordHash()
        );

        if (!passwordMatched) {
            throw new RuntimeException("Email hoặc mật khẩu không đúng");
        }

        return user;
    }

    private void validateRegister(RegisterRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new RuntimeException("Email không được để trống");
        }

        String email = request.getEmail().trim().toLowerCase();

        if (!email.matches(EMAIL_REGEX)) {
            throw new RuntimeException("Email không đúng định dạng");
        }

        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email đã tồn tại");
        }

        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new RuntimeException("Mật khẩu không được để trống");
        }

        if (request.getConfirmPassword() == null || request.getConfirmPassword().isBlank()) {
            throw new RuntimeException("Xác nhận mật khẩu không được để trống");
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Mật khẩu xác nhận không khớp");
        }

        if (request.getPassword().length() < 6) {
            throw new RuntimeException("Mật khẩu phải có ít nhất 6 ký tự");
        }

        if (request.getFullName() == null || request.getFullName().isBlank()) {
            throw new RuntimeException("Họ tên không được để trống");
        }
    }
}
