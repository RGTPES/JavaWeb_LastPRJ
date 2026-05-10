package org.example.javaweb_lastprj.repository;


import org.example.javaweb_lastprj.model.TestType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestTypeRepository extends JpaRepository<TestType, Long> {

    boolean existsByName(String name);

    List<TestType> findByActiveTrue();
}
