package org.example.javaweb_lastprj.service;

import org.example.javaweb_lastprj.model.Medicine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IMedicineService {

    List<Medicine> findAll(String keyword);

    Page<Medicine> findPage(String keyword, Pageable pageable);

    Medicine findById(Long id);

    void save(Medicine medicine);

    void delete(Long id);
}
