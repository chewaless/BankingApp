package com.bank.paymentservice.service;

import com.bank.paymentservice.dto.PaymentDTO;
import com.bank.paymentservice.entity.Payment;
import com.bank.paymentservice.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Transactional
    public PaymentDTO deposit(Long toAccountId, BigDecimal amount, String description) {
        Payment payment = new Payment();
        payment.setToAccountId(toAccountId);
        payment.setAmount(amount);
        payment.setCurrency("USD");
        payment.setTransactionType("DEPOSIT");
        payment.setStatus("COMPLETED");
        payment.setDescription(description != null ? description : "Deposit");
        payment.setReferenceNumber(generateReferenceNumber());
        payment.setTransactionDate(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);
        return convertToDTO(savedPayment);
    }

    @Transactional
    public PaymentDTO withdraw(Long fromAccountId, BigDecimal amount, String description) {
        Payment payment = new Payment();
        payment.setFromAccountId(fromAccountId);
        payment.setAmount(amount);
        payment.setCurrency("USD");
        payment.setTransactionType("WITHDRAWAL");
        payment.setStatus("COMPLETED");
        payment.setDescription(description != null ? description : "Withdrawal");
        payment.setReferenceNumber(generateReferenceNumber());
        payment.setTransactionDate(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);
        return convertToDTO(savedPayment);
    }

    @Transactional
    public PaymentDTO transfer(Long fromAccountId, Long toAccountId, BigDecimal amount, String description) {
        Payment payment = new Payment();
        payment.setFromAccountId(fromAccountId);
        payment.setToAccountId(toAccountId);
        payment.setAmount(amount);
        payment.setCurrency("USD");
        payment.setTransactionType("TRANSFER");
        payment.setStatus("COMPLETED");
        payment.setDescription(description != null ? description : "Fund Transfer");
        payment.setReferenceNumber(generateReferenceNumber());
        payment.setTransactionDate(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);
        return convertToDTO(savedPayment);
    }

    @Transactional
    public PaymentDTO billPayment(Long fromAccountId, BigDecimal amount, String description) {
        Payment payment = new Payment();
        payment.setFromAccountId(fromAccountId);
        payment.setAmount(amount);
        payment.setCurrency("USD");
        payment.setTransactionType("BILL_PAYMENT");
        payment.setStatus("COMPLETED");
        payment.setDescription(description != null ? description : "Bill Payment");
        payment.setReferenceNumber(generateReferenceNumber());
        payment.setTransactionDate(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);
        return convertToDTO(savedPayment);
    }

    public PaymentDTO getPaymentById(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + paymentId));
        return convertToDTO(payment);
    }

    public List<PaymentDTO> getTransactionsByAccountId(Long accountId) {
        List<Payment> payments = paymentRepository.findByFromAccountIdOrToAccountId(accountId, accountId);
        return payments.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<PaymentDTO> getAllPayments() {
        List<Payment> payments = paymentRepository.findAll();
        return payments.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public PaymentDTO cancelPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + paymentId));

        if (!"PENDING".equals(payment.getStatus())) {
            throw new RuntimeException("Can only cancel pending payments");
        }

        payment.setStatus("CANCELLED");
        Payment updatedPayment = paymentRepository.save(payment);
        return convertToDTO(updatedPayment);
    }

    private String generateReferenceNumber() {
        String prefix = "REF";
        String uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10).toUpperCase();
        String referenceNumber = prefix + uuid;

        // Check if reference number already exists
        while (paymentRepository.existsByReferenceNumber(referenceNumber)) {
            uuid = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10).toUpperCase();
            referenceNumber = prefix + uuid;
        }

        return referenceNumber;
    }

    private PaymentDTO convertToDTO(Payment payment) {
        PaymentDTO dto = new PaymentDTO();
        dto.setPaymentId(payment.getPaymentId());
        dto.setFromAccountId(payment.getFromAccountId());
        dto.setToAccountId(payment.getToAccountId());
        dto.setAmount(payment.getAmount());
        dto.setCurrency(payment.getCurrency());
        dto.setTransactionType(payment.getTransactionType());
        dto.setStatus(payment.getStatus());
        dto.setDescription(payment.getDescription());
        dto.setReferenceNumber(payment.getReferenceNumber());
        dto.setTransactionDate(payment.getTransactionDate());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setUpdatedAt(payment.getUpdatedAt());
        return dto;
    }
}
