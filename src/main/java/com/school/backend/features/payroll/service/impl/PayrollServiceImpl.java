package com.school.backend.features.payroll.service.impl;

import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.features.payroll.dto.PayrollDtos.GenerateRequest;
import com.school.backend.features.payroll.dto.PayrollDtos.StructureRequest;
import com.school.backend.features.payroll.entity.Payslip;
import com.school.backend.features.payroll.entity.PayslipStatus;
import com.school.backend.features.payroll.entity.SalaryStructure;
import com.school.backend.features.payroll.repository.PayslipRepository;
import com.school.backend.features.payroll.repository.SalaryStructureRepository;
import com.school.backend.features.payroll.service.PayrollService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PayrollServiceImpl implements PayrollService {

    private final SalaryStructureRepository structureRepository;
    private final PayslipRepository payslipRepository;

    @Override
    @Transactional(readOnly = true)
    public List<SalaryStructure> listStructures() {
        return structureRepository.findAll();
    }

    @Override
    @Transactional
    public SalaryStructure upsertStructure(StructureRequest req) {
        SalaryStructure s = structureRepository
                .findByStaffId(req.getStaffId())
                .orElseGet(() -> SalaryStructure.builder().staffId(req.getStaffId()).build());
        s.setBasicSalary(safeAmount(req.getBasicSalary()));
        s.setHra(safeAmount(req.getHra()));
        s.setAllowances(safeAmount(req.getAllowances()));
        s.setDeductions(safeAmount(req.getDeductions()));
        s.setActive(req.getActive() == null || req.getActive());
        return structureRepository.save(s);
    }

    @Override
    @Transactional
    public Payslip generatePayslip(GenerateRequest req) {
        SalaryStructure structure = structureRepository
                .findByStaffId(req.getStaffId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Salary structure not found for staffId " + req.getStaffId()));

        BigDecimal gross = safeAmount(structure.getBasicSalary())
                .add(safeAmount(structure.getHra()))
                .add(safeAmount(structure.getAllowances()));
        BigDecimal totalDed = safeAmount(structure.getDeductions())
                .add(safeAmount(req.getExtraDeductions()));
        BigDecimal net = gross.subtract(totalDed).max(BigDecimal.ZERO);

        Payslip payslip = payslipRepository
                .findByStaffIdAndPayMonthAndPayYear(
                        req.getStaffId(), req.getPayMonth(), req.getPayYear())
                .orElseGet(() -> Payslip.builder()
                        .staffId(req.getStaffId())
                        .payMonth(req.getPayMonth())
                        .payYear(req.getPayYear())
                        .build());

        payslip.setStaffName(req.getStaffName());
        payslip.setGrossSalary(gross);
        payslip.setTotalDeductions(totalDed);
        payslip.setNetSalary(net);
        payslip.setStatus(PayslipStatus.GENERATED);

        return payslipRepository.save(payslip);
    }

    @Override
    @Transactional
    public Payslip markPaid(Long id) {
        Payslip payslip = payslipRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payslip not found: " + id));
        payslip.setStatus(PayslipStatus.PAID);
        payslip.setPaidDate(LocalDate.now());
        return payslipRepository.save(payslip);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payslip> listPayslips(Long staffId, Integer month, Integer year) {
        if (staffId != null) {
            return payslipRepository.findByStaffIdOrderByPayYearDescPayMonthDesc(staffId);
        }
        if (month != null && year != null) {
            return payslipRepository.findByPayMonthAndPayYear(month, year);
        }
        return payslipRepository.findAll();
    }

    private BigDecimal safeAmount(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}