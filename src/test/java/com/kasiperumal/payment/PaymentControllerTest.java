package com.kasiperumal.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.kasiperumal.payment.domain.Payment;
import com.kasiperumal.payment.domain.PaymentRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:controller-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class PaymentControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private PaymentRepository repository;

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    @Test
    void createsAPendingPayment() throws Exception {
        mvc.perform(post("/api/payments").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount": 49.99, "currency": "USD", "reference": "ORDER-1"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.amount").value(49.99))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void rejectsABadAmountAndCurrencyAndSavesNothing() throws Exception {
        mvc.perform(post("/api/payments").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount": 0, "currency": "usd", "reference": "ORDER-2"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").exists())
                .andExpect(jsonPath("$.errors.currency").exists());
        assertThat(repository.count()).isZero();
    }

    @Test
    void capturesAPendingPaymentOnlyOnce() throws Exception {
        long id = pending().getId();

        mvc.perform(post("/api/payments/{id}/capture", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CAPTURED"));
        mvc.perform(post("/api/payments/{id}/capture", id)).andExpect(status().isConflict());
        mvc.perform(post("/api/payments/{id}/cancel", id)).andExpect(status().isConflict());
    }

    @Test
    void cancelsAPendingPayment() throws Exception {
        mvc.perform(post("/api/payments/{id}/cancel", pending().getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void filtersByStatus() throws Exception {
        pending();
        Payment captured = pending();
        mvc.perform(post("/api/payments/{id}/capture", captured.getId())).andExpect(status().isOk());

        mvc.perform(get("/api/payments").param("status", "CAPTURED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(captured.getId()));
    }

    @Test
    void answers404ForAnUnknownPayment() throws Exception {
        mvc.perform(get("/api/payments/{id}", 999999)).andExpect(status().isNotFound());
    }

    private Payment pending() {
        return repository.save(new Payment(new BigDecimal("10.00"), "USD", "ORDER", null));
    }
}
