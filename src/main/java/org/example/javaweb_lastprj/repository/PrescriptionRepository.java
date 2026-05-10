package org.example.javaweb_lastprj.repository;

import org.example.javaweb_lastprj.enums.PrescriptionStatus;
import org.example.javaweb_lastprj.model.Prescription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    long countByStatus(PrescriptionStatus status);

    List<Prescription> findAllByOrderByCreatedAtDesc();

    List<Prescription> findByStatusOrderByCreatedAtDesc(PrescriptionStatus status);

    Page<Prescription> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<Prescription> findByStatusOrderByCreatedAtDesc(PrescriptionStatus status, Pageable pageable);
}
