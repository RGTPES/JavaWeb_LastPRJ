package org.example.javaweb_lastprj.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.javaweb_lastprj.dto.AdminDashboardStats;
import org.example.javaweb_lastprj.dto.DoctorDashboardItem;
import org.example.javaweb_lastprj.dto.PatientDashboardStats;
import org.example.javaweb_lastprj.enums.AppointmentStatus;
import org.example.javaweb_lastprj.enums.PaymentStatus;
import org.example.javaweb_lastprj.enums.PrescriptionStatus;
import org.example.javaweb_lastprj.enums.Role;
import org.example.javaweb_lastprj.model.Appointment;
import org.example.javaweb_lastprj.model.Doctor;
import org.example.javaweb_lastprj.model.MedicalRecord;
import org.example.javaweb_lastprj.model.User;
import org.example.javaweb_lastprj.repository.AppointmentRepository;
import org.example.javaweb_lastprj.repository.DoctorRepository;
import org.example.javaweb_lastprj.repository.MedicalRecordRepository;
import org.example.javaweb_lastprj.repository.MedicineRepository;
import org.example.javaweb_lastprj.repository.PaymentRepository;
import org.example.javaweb_lastprj.repository.PrescriptionRepository;
import org.example.javaweb_lastprj.repository.UserRepository;
import org.example.javaweb_lastprj.service.IDashboardService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements IDashboardService {

    private static final int LOW_STOCK_LIMIT = 10;

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final MedicineRepository medicineRepository;
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final PaymentRepository paymentRepository;
    private final MedicalRecordRepository medicalRecordRepository;

    @Override
    public AdminDashboardStats getAdminStats() {
        LocalDate today = LocalDate.now();
        Double totalRevenue = paymentRepository.sumAmountByPaymentStatus(PaymentStatus.SUCCESS);
        Double monthlyRevenue = paymentRepository.sumAmountByPaymentStatusAndPaidMonth(
                PaymentStatus.SUCCESS,
                today.getYear(),
                today.getMonthValue()
        );

        return new AdminDashboardStats(
                userRepository.countByRole(Role.PATIENT),
                userRepository.countByRole(Role.DOCTOR),
                medicineRepository.countByActiveTrue(),
                medicineRepository.countLowStockMedicines(LOW_STOCK_LIMIT),
                appointmentRepository.countByAppointmentDate(today),
                appointmentRepository.countByStatus(AppointmentStatus.PENDING),
                appointmentRepository.countByStatus(AppointmentStatus.COMPLETED),
                prescriptionRepository.countByStatus(PrescriptionStatus.PENDING_DISPENSE),
                totalRevenue == null ? 0 : totalRevenue,
                monthlyRevenue == null ? 0 : monthlyRevenue
        );
    }

    @Override
    public List<DoctorDashboardItem> getTopDoctors() {
        return doctorRepository.findDoctorAppointmentCounts(PageRequest.of(0, 5))
                .stream()
                .map(row -> {
                    Doctor doctor = (Doctor) row[0];
                    Long appointmentCount = (Long) row[1];
                    User doctorUser = doctor.getUser();
                    String doctorName = doctorUser.getProfile() != null
                            ? doctorUser.getProfile().getFullName()
                            : doctorUser.getEmail();
                    String specialtyName = doctor.getSpecialty() != null
                            ? doctor.getSpecialty().getName()
                            : "Chưa phân khoa";

                    return new DoctorDashboardItem(
                            doctor.getId(),
                            doctorName,
                            specialtyName,
                            appointmentCount
                    );
                })
                .toList();
    }

    @Override
    public PatientDashboardStats getPatientStats(User patient) {
        return new PatientDashboardStats(
                appointmentRepository.countByPatient(patient),
                appointmentRepository.countUpcomingByPatient(patient, LocalDate.now()),
                appointmentRepository.countByPatientAndStatus(patient, AppointmentStatus.COMPLETED),
                appointmentRepository.countByPatientAndStatus(patient, AppointmentStatus.CANCELLED),
                medicalRecordRepository.countByPatient(patient)
        );
    }

    @Override
    public List<Appointment> getRecentPatientAppointments(User patient) {
        return appointmentRepository.findTop5ByPatientOrderByAppointmentDateDescStartTimeDesc(patient);
    }

    @Override
    public List<MedicalRecord> getRecentPatientMedicalRecords(User patient) {
        return medicalRecordRepository.findRecentByPatient(patient, PageRequest.of(0, 5));
    }
}
