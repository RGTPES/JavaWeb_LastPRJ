package org.example.javaweb_lastprj.service;

import org.example.javaweb_lastprj.model.MedicalRecord;
import org.example.javaweb_lastprj.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IMedicalRecordService {

    List<MedicalRecord> findPatientRecords(User patient);

    Page<MedicalRecord> findPatientRecords(User patient, Pageable pageable);

    MedicalRecord findPatientRecord(Long id, User patient);
}
