package com.kasiperumal.payment.domain;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findAllByOrderById();

    List<Payment> findByStatusOrderById(PaymentStatus status);
}
