package org.example.javaweb_lastprj.repository;

import org.example.javaweb_lastprj.model.Doctor;
import org.example.javaweb_lastprj.model.Specialty;
import org.example.javaweb_lastprj.model.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    List<Doctor> findBySpecialty(Specialty specialty);

    Optional<Doctor> findByUser(User user);

    @Query("""
            select d, count(a.id)
            from Doctor d
            left join d.appointments a
            group by d
            order by count(a.id) desc
            """)
    List<Object[]> findDoctorAppointmentCounts(Pageable pageable);
}
