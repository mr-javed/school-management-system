package com.school.backend.features.fees.service.impl;

import com.school.backend.common.exception.BusinessRuleException;
import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.fees.dto.FeeDtos.CollectPaymentRequest;
import com.school.backend.features.fees.dto.FeeDtos.InvoiceCreateRequest;
import com.school.backend.features.fees.dto.FeeDtos.StructureRequest;
import com.school.backend.features.fees.entity.FeePaymentTransaction;
import com.school.backend.features.fees.entity.FeeStructure;
import com.school.backend.features.fees.entity.PaymentMode;
import com.school.backend.features.fees.entity.PaymentStatus;
import com.school.backend.features.fees.entity.StudentFeeInvoice;
import com.school.backend.features.fees.repository.FeeInvoiceRepository;
import com.school.backend.features.fees.repository.FeePaymentRepository;
import com.school.backend.features.fees.repository.FeeStructureRepository;
import com.school.backend.features.fees.service.FeeService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FeeServiceImpl implements FeeService {

    private final FeeStructureRepository structureRepository;
    private final FeeInvoiceRepository invoiceRepository;
    private final FeePaymentRepository paymentRepository;

    @Override
    @Transactional(readOnly = true)
    public List<FeeStructure> listStructures(Long classId) {
        return classId != null
                ? structureRepository.findByClassId(classId)
                : structureRepository.findAll();
    }

    @Override
    @Transactional
    public FeeStructure createStructure(StructureRequest request) {
        return structureRepository.save(FeeStructure.builder()
                .title(request.getTitle().trim())
                .academicYearId(request.getAcademicYearId())
                .classId(request.getClassId())
                .categoryId(request.getCategoryId())
                .categoryName(request.getCategoryName())
                .frequency(request.getFrequency() != null && !request.getFrequency().isBlank()
                        ? request.getFrequency().trim().toUpperCase()
                        : "MONTHLY")
                .amount(request.getAmount())
                .dueDate(request.getDueDate())
                .active(request.getActive() == null || request.getActive())
                .build());
    }

    @Override
    @Transactional
    public FeeStructure updateStructure(Long id, StructureRequest request) {
        FeeStructure fs = structureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found: " + id));
        fs.setTitle(request.getTitle().trim());
        fs.setAcademicYearId(request.getAcademicYearId());
        fs.setClassId(request.getClassId());
        fs.setCategoryId(request.getCategoryId());
        fs.setCategoryName(request.getCategoryName());
        if (request.getFrequency() != null && !request.getFrequency().isBlank()) {
            fs.setFrequency(request.getFrequency().trim().toUpperCase());
        }
        fs.setAmount(request.getAmount());
        fs.setDueDate(request.getDueDate());
        if (request.getActive() != null) {
            fs.setActive(request.getActive());
        }
        return structureRepository.save(fs);
    }

    @Override
    @Transactional
    public void deleteStructure(Long id) {
        FeeStructure fs = structureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee structure not found: " + id));
        structureRepository.delete(fs);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentFeeInvoice> listInvoices(Long studentId, PaymentStatus status) {
        if (studentId != null && status != null) {
            return invoiceRepository.findByStudentIdOrderByIdDesc(studentId).stream()
                    .filter(i -> i.getStatus() == status)
                    .toList();
        }
        if (studentId != null) {
            return invoiceRepository.findByStudentIdOrderByIdDesc(studentId);
        }
        if (status != null) {
            return invoiceRepository.findByStatusOrderByIdDesc(status);
        }
        return invoiceRepository.findAll();
    }

    @Override
    @Transactional
    public StudentFeeInvoice createInvoice(InvoiceCreateRequest request) {
        BigDecimal total = request.getTotalAmount() != null ? request.getTotalAmount() : BigDecimal.ZERO;
        BigDecimal discount = request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO;
        if (total.compareTo(BigDecimal.ZERO) < 0 || discount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("Fee amounts cannot be negative");
        }
        BigDecimal netDue = total.subtract(discount).max(BigDecimal.ZERO);
        String invoiceNo = String.format(
                "INV-%d-%s",
                LocalDate.now().getYear(),
                UUID.randomUUID().toString().substring(0, 6).toUpperCase());

        StudentFeeInvoice invoice = StudentFeeInvoice.builder()
                .invoiceNumber(invoiceNo)
                .studentId(request.getStudentId())
                .studentName(request.getStudentName())
                .feeStructureId(request.getFeeStructureId())
                .feeTitle(request.getFeeTitle())
                .totalAmount(total)
                .discountAmount(discount)
                .paidAmount(BigDecimal.ZERO)
                .balanceAmount(netDue)
                .dueDate(request.getDueDate())
                .status(netDue.compareTo(BigDecimal.ZERO) == 0 ? PaymentStatus.PAID : PaymentStatus.PENDING)
                .build();
        return invoiceRepository.save(invoice);
    }

    @Override
    @Transactional
    public FeePaymentTransaction collectPayment(CollectPaymentRequest request) {
        if (request.getAmountPaid() == null || request.getAmountPaid().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Payment amount must be greater than zero");
        }
        if (request.getTransactionReference() != null
                && !request.getTransactionReference().isBlank()
                && paymentRepository.existsByTransactionReference(request.getTransactionReference().trim())) {
            throw new BusinessRuleException(
                    "Payment reference already recorded: " + request.getTransactionReference());
        }

        StudentFeeInvoice invoice = invoiceRepository.findById(request.getInvoiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + request.getInvoiceId()));

        String receiptNo = "RCPT-" + System.currentTimeMillis() + "-"
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        FeePaymentTransaction tx = paymentRepository.save(FeePaymentTransaction.builder()
                .receiptNumber(receiptNo)
                .invoiceId(invoice.getId())
                .studentId(invoice.getStudentId())
                .amountPaid(request.getAmountPaid())
                .paymentMode(request.getPaymentMode() != null ? request.getPaymentMode() : PaymentMode.UPI)
                .transactionReference(
                        request.getTransactionReference() != null && !request.getTransactionReference().isBlank()
                                ? request.getTransactionReference().trim()
                                : null)
                .paidAt(Instant.now())
                .remarks(request.getRemarks())
                .build());

        BigDecimal newPaid = (invoice.getPaidAmount() != null ? invoice.getPaidAmount() : BigDecimal.ZERO)
                .add(request.getAmountPaid());
        BigDecimal total = invoice.getTotalAmount() != null ? invoice.getTotalAmount() : BigDecimal.ZERO;
        BigDecimal discount = invoice.getDiscountAmount() != null ? invoice.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal netDue = total.subtract(discount).max(BigDecimal.ZERO);

        invoice.setPaidAmount(newPaid);
        invoice.setBalanceAmount(netDue.subtract(newPaid).max(BigDecimal.ZERO));
        invoice.setStatus(newPaid.compareTo(netDue) >= 0 ? PaymentStatus.PAID : PaymentStatus.PARTIAL);
        invoiceRepository.save(invoice);

        return tx;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FeePaymentTransaction> listPayments(Long studentId, Long invoiceId) {
        if (invoiceId != null) {
            return paymentRepository.findByInvoiceIdOrderByPaidAtDesc(invoiceId);
        }
        if (studentId != null) {
            return paymentRepository.findByStudentIdOrderByPaidAtDesc(studentId);
        }
        return paymentRepository.findAll();
    }
}