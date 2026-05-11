package org.example.javaweb_lastprj.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.javaweb_lastprj.dto.ExaminationRequest;
import org.example.javaweb_lastprj.enums.AppointmentStatus;
import org.example.javaweb_lastprj.enums.PrescriptionStatus;
import org.example.javaweb_lastprj.model.Appointment;
import org.example.javaweb_lastprj.model.Doctor;
import org.example.javaweb_lastprj.model.MedicalRecord;
import org.example.javaweb_lastprj.model.Medicine;
import org.example.javaweb_lastprj.model.Prescription;
import org.example.javaweb_lastprj.model.PrescriptionDetail;
import org.example.javaweb_lastprj.model.User;
import org.example.javaweb_lastprj.repository.AppointmentRepository;
import org.example.javaweb_lastprj.repository.DoctorRepository;
import org.example.javaweb_lastprj.repository.MedicalRecordRepository;
import org.example.javaweb_lastprj.repository.MedicineRepository;
import org.example.javaweb_lastprj.service.IExaminationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExaminationServiceImpl implements IExaminationService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final MedicineRepository medicineRepository;
    private final MedicalRecordRepository medicalRecordRepository;

    @Override
    @Transactional(readOnly = true)
    public Appointment findDoctorAppointment(Long appointmentId, User doctorUser) {
        Doctor doctor = findDoctor(doctorUser);
        return appointmentRepository.findByIdAndDoctor(appointmentId, doctor)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lịch khám của bác sĩ"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Medicine> findActiveMedicines() {
        return medicineRepository.findByActiveTrue();
    }

    @Override
    @Transactional
    public MedicalRecord completeExamination(Long appointmentId, ExaminationRequest request, User doctorUser) {
        Appointment appointment = findDoctorAppointment(appointmentId, doctorUser);

        if (appointment.getStatus() != AppointmentStatus.PENDING
                && appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new RuntimeException("Chỉ được khám lịch đang chờ khám hoặc đã xác nhận");
        }

        if (appointment.getMedicalRecord() != null) {
            throw new RuntimeException("Lich kham nay da co ho so kham, khong the kham lai");
        }

        validateExamination(request);

        MedicalRecord medicalRecord = MedicalRecord.builder()
                .appointment(appointment)
                .symptoms(request.getSymptoms().trim())
                .diagnosis(request.getDiagnosis().trim())
                .treatmentPlan(trimToNull(request.getTreatmentPlan()))
                .prescriptions(new ArrayList<>())
                .medicalTests(new ArrayList<>())
                .build();

        Prescription prescription = Prescription.builder()
                .medicalRecord(medicalRecord)
                .status(PrescriptionStatus.PENDING_DISPENSE)
                .prescriptionDetails(new ArrayList<>())
                .build();

        addPrescriptionDetails(request, prescription);

        if (!prescription.getPrescriptionDetails().isEmpty()) {
            medicalRecord.getPrescriptions().add(prescription);
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointment.setMedicalRecord(medicalRecord);

        return appointmentRepository.save(appointment).getMedicalRecord();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MedicalRecord> findDoctorExaminationHistory(User doctorUser, Pageable pageable) {
        Doctor doctor = findDoctor(doctorUser);
        return medicalRecordRepository.findByDoctorOrderByAppointmentLatest(doctor, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public MedicalRecord findDoctorMedicalRecord(Long recordId, User doctorUser) {
        Doctor doctor = findDoctor(doctorUser);
        return medicalRecordRepository.findByIdAndDoctor(recordId, doctor)
                .orElseThrow(() -> new RuntimeException("Khong tim thay ho so kham cua bac si"));
    }

    private Doctor findDoctor(User doctorUser) {
        return doctorRepository.findByUser(doctorUser)
                .orElseThrow(() -> new RuntimeException("Tài khoản bác sĩ chưa có hồ sơ bác sĩ"));
    }

    private void validateExamination(ExaminationRequest request) {
        if (request.getSymptoms() == null || request.getSymptoms().isBlank()) {
            throw new RuntimeException("Triệu chứng không được để trống");
        }

        if (request.getDiagnosis() == null || request.getDiagnosis().isBlank()) {
            throw new RuntimeException("Chẩn đoán không được để trống");
        }
    }

    private void addPrescriptionDetails(ExaminationRequest request, Prescription prescription) {
        List<Long> medicineIds = request.getMedicineIds();
        List<Integer> quantities = request.getQuantities();

        if (medicineIds == null) {
            return;
        }

        for (int i = 0; i < medicineIds.size(); i++) {
            Long medicineId = medicineIds.get(i);
            if (medicineId == null) {
                continue;
            }

            Integer quantity = getAt(quantities, i);
            if (quantity == null || quantity <= 0) {
                throw new RuntimeException("Số lượng thuốc phải lớn hơn 0");
            }

            Medicine medicine = medicineRepository.findById(medicineId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc trong đơn"));

            PrescriptionDetail exit = prescription.getPrescriptionDetails().stream().filter(d -> d.getMedicine().getId().equals(medicineId)).findFirst().orElse(null);
            if ( exit != null) {
                exit.setQuantity(exit.getQuantity() + quantity);
            }else{
                PrescriptionDetail detail = PrescriptionDetail.builder()
                        .prescription(prescription)
                        .medicine(medicine)
                        .quantity(quantity)
                        .dosage(trimToNull(getAt(request.getDosages(), i)))
                        .instruction(trimToNull(getAt(request.getInstructions(), i)))
                        .build();

                prescription.getPrescriptionDetails().add(detail);
            }
            }

    }

    private <T> T getAt(List<T> values, int index) {
        if (values == null || index >= values.size()) {
            return null;
        }
        return values.get(index);
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
