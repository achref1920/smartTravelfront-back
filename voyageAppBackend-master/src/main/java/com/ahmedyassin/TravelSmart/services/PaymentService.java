package com.ahmedyassin.TravelSmart.services;

import com.ahmedyassin.TravelSmart.entities.Payment;
import com.ahmedyassin.TravelSmart.repositories.PaymentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Payment processPayment(Double amount, String method) {

        Payment payment = new Payment();
        payment.setAmount(amount);
        payment.setPaymentMethod(payment.getPaymentMethod());
        payment.setPaymentDate(LocalDateTime.now());



        return paymentRepository.save(payment);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }
}

