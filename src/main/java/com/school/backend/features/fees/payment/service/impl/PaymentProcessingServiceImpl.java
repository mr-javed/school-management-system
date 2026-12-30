package com.school.backend.features.fees.payment.service.impl;

import com.school.backend.common.exception.BusinessRuleException;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.fees.entity.FeePaymentTransaction;
import com.school.backend.features.fees.entity.FeeRefund;
import com.school.backend.features.fees.entity.PaymentMode;
import com.school.backend.features.fees.entity.PaymentStatus;
import com.school.backend.features.fees.entity.StudentFeeInvoice;
import com.school.backend.features.fees.payment.dto.PaymentDtos.CreateOrderRequest;
import com.school.backend.features.fees.payment.dto.PaymentDtos.GatewayRefundRequest;
import com.school.backend.features.fees.payment.dto.PaymentDtos.GatewayRefundResult;
import com.school.backend.features.fees.payment.dto.PaymentDtos.GatewayVerifyResult;
import com.school.backend.features.fees.payment.dto.PaymentDtos.PaymentOrderResponse;
import com.school.backend.features.fees.payment.dto.PaymentDtos.ProviderInfo;
import com.school.backend.features.fees.payment.dto.PaymentDtos.VerifyPaymentRequest;
import com.school.backend.features.fees.payment.dto.PaymentDtos.WebhookAckResponse;
import com.school.backend.features.fees.payment.gateway.PaymentGateway;
import com.school.backend.features.fees.payment.gateway.PaymentGatewayRegistry;
import com.school.backend.features.fees.payment.service.PaymentProcessingService;
import com.school.backend.features.fees.repository.FeeInvoiceRepository;
import com.school.backend.features.fees.repository.FeePaymentRepository;
import com.school.backend.features.fees.repository.FeeRefundRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentProcessingServiceImpl implements PaymentProcessingService {

    private final PaymentGatewayRegistry gatewayRegistry;
    private final FeeInvoiceRepository invoiceRepository;
    private final FeePaymentRepository paymentRepository;
    private final FeeRefundRepository refundRepository;

    @Override
    public List<ProviderInfo> availableProviders() {
        return gatewayRegistry.listProviders();
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentOrderResponse createOrder(CreateOrderRequest request) {
        StudentFeeInvoice invoice = findInvoice(request.invoiceId());
        if (invoice.getStatus() == PaymentStatus.PAID) {
            throw new BusinessRuleException("Invoice is already fully paid.");
        }
        PaymentGateway gateway = gatewayRegistry.get(request.providerCode());
        String receiptRef = generateReceiptNumber(gateway.providerCode());
        return gateway.createOrder(request, receiptRef);
    }

    @Override
    @Transactional
    public FeePaymentTransaction verifyAndRecord(VerifyPaymentRequest request) {
        PaymentGateway gateway = gatewayRegistry.get(request.providerCode());

        if (paymentRepository.existsByTransactionReference(request.gatewayPaymentId().trim())) {
            throw new BusinessRuleException(
                    "Payment reference already recorded: " + request.gatewayPaymentId());
        }

        GatewayVerifyResult verification = gateway.verifyPayment(request);
        if (!verification.verified()) {
            throw new BusinessRuleException(
                    "Payment verification failed: " + verification.failureReason());
        }

        StudentFeeInvoice invoice = findInvoice(request.invoiceId());
        PaymentMode mode = request.paymentMode() != null
                ? request.paymentMode()
                : gateway.defaultPaymentMode();

        FeePaymentTransaction tx = paymentRepository.save(FeePaymentTransaction.builder()
                .receiptNumber(generateReceiptNumber(gateway.providerCode()))
                .invoiceId(invoice.getId())
                .studentId(invoice.getStudentId())
                .amountPaid(request.amount())
                .paymentMode(mode)
                .transactionReference(verification.referenceId())
                .paidAt(Instant.now())
                .remarks(request.remarks() != null
                        ? request.remarks()
                        : "Verified via " + gateway.providerCode())
                .build());

        BigDecimal currentPaid = invoice.getPaidAmount() != null ? invoice.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal total = invoice.getTotalAmount() != null ? invoice.getTotalAmount() : BigDecimal.ZERO;
        BigDecimal discount = invoice.getDiscountAmount() != null ? invoice.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal netDue = total.subtract(discount).max(BigDecimal.ZERO);
        BigDecimal newPaid = currentPaid.add(request.amount());

        invoice.setPaidAmount(newPaid);
        invoice.setBalanceAmount(netDue.subtract(newPaid).max(BigDecimal.ZERO));
        invoice.setStatus(newPaid.compareTo(netDue) >= 0 ? PaymentStatus.PAID : PaymentStatus.PARTIAL);
        invoiceRepository.save(invoice);
        return tx;
    }

    @Override
    public WebhookAckResponse handleWebhook(String providerCode, String rawBody, String signatureHeader) {
        PaymentGateway gateway = gatewayRegistry.get(providerCode);
        if (!gateway.verifyWebhookSignature(rawBody, signatureHeader)) {
            throw new BusinessRuleException("Invalid webhook signature for provider: " + providerCode);
        }
        log.info("Verified webhook received from {} ({} bytes)", gateway.providerCode(), rawBody.length());
        return new WebhookAckResponse(gateway.providerCode(), true, "Webhook signature verified");
    }

    @Override
    @Transactional
    public FeeRefund processRefund(GatewayRefundRequest request) {
        StudentFeeInvoice invoice = findInvoice(request.invoiceId());
        PaymentGateway gateway = gatewayRegistry.get(request.providerCode());

        String gatewayPaymentId = null;
        if (request.paymentTransactionId() != null) {
            FeePaymentTransaction tx = paymentRepository.findById(request.paymentTransactionId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Payment transaction not found: " + request.paymentTransactionId()));
            gatewayPaymentId = tx.getTransactionReference();
        }

        GatewayRefundResult result = gateway.refund(gatewayPaymentId, request.amount(), request.reason());
        if (!result.success()) {
            throw new BusinessRuleException("Refund failed: " + result.message());
        }

        return refundRepository.save(FeeRefund.builder()
                .invoiceId(invoice.getId())
                .studentId(invoice.getStudentId())
                .paymentTransactionId(request.paymentTransactionId())
                .refundAmount(request.amount())
                .reason(request.reason())
                .refundReference(result.refundReference())
                .status(result.status())
                .refundDate(LocalDate.now())
                .build());
    }

    private StudentFeeInvoice findInvoice(Long invoiceId) {
        return invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + invoiceId));
    }

    private String generateReceiptNumber(String providerCode) {
        String shortCode = providerCode.length() > 3 ? providerCode.substring(0, 3) : providerCode;
        return "RCPT-" + shortCode + "-" + System.currentTimeMillis() + "-"
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }
}