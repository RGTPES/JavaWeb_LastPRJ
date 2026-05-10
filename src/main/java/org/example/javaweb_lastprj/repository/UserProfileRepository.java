package org.example.javaweb_lastprj.repository;

import org.example.javaweb_lastprj.model.User;
import org.example.javaweb_lastprj.model.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    Optional<UserProfile> findByUser(User user);
}
