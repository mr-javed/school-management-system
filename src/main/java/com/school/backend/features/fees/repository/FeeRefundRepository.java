package com.school.backend.features.fees.repository;

import com.school.backend.features.fees.entity.FeeRefund;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeeRefundRepository extends JpaRepository<FeeRefund, Long> {
    List<FeeRefund> findByStudentIdOrderByRefundDateDesc(Long studentId);

    List<FeeRefund> findByInvoiceId(Long invoiceId);
}