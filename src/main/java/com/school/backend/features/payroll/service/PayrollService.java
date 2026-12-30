package com.school.backend.features.payroll.service;

import com.school.backend.features.payroll.dto.PayrollDtos.GenerateRequest;
import com.school.backend.features.payroll.dto.PayrollDtos.StructureRequest;
import com.school.backend.features.payroll.entity.Payslip;
import com.school.backend.features.payroll.entity.SalaryStructure;
import java.util.List;

public interface PayrollService {

    List<SalaryStructure> listStructures();

    SalaryStructure upsertStructure(StructureRequest req);

    Payslip generatePayslip(GenerateRequest req);

    Payslip markPaid(Long id);

    List<Payslip> listPayslips(Long staffId, Integer month, Integer year);
}