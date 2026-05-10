package org.example.javaweb_lastprj.repository;


import org.example.javaweb_lastprj.model.MedicalRecord;
import org.example.javaweb_lastprj.model.MedicalTest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicalTestRepository extends JpaRepository<MedicalTest, Long> {

    List<MedicalTest> findByMedicalRecord(MedicalRecord medicalRecord);
}
