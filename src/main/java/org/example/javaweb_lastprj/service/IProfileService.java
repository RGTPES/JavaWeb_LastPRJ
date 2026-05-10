package org.example.javaweb_lastprj.service;

import org.example.javaweb_lastprj.dto.ProfileRequest;
import org.example.javaweb_lastprj.model.User;

public interface IProfileService {

    ProfileRequest getProfileRequest(User currentUser);

    User updateProfile(User currentUser, ProfileRequest request);
}
