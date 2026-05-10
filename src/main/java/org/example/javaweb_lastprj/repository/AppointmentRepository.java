package org.example.javaweb_lastprj.repository;

import org.example.javaweb_lastprj.enums.AppointmentStatus;
import org.example.javaweb_lastprj.model.Appointment;
import org.example.javaweb_lastprj.model.Doctor;
import org.example.javaweb_lastprj.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @Query(value = """
            SELECT COUNT(*)
            FROM appointments
            WHERE status = :#{#status.name()}
            """, nativeQuery = true)
    long countByStatus(@Param("status") AppointmentStatus status);

    @Query(value = """
            SELECT COUNT(*)
            FROM appointments
            WHERE appointment_date = :appointmentDate
            """, nativeQuery = true)
    long countByAppointmentDate(@Param("appointmentDate") LocalDate appointmentDate);

    @Query(value = """
            SELECT COUNT(*)
            FROM appointments
            WHERE patient_id = :#{#patient.id}
            """, nativeQuery = true)
    long countByPatient(@Param("patient") User patient);

    @Query(value = """
            SELECT COUNT(*)
            FROM appointments
            WHERE patient_id = :#{#patient.id}
              AND status = :#{#status.name()}
            """, nativeQuery = true)
    long countByPatientAndStatus(
            @Param("patient") User patient,
            @Param("status") AppointmentStatus status
    );

    @Query(value = """
            SELECT CASE WHEN COUNT(*) > 0 THEN TRUE ELSE FALSE END
            FROM appointments
            WHERE doctor_id = :#{#doctor.id}
              AND appointment_date = :appointmentDate
              AND start_time = :startTime
              AND status <> :#{#status.name()}
            """, nativeQuery = true)
    boolean existsByDoctorAndAppointmentDateAndStartTimeAndStatusNot(
            @Param("doctor") Doctor doctor,
            @Param("appointmentDate") LocalDate appointmentDate,
            @Param("startTime") LocalTime startTime,
            @Param("status") AppointmentStatus status
    );

    @Query(value = """
            SELECT COUNT(*)
            FROM appointments
            WHERE doctor_id = :doctorId
              AND appointment_date = :appointmentDate
              AND start_time = :startTime
              AND status <> 'CANCELLED'
            """, nativeQuery = true)
    long countDoctorSlotConflicts(
            @Param("doctorId") Long doctorId,
            @Param("appointmentDate") LocalDate appointmentDate,
            @Param("startTime") LocalTime startTime
    );

    @Query(value = """
            SELECT COUNT(*)
            FROM appointments
            WHERE patient_id = :patientId
              AND appointment_date = :appointmentDate
              AND start_time = :startTime
              AND status <> 'CANCELLED'
            """, nativeQuery = true)
    long countPatientTimeConflicts(
            @Param("patientId") Long patientId,
            @Param("appointmentDate") LocalDate appointmentDate,
            @Param("startTime") LocalTime startTime
    );

    @Query(value = """
            SELECT *
            FROM appointments
            WHERE doctor_id = :#{#doctor.id}
              AND status = :#{#status.name()}
            ORDER BY appointment_date ASC, start_time ASC
            """, nativeQuery = true)
    List<Appointment> findByDoctorAndStatusOrderByAppointmentDateAscStartTimeAsc(
            @Param("doctor") Doctor doctor,
            @Param("status") AppointmentStatus status
    );

    @Query(
            value = """
                    SELECT *
                    FROM appointments
                    WHERE doctor_id = :#{#doctor.id}
                      AND status = :#{#status.name()}
                    ORDER BY appointment_date ASC, start_time ASC
                    """,
            countQuery = """
                    SELECT COUNT(*)
                    FROM appointments
                    WHERE doctor_id = :#{#doctor.id}
                      AND status = :#{#status.name()}
                    """,
            nativeQuery = true
    )
    Page<Appointment> findByDoctorAndStatusOrderByAppointmentDateAscStartTimeAsc(
            @Param("doctor") Doctor doctor,
            @Param("status") AppointmentStatus status,
            Pageable pageable
    );

    @Query(value = """
            SELECT *
            FROM appointments
            WHERE id = :id
              AND doctor_id = :#{#doctor.id}
            LIMIT 1
            """, nativeQuery = true)
    Optional<Appointment> findByIdAndDoctor(
            @Param("id") Long id,
            @Param("doctor") Doctor doctor
    );

    @Query(value = """
            SELECT COUNT(*)
            FROM appointments
            WHERE patient_id = :#{#patient.id}
              AND appointment_date >= :today
              AND status <> 'CANCELLED'
            """, nativeQuery = true)
    long countUpcomingByPatient(
            @Param("patient") User patient,
            @Param("today") LocalDate today
    );

    @Query(value = """
            SELECT *
            FROM appointments
            WHERE patient_id = :#{#patient.id}
            ORDER BY appointment_date DESC, start_time DESC
            LIMIT 5
            """, nativeQuery = true)
    List<Appointment> findTop5ByPatientOrderByAppointmentDateDescStartTimeDesc(
            @Param("patient") User patient
    );

    @Query(value = """
            SELECT *
            FROM appointments
            WHERE patient_id = :#{#patient.id}
            ORDER BY appointment_date DESC, start_time DESC
            """, nativeQuery = true)
    List<Appointment> findByPatientOrderByLatest(
            @Param("patient") User patient
    );

    @Query(
            value = """
                    SELECT *
                    FROM appointments
                    WHERE patient_id = :#{#patient.id}
                    ORDER BY appointment_date DESC, start_time DESC
                    """,
            countQuery = """
                    SELECT COUNT(*)
                    FROM appointments
                    WHERE patient_id = :#{#patient.id}
                    """,
            nativeQuery = true
    )
    Page<Appointment> findByPatientOrderByLatest(
            @Param("patient") User patient,
            Pageable pageable
    );
}
