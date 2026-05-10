package org.example.javaweb_lastprj.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.javaweb_lastprj.enums.PrescriptionStatus;
import org.example.javaweb_lastprj.model.Medicine;
import org.example.javaweb_lastprj.model.Prescription;
import org.example.javaweb_lastprj.model.PrescriptionDetail;
import org.example.javaweb_lastprj.repository.MedicineRepository;
import org.example.javaweb_lastprj.repository.PrescriptionRepository;
import org.example.javaweb_lastprj.service.IPrescriptionDispenseService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PrescriptionDispenseServiceImpl implements IPrescriptionDispenseService {

    private final PrescriptionRepository prescriptionRepository;
    private final MedicineRepository medicineRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Prescription> findPrescriptions(PrescriptionStatus status) {
        if (status == null) {
            return prescriptionRepository.findAllByOrderByCreatedAtDesc();
        }

        return prescriptionRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Prescription> findPrescriptions(PrescriptionStatus status, Pageable pageable) {
        if (status == null) {
            return prescriptionRepository.findAllByOrderByCreatedAtDesc(pageable);
        }

        return prescriptionRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
    }

    @Override
    @Transactional
    public void dispensePrescription(Long prescriptionId) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn thuốc"));

        if (prescription.getStatus() != PrescriptionStatus.PENDING_DISPENSE) {
            throw new RuntimeException("Chỉ được cấp phát đơn thuốc đang chờ cấp phát");
        }

        if (prescription.getPrescriptionDetails() == null || prescription.getPrescriptionDetails().isEmpty()) {
            throw new RuntimeException("Đơn thuốc không có thuốc để cấp phát");
        }

        for (PrescriptionDetail detail : prescription.getPrescriptionDetails()) {
            Medicine medicine = detail.getMedicine();
            if (medicine.getStockQuantity() < detail.getQuantity()) {
                throw new RuntimeException("Không đủ tồn kho cho thuốc: " + medicine.getName());
            }
        }

        for (PrescriptionDetail detail : prescription.getPrescriptionDetails()) {
            Medicine medicine = detail.getMedicine();
            medicine.setStockQuantity(medicine.getStockQuantity() - detail.getQuantity());
            medicineRepository.save(medicine);
        }

        prescription.setStatus(PrescriptionStatus.DISPENSED);
        prescription.setDispensedAt(LocalDateTime.now());
        prescriptionRepository.save(prescription);
    }
}
