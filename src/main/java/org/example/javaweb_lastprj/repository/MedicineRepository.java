package org.example.javaweb_lastprj.repository;

import org.example.javaweb_lastprj.model.Medicine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    boolean existsByName(String name);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    List<Medicine> findByActiveTrue();

    List<Medicine> findByNameContainingIgnoreCase(String keyword);

    Page<Medicine> findByNameContainingIgnoreCase(String keyword, Pageable pageable);

    long countByActiveTrue();

    @Query(value = """
            select count(*)
            from medicines
            where active = true
              and stock_quantity <= :stockLimit
            """, nativeQuery = true)
    long countLowStockMedicines(@Param("stockLimit") Integer stockLimit);
}
