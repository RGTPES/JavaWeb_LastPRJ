package org.example.javaweb_lastprj.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.javaweb_lastprj.model.MedicalRecord;
import org.example.javaweb_lastprj.model.User;
import org.example.javaweb_lastprj.repository.MedicalRecordRepository;
import org.example.javaweb_lastprj.service.IMedicalRecordService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MedicalRecordServiceImpl implements IMedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;

    @Override
    public List<MedicalRecord> findPatientRecords(User patient) {
        return medicalRecordRepository.findByPatientOrderByCreatedAtDesc(patient);
    }

    @Override
    public Page<MedicalRecord> findPatientRecords(User patient, Pageable pageable) {
        return medicalRecordRepository.findByPatientOrderByCreatedAtDesc(patient, pageable);
    }

    @Override
    public MedicalRecord findPatientRecord(Long id, User patient) {
        MedicalRecord record = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bệnh án"));

        if (!record.getAppointment().getPatient().getId().equals(patient.getId())) {
            throw new RuntimeException("Bạn không có quyền xem bệnh án này");
        }

        return record;
    }
}
