package org.example.javaweb_lastprj.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.javaweb_lastprj.dto.AppointmentBookingRequest;
import org.example.javaweb_lastprj.enums.AppointmentStatus;
import org.example.javaweb_lastprj.model.Appointment;
import org.example.javaweb_lastprj.model.Doctor;
import org.example.javaweb_lastprj.model.Specialty;
import org.example.javaweb_lastprj.model.User;
import org.example.javaweb_lastprj.repository.AppointmentRepository;
import org.example.javaweb_lastprj.repository.DoctorRepository;
import org.example.javaweb_lastprj.repository.SpecialtyRepository;
import org.example.javaweb_lastprj.service.IAppointmentService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements IAppointmentService {

    private static final int DEFAULT_SLOT_MINUTES = 30;

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final SpecialtyRepository specialtyRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Specialty> findAllSpecialties() {
        return specialtyRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Doctor> findDoctors(Long specialtyId) {
        if (specialtyId == null) {
            return doctorRepository.findAll();
        }

        Specialty specialty = specialtyRepository.findById(specialtyId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chuyên khoa"));
        return doctorRepository.findBySpecialty(specialty);
    }

    @Override
    @Transactional
    public Appointment bookAppointment(AppointmentBookingRequest request, User patient) {
        validateBookingRequest(request);

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bác sĩ"));

        LocalDateTime appointmentDateTime = LocalDateTime.of(
                request.getAppointmentDate(),
                request.getStartTime()
        );

        if (!appointmentDateTime.isAfter(LocalDateTime.now())) {
            throw new RuntimeException("Không thể đặt lịch trong quá khứ");
        }

        long doctorSlotConflicts = appointmentRepository.countDoctorSlotConflicts(
                doctor.getId(),
                request.getAppointmentDate(),
                request.getStartTime()
        );

        if (doctorSlotConflicts > 0) {
            throw new RuntimeException("Khung giờ này đã có bệnh nhân khác đặt");
        }

        long patientTimeConflicts = appointmentRepository.countPatientTimeConflicts(
                patient.getId(),
                request.getAppointmentDate(),
                request.getStartTime()
        );

        if (patientTimeConflicts > 0) {
            throw new RuntimeException("Bạn đã có lịch khám trong khung giờ này");
        }

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .appointmentDate(request.getAppointmentDate())
                .startTime(request.getStartTime())
                .endTime(request.getStartTime().plusMinutes(DEFAULT_SLOT_MINUTES))
                .reason(trimToNull(request.getReason()))
                .status(AppointmentStatus.PENDING)
                .build();

        try {
            return appointmentRepository.save(appointment);
        } catch (DataIntegrityViolationException e) {
            throw new RuntimeException("Khung giờ này vừa được đặt, vui lòng chọn giờ khác");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Appointment> findPatientAppointments(User patient) {
        return appointmentRepository.findByPatientOrderByLatest(patient);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Appointment> findPatientAppointments(User patient, Pageable pageable) {
        return appointmentRepository.findByPatientOrderByLatest(patient, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Appointment> findPendingAppointmentsForDoctor(User doctorUser) {
        Doctor doctor = doctorRepository.findByUser(doctorUser)
                .orElseThrow(() -> new RuntimeException("Tài khoản bác sĩ chưa có hồ sơ bác sĩ"));
        return appointmentRepository.findByDoctorAndStatusOrderByAppointmentDateAscStartTimeAsc(
                doctor,
                AppointmentStatus.PENDING
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Appointment> findPendingAppointmentsForDoctor(User doctorUser, Pageable pageable) {
        Doctor doctor = doctorRepository.findByUser(doctorUser)
                .orElseThrow(() -> new RuntimeException("Tài khoản bác sĩ chưa có hồ sơ bác sĩ"));
        return appointmentRepository.findByDoctorAndStatusOrderByAppointmentDateAscStartTimeAsc(
                doctor,
                AppointmentStatus.PENDING,
                pageable
        );
    }

    @Override
    @Transactional
    public void cancelAppointment(Long appointmentId, User patient) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch khám"));

        if (!appointment.getPatient().getId().equals(patient.getId())) {
            throw new RuntimeException("Bạn không có quyền hủy lịch này");
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new RuntimeException("Lịch khám đã được hủy trước đó");
        }

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new RuntimeException("Không thể hủy lịch đã hoàn thành");
        }

        LocalDateTime appointmentDateTime = LocalDateTime.of(
                appointment.getAppointmentDate(),
                appointment.getStartTime()
        );
        long hoursUntilAppointment = ChronoUnit.HOURS.between(LocalDateTime.now(), appointmentDateTime);

        if (hoursUntilAppointment < 24) {
            throw new RuntimeException("Chỉ được hủy lịch trước giờ khám ít nhất 24 giờ");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
    }

    private void validateBookingRequest(AppointmentBookingRequest request) {
        if (request.getDoctorId() == null) {
            throw new RuntimeException("Vui lòng chọn bác sĩ");
        }

        if (request.getAppointmentDate() == null) {
            throw new RuntimeException("Vui lòng chọn ngày khám");
        }

        if (request.getStartTime() == null) {
            throw new RuntimeException("Vui lòng chọn giờ khám");
        }

        LocalTime startTime = request.getStartTime();
        if (startTime.getMinute() != 0 && startTime.getMinute() != 30) {
            throw new RuntimeException("Giờ khám phải theo khung 30 phút");
        }

        if (request.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("Không thể đặt lịch trong quá khứ");
        }
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
