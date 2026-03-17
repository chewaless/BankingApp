package com.bank.paymentservice.controller;

import com.bank.paymentservice.dto.PaymentDTO;
import com.bank.paymentservice.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "http://localhost:3000")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(@RequestBody Map<String, Object> depositData) {
        try {
            Long toAccountId = Long.parseLong(depositData.get("toAccountId").toString());
            BigDecimal amount = new BigDecimal(depositData.get("amount").toString());
            String description = (String) depositData.get("description");

            PaymentDTO payment = paymentService.deposit(toAccountId, amount, description);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Deposit successful");
            response.put("payment", payment);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@RequestBody Map<String, Object> withdrawData) {
        try {
            Long fromAccountId = Long.parseLong(withdrawData.get("fromAccountId").toString());
            BigDecimal amount = new BigDecimal(withdrawData.get("amount").toString());
            String description = (String) withdrawData.get("description");

            PaymentDTO payment = paymentService.withdraw(fromAccountId, amount, description);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Withdrawal successful");
            response.put("payment", payment);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody Map<String, Object> transferData) {
        try {
            Long fromAccountId = Long.parseLong(transferData.get("fromAccountId").toString());
            Long toAccountId = Long.parseLong(transferData.get("toAccountId").toString());
            BigDecimal amount = new BigDecimal(transferData.get("amount").toString());
            String description = (String) transferData.get("description");

            PaymentDTO payment = paymentService.transfer(fromAccountId, toAccountId, amount, description);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Transfer successful");
            response.put("payment", payment);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @PostMapping("/bill-payment")
    public ResponseEntity<?> billPayment(@RequestBody Map<String, Object> billData) {
        try {
            Long fromAccountId = Long.parseLong(billData.get("fromAccountId").toString());
            BigDecimal amount = new BigDecimal(billData.get("amount").toString());
            String description = (String) billData.get("description");

            PaymentDTO payment = paymentService.billPayment(fromAccountId, amount, description);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Bill payment successful");
            response.put("payment", payment);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPaymentById(@PathVariable Long id) {
        try {
            PaymentDTO payment = paymentService.getPaymentById(id);
            return ResponseEntity.ok(payment);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<?> getTransactionsByAccountId(@PathVariable Long accountId) {
        try {
            List<PaymentDTO> payments = paymentService.getTransactionsByAccountId(accountId);
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllPayments() {
        try {
            List<PaymentDTO> payments = paymentService.getAllPayments();
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancelPayment(@PathVariable Long id) {
        try {
            PaymentDTO payment = paymentService.cancelPayment(id);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Payment cancelled successfully");
            response.put("payment", payment);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
}
