package com.school.backend.features.fees.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.common.exception.BusinessRuleException;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.common.export.PdfGeneratorService;
import com.school.backend.features.fees.entity.FeePaymentTransaction;
import com.school.backend.features.fees.entity.FeeRefund;
import com.school.backend.features.fees.entity.PaymentMode;
import com.school.backend.features.fees.entity.PaymentStatus;
import com.school.backend.features.fees.entity.StudentFeeInvoice;
import com.school.backend.features.fees.repository.FeeInvoiceRepository;
import com.school.backend.features.fees.repository.FeePaymentRepository;
import com.school.backend.features.fees.repository.FeeRefundRepository;
import com.school.backend.features.school_profile.repository.SchoolProfileRepository;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/fees")
@RequiredArgsConstructor
public class FeeAdvancedController {

    private final FeeInvoiceRepository invoiceRepository;
    private final FeePaymentRepository paymentRepository;
    private final FeeRefundRepository refundRepository;
    private final SchoolProfileRepository schoolProfileRepository;
    private final PdfGeneratorService pdfGeneratorService;

    @Data
    public static class OnlinePaymentWebhookRequest {
        private Long invoiceId;
        private BigDecimal amount;
        private String gatewayTransactionId;
        private PaymentMode paymentMode;
    }

    @PostMapping("/payments/online/confirm")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<FeePaymentTransaction> confirmOnlinePayment(
            @RequestBody OnlinePaymentWebhookRequest req) {
        if (req.getAmount() == null || req.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Amount must be greater than zero");
        }
        if (req.getGatewayTransactionId() != null
                && !req.getGatewayTransactionId().isBlank()
                && paymentRepository.existsByTransactionReference(req.getGatewayTransactionId().trim())) {
            throw new BusinessRuleException(
                    "Transaction already recorded: " + req.getGatewayTransactionId());
        }

        StudentFeeInvoice invoice = invoiceRepository.findById(req.getInvoiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + req.getInvoiceId()));

        String receiptNo = "RCPT-ONL-" + System.currentTimeMillis() + "-"
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        FeePaymentTransaction tx = paymentRepository.save(FeePaymentTransaction.builder()
                .receiptNumber(receiptNo)
                .invoiceId(invoice.getId())
                .studentId(invoice.getStudentId())
                .amountPaid(req.getAmount())
                .paymentMode(req.getPaymentMode() != null ? req.getPaymentMode() : PaymentMode.UPI)
                .transactionReference(req.getGatewayTransactionId())
                .paidAt(Instant.now())
                .remarks("Online payment confirmed")
                .build());

        BigDecimal total = invoice.getTotalAmount() != null ? invoice.getTotalAmount() : BigDecimal.ZERO;
        BigDecimal discount = invoice.getDiscountAmount() != null ? invoice.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal netDue = total.subtract(discount).max(BigDecimal.ZERO);
        BigDecimal newPaid = (invoice.getPaidAmount() != null ? invoice.getPaidAmount() : BigDecimal.ZERO)
                .add(req.getAmount());

        invoice.setPaidAmount(newPaid);
        invoice.setBalanceAmount(netDue.subtract(newPaid).max(BigDecimal.ZERO));
        invoice.setStatus(newPaid.compareTo(netDue) >= 0 ? PaymentStatus.PAID : PaymentStatus.PARTIAL);
        invoiceRepository.save(invoice);
        return ApiResponse.ok("Online payment recorded", tx);
    }

    @PostMapping("/invoices/apply-late-fees")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<Map<String, Object>> applyLateFees(
            @RequestParam(defaultValue = "25") BigDecimal perDayFine) {
        LocalDate today = LocalDate.now();
        int updated = 0;

        for (StudentFeeInvoice inv : invoiceRepository.findAll()) {
            if (inv.getStatus() != PaymentStatus.PAID
                    && inv.getStatus() != PaymentStatus.WAIVED
                    && inv.getStatus() != PaymentStatus.REFUNDED
                    && inv.getDueDate() != null
                    && inv.getDueDate().isBefore(today)) {
                long daysLate = ChronoUnit.DAYS.between(inv.getDueDate(), today);
                BigDecimal fine = perDayFine.multiply(BigDecimal.valueOf(daysLate));
                inv.setTotalAmount((inv.getTotalAmount() != null ? inv.getTotalAmount() : BigDecimal.ZERO).add(fine));
                inv.recalculateBalance();
                inv.setStatus(PaymentStatus.OVERDUE);
                invoiceRepository.save(inv);
                updated++;
            }
        }
        return ApiResponse.ok("Late fees applied", Map.of("invoicesUpdated", updated, "perDayFine", perDayFine));
    }

    @PostMapping("/refunds")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<FeeRefund> createRefund(@Valid @RequestBody FeeRefund refund) {
        return ApiResponse.ok("Refund recorded", refundRepository.save(refund));
    }

    @GetMapping("/refunds")
    public ApiResponse<List<FeeRefund>> listRefunds(@RequestParam(required = false) Long studentId) {
        return ApiResponse.ok(studentId != null
                ? refundRepository.findByStudentIdOrderByRefundDateDesc(studentId)
                : refundRepository.findAll());
    }

    @GetMapping("/payments/{transactionId}/receipt/pdf")
    public ResponseEntity<byte[]> downloadReceiptPdf(@PathVariable Long transactionId) {
        FeePaymentTransaction tx = paymentRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + transactionId));

        String schoolName = schoolProfileRepository.findAll().stream()
                .findFirst()
                .map(p -> p.getName())
                .orElse("School Management System");

        String receiptNo = tx.getReceiptNumber() != null ? tx.getReceiptNumber() : "RCPT-" + tx.getId();

        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("Receipt No", receiptNo);
        meta.put("Invoice ID", String.valueOf(tx.getInvoiceId()));
        meta.put("Student ID", String.valueOf(tx.getStudentId()));
        meta.put("Amount Paid", "INR " + tx.getAmountPaid());
        meta.put("Payment Mode", tx.getPaymentMode().name());
        meta.put("Transaction Ref", tx.getTransactionReference() != null ? tx.getTransactionReference() : "N/A");
        meta.put("Payment Date", tx.getPaidAt() != null ? tx.getPaidAt().toString() : "N/A");

        byte[] pdf = pdfGeneratorService.generateDocumentPdf(
                schoolName,
                "OFFICIAL FEE RECEIPT",
                receiptNo,
                "Thank you. This is a computer-generated fee payment receipt.",
                meta,
                null,
                "Accounts Department");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=fee-receipt-" + transactionId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
