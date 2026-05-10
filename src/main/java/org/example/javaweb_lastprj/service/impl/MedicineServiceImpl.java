package org.example.javaweb_lastprj.service.impl;


import lombok.RequiredArgsConstructor;
import org.example.javaweb_lastprj.model.Medicine;
import org.example.javaweb_lastprj.repository.MedicineRepository;
import org.example.javaweb_lastprj.service.IMedicineService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicineServiceImpl implements IMedicineService {

    private final MedicineRepository medicineRepository;

    @Override
    public List<Medicine> findAll(String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return medicineRepository.findByNameContainingIgnoreCase(keyword.trim());
        }

        return medicineRepository.findAll();
    }

    @Override
    public Page<Medicine> findPage(String keyword, Pageable pageable) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return medicineRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable);
        }

        return medicineRepository.findAll(pageable);
    }

    @Override
    public Medicine findById(Long id) {
        return medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc"));
    }

    @Override
    public void save(Medicine medicine) {
        validateMedicine(medicine);

        if (medicine.getActive() == null) {
            medicine.setActive(true);
        }

        medicineRepository.save(medicine);
    }

    @Override
    public void delete(Long id) {
        Medicine medicine = findById(id);

        medicine.setActive(false);

        medicineRepository.save(medicine);
    }

    private void validateMedicine(Medicine medicine) {
        if (medicine.getName() == null || medicine.getName().trim().isEmpty()) {
            throw new RuntimeException("Tên thuốc không được để trống");
        }

        medicine.setName(medicine.getName().trim());

        if (medicine.getName().length() > 150) {
            throw new RuntimeException("Tên thuốc không được vượt quá 150 ký tự");
        }

        boolean nameExists = medicine.getId() == null
                ? medicineRepository.existsByNameIgnoreCase(medicine.getName())
                : medicineRepository.existsByNameIgnoreCaseAndIdNot(medicine.getName(), medicine.getId());

        if (nameExists) {
            throw new RuntimeException("Tên thuốc đã tồn tại");
        }

        if (medicine.getUnit() == null || medicine.getUnit().trim().isEmpty()) {
            throw new RuntimeException("Đơn vị thuốc không được để trống");
        }

        medicine.setUnit(medicine.getUnit().trim());

        if (medicine.getUnit().length() > 50) {
            throw new RuntimeException("Đơn vị thuốc không được vượt quá 50 ký tự");
        }

        if (medicine.getPrice() == null || medicine.getPrice() <= 0) {
            throw new RuntimeException("Giá thuốc phải lớn hơn 0");
        }

        if (medicine.getStockQuantity() == null || medicine.getStockQuantity() < 0) {
            throw new RuntimeException("Số lượng tồn kho không được âm");
        }

        if (medicine.getDescription() != null) {
            medicine.setDescription(medicine.getDescription().trim());
            if (medicine.getDescription().length() > 255) {
                throw new RuntimeException("Mô tả không được vượt quá 255 ký tự");
            }
        }
    }
}
