package org.example.javaweb_lastprj.repository;

import org.example.javaweb_lastprj.model.MedicalRecord;
import org.example.javaweb_lastprj.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    @Query("""
            select mr
            from MedicalRecord mr
            join mr.appointment a
            where a.patient = :patient
            order by mr.createdAt desc
            """)
    List<MedicalRecord> findRecentByPatient(@Param("patient") User patient, Pageable pageable);

    @Query("""
            select count(mr)
            from MedicalRecord mr
            join mr.appointment a
            where a.patient = :patient
            """)
    long countByPatient(@Param("patient") User patient);

    @Query("""
            select mr
            from MedicalRecord mr
            join mr.appointment a
            where a.patient = :patient
            order by mr.createdAt desc
            """)
    List<MedicalRecord> findByPatientOrderByCreatedAtDesc(@Param("patient") User patient);

    @Query("""
            select mr
            from MedicalRecord mr
            join mr.appointment a
            where a.patient = :patient
            order by mr.createdAt desc
            """)
    Page<MedicalRecord> findByPatientOrderByCreatedAtDesc(@Param("patient") User patient, Pageable pageable);
}
