package com.school.backend.features.fees.repository;

import com.school.backend.features.fees.entity.PaymentStatus;
import com.school.backend.features.fees.entity.StudentFeeInvoice;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeeInvoiceRepository extends JpaRepository<StudentFeeInvoice, Long> {
    Optional<StudentFeeInvoice> findByInvoiceNumberIgnoreCase(String invoiceNumber);

    List<StudentFeeInvoice> findByStudentIdOrderByIdDesc(Long studentId);

    List<StudentFeeInvoice> findByStatusOrderByIdDesc(PaymentStatus status);
}