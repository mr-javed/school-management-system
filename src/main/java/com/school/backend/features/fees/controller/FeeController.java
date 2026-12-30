package com.school.backend.features.fees.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.fees.dto.FeeDtos.CollectPaymentRequest;
import com.school.backend.features.fees.dto.FeeDtos.InvoiceCreateRequest;
import com.school.backend.features.fees.dto.FeeDtos.StructureRequest;
import com.school.backend.features.fees.entity.FeePaymentTransaction;
import com.school.backend.features.fees.entity.FeeStructure;
import com.school.backend.features.fees.entity.PaymentStatus;
import com.school.backend.features.fees.entity.StudentFeeInvoice;
import com.school.backend.features.fees.service.FeeService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/fees")
@RequiredArgsConstructor
public class FeeController {

    private final FeeService feeService;

    @GetMapping("/structures")
    public ApiResponse<List<FeeStructure>> listStructures(
            @RequestParam(required = false) Long classId) {
        return ApiResponse.ok(feeService.listStructures(classId));
    }

    @PostMapping("/structures")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<FeeStructure> createStructure(
            @Valid @RequestBody StructureRequest request) {
        return ApiResponse.ok("Fee structure created", feeService.createStructure(request));
    }

    @PutMapping("/structures/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<FeeStructure> updateStructure(
            @PathVariable Long id, @Valid @RequestBody StructureRequest request) {
        return ApiResponse.ok(
                "Fee structure updated", feeService.updateStructure(id, request));
    }

    @DeleteMapping("/structures/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public ApiResponse<Void> deleteStructure(@PathVariable Long id) {
        feeService.deleteStructure(id);
        return ApiResponse.ok("Fee structure deleted", null);
    }

    @GetMapping("/invoices")
    public ApiResponse<List<StudentFeeInvoice>> listInvoices(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) PaymentStatus status) {
        return ApiResponse.ok(feeService.listInvoices(studentId, status));
    }

    @PostMapping("/invoices")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<StudentFeeInvoice> createInvoice(
            @Valid @RequestBody InvoiceCreateRequest request) {
        return ApiResponse.ok("Invoice created", feeService.createInvoice(request));
    }

    @PostMapping("/payments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
    public ApiResponse<FeePaymentTransaction> collectPayment(
            @Valid @RequestBody CollectPaymentRequest request) {
        return ApiResponse.ok("Payment collected", feeService.collectPayment(request));
    }

    @GetMapping("/payments")
    public ApiResponse<List<FeePaymentTransaction>> listPayments(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long invoiceId) {
        return ApiResponse.ok(feeService.listPayments(studentId, invoiceId));
    }
}