package com.kasiperumal.payment.api;

import com.kasiperumal.payment.domain.PaymentService;
import com.kasiperumal.payment.domain.PaymentStatus;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> create(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse created = PaymentResponse.from(service.create(
                request.amount(), request.currency(), request.reference(), request.description()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .build(created.id());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public List<PaymentResponse> list(@RequestParam(required = false) PaymentStatus status) {
        return service.list(status).stream().map(PaymentResponse::from).toList();
    }

    @GetMapping("/{id}")
    public PaymentResponse get(@PathVariable long id) {
        return PaymentResponse.from(service.get(id));
    }

    @PostMapping("/{id}/capture")
    public PaymentResponse capture(@PathVariable long id) {
        return PaymentResponse.from(service.capture(id));
    }

    @PostMapping("/{id}/cancel")
    public PaymentResponse cancel(@PathVariable long id) {
        return PaymentResponse.from(service.cancel(id));
    }
}
