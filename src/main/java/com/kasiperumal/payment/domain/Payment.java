package com.kasiperumal.payment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, length = 100)
    private String reference;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    // Two changes to one payment at the same time: the second is refused.
    @Version
    private long version;

    protected Payment() {
        // Required by JPA.
    }

    public Payment(BigDecimal amount, String currency, String reference, String description) {
        this.amount = amount.setScale(2);
        this.currency = currency;
        this.reference = reference;
        this.description = description;
        this.status = PaymentStatus.PENDING;
        this.createdAt = now();
        this.updatedAt = this.createdAt;
    }

    public void capture() {
        moveFromPendingTo(PaymentStatus.CAPTURED);
    }

    public void cancel() {
        moveFromPendingTo(PaymentStatus.CANCELLED);
    }

    private void moveFromPendingTo(PaymentStatus next) {
        if (status != PaymentStatus.PENDING) {
            throw new PaymentStateException("Payment " + id + " is " + status + "; only a PENDING payment can change");
        }
        status = next;
        updatedAt = now();
    }

    // The database keeps microseconds, so do not hand out anything finer.
    private static Instant now() {
        return Instant.now().truncatedTo(ChronoUnit.MICROS);
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getReference() {
        return reference;
    }

    public String getDescription() {
        return description;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
