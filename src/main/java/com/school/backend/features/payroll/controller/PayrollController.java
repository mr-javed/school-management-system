package com.school.backend.features.payroll.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.payroll.dto.PayrollDtos.GenerateRequest;
import com.school.backend.features.payroll.dto.PayrollDtos.StructureRequest;
import com.school.backend.features.payroll.entity.Payslip;
import com.school.backend.features.payroll.entity.SalaryStructure;
import com.school.backend.features.payroll.service.PayrollService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payroll")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL','STAFF')")
public class PayrollController {

    private final PayrollService payrollService;

    @GetMapping("/structures")
    public ApiResponse<List<SalaryStructure>> listStructures() {
        return ApiResponse.ok(payrollService.listStructures());
    }

    @PostMapping("/structures")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<SalaryStructure> upsertStructure(
            @Valid @RequestBody StructureRequest request) {
        return ApiResponse.ok("Salary structure saved", payrollService.upsertStructure(request));
    }

    @PostMapping("/payslips/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Payslip> generatePayslip(@Valid @RequestBody GenerateRequest request) {
        return ApiResponse.ok("Payslip generated", payrollService.generatePayslip(request));
    }

    @PatchMapping("/payslips/{id}/pay")
    public ApiResponse<Payslip> markPaid(@PathVariable Long id) {
        return ApiResponse.ok("Payslip marked as paid", payrollService.markPaid(id));
    }

    @GetMapping("/payslips")
    public ApiResponse<List<Payslip>> listPayslips(
            @RequestParam(required = false) Long staffId,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year) {
        return ApiResponse.ok(payrollService.listPayslips(staffId, month, year));
    }
}