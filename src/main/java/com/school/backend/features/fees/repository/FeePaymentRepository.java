package com.school.backend.features.fees.repository;

import com.school.backend.features.fees.entity.FeePaymentTransaction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeePaymentRepository extends JpaRepository<FeePaymentTransaction, Long> {
    List<FeePaymentTransaction> findByInvoiceIdOrderByPaidAtDesc(Long invoiceId);

    List<FeePaymentTransaction> findByStudentIdOrderByPaidAtDesc(Long studentId);

    boolean existsByTransactionReference(String transactionReference);
}