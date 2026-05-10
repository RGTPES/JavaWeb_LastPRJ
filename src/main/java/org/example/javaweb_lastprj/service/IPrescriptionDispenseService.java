package org.example.javaweb_lastprj.service;

import org.example.javaweb_lastprj.enums.PrescriptionStatus;
import org.example.javaweb_lastprj.model.Prescription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IPrescriptionDispenseService {

    List<Prescription> findPrescriptions(PrescriptionStatus status);

    Page<Prescription> findPrescriptions(PrescriptionStatus status, Pageable pageable);

    void dispensePrescription(Long prescriptionId);
}
