package com.kasiperumal.payment.domain;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository repository;

    public PaymentService(PaymentRepository repository) {
        this.repository = repository;
    }

    public Payment create(BigDecimal amount, String currency, String reference, String description) {
        return repository.save(new Payment(amount, currency, reference, description));
    }

    @Transactional(readOnly = true)
    public List<Payment> list(PaymentStatus status) {
        return status == null ? repository.findAllByOrderById() : repository.findByStatusOrderById(status);
    }

    @Transactional(readOnly = true)
    public Payment get(long id) {
        return repository.findById(id).orElseThrow(() -> new PaymentNotFoundException(id));
    }

    public Payment capture(long id) {
        Payment payment = get(id);
        payment.capture();
        return repository.saveAndFlush(payment);
    }

    public Payment cancel(long id) {
        Payment payment = get(id);
        payment.cancel();
        return repository.saveAndFlush(payment);
    }
}
