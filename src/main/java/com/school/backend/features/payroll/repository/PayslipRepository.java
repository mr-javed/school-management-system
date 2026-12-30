package com.school.backend.features.payroll.repository;

import com.school.backend.features.payroll.entity.Payslip;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayslipRepository extends JpaRepository<Payslip, Long> {
    List<Payslip> findByStaffIdOrderByPayYearDescPayMonthDesc(Long staffId);

    List<Payslip> findByPayMonthAndPayYear(Integer payMonth, Integer payYear);

    Optional<Payslip> findByStaffIdAndPayMonthAndPayYear(
            Long staffId, Integer payMonth, Integer payYear);
}