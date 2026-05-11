package org.example.javaweb_lastprj.service;

import org.example.javaweb_lastprj.dto.ExaminationRequest;
import org.example.javaweb_lastprj.model.Appointment;
import org.example.javaweb_lastprj.model.MedicalRecord;
import org.example.javaweb_lastprj.model.Medicine;
import org.example.javaweb_lastprj.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IExaminationService {

    Appointment findDoctorAppointment(Long appointmentId, User doctorUser);

    List<Medicine> findActiveMedicines();

    MedicalRecord completeExamination(Long appointmentId, ExaminationRequest request, User doctorUser);

    Page<MedicalRecord> findDoctorExaminationHistory(User doctorUser, Pageable pageable);

    MedicalRecord findDoctorMedicalRecord(Long recordId, User doctorUser);
}
