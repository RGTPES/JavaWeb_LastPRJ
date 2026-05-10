package org.example.javaweb_lastprj.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.javaweb_lastprj.dto.ProfileRequest;
import org.example.javaweb_lastprj.model.User;
import org.example.javaweb_lastprj.model.UserProfile;
import org.example.javaweb_lastprj.repository.UserProfileRepository;
import org.example.javaweb_lastprj.repository.UserRepository;
import org.example.javaweb_lastprj.service.IProfileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements IProfileService {

    private static final String PHONE_REGEX = "^[0-9]{9,11}$";

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;

    @Override
    @Transactional(readOnly = true)
    public ProfileRequest getProfileRequest(User currentUser) {
        User user = findUser(currentUser);
        UserProfile profile = user.getProfile();

        if (profile == null) {
            return new ProfileRequest();
        }

        return ProfileRequest.builder()
                .fullName(profile.getFullName())
                .phone(profile.getPhone())
                .gender(profile.getGender())
                .dateOfBirth(profile.getDateOfBirth())
                .address(profile.getAddress())
                .build();
    }

    @Override
    @Transactional
    public User updateProfile(User currentUser, ProfileRequest request) {
        validate(request);

        User user = findUser(currentUser);
        UserProfile profile = userProfileRepository.findByUser(user)
                .orElseGet(() -> {
                    UserProfile newProfile = new UserProfile();
                    newProfile.setUser(user);
                    user.setProfile(newProfile);
                    return newProfile;
                });

        profile.setFullName(request.getFullName().trim());
        profile.setPhone(trimToNull(request.getPhone()));
        profile.setGender(trimToNull(request.getGender()));
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setAddress(trimToNull(request.getAddress()));

        userProfileRepository.save(profile);
        return findUser(user);
    }

    private User findUser(User user) {
        return userRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));
    }

    private void validate(ProfileRequest request) {
        if (request.getFullName() == null || request.getFullName().isBlank()) {
            throw new RuntimeException("Họ tên không được để trống");
        }

        String phone = trimToNull(request.getPhone());
        if (phone != null && !phone.matches(PHONE_REGEX)) {
            throw new RuntimeException("Số điện thoại phải gồm 9 đến 11 chữ số");
        }

        if (request.getDateOfBirth() != null && request.getDateOfBirth().isAfter(LocalDate.now())) {
            throw new RuntimeException("Ngày sinh không được lớn hơn ngày hiện tại");
        }
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
