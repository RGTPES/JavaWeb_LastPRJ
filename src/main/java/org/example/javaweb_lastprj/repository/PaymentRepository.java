package org.example.javaweb_lastprj.repository;



import org.example.javaweb_lastprj.model.Appointment;
import org.example.javaweb_lastprj.model.Payment;
import org.example.javaweb_lastprj.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByAppointment(Appointment appointment);

    @Query("select coalesce(sum(p.amount), 0) from Payment p where p.paymentStatus = :status")
    Double sumAmountByPaymentStatus(@Param("status") PaymentStatus status);

    @Query("""
            select coalesce(sum(p.amount), 0)
            from Payment p
            where p.paymentStatus = :status
              and year(p.paidAt) = :year
              and month(p.paidAt) = :month
            """)
    Double sumAmountByPaymentStatusAndPaidMonth(
            @Param("status") PaymentStatus status,
            @Param("year") int year,
            @Param("month") int month
    );
}
