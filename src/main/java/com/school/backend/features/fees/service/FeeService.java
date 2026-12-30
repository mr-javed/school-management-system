package com.school.backend.features.fees.service;

import com.school.backend.features.fees.dto.FeeDtos.CollectPaymentRequest;
import com.school.backend.features.fees.dto.FeeDtos.InvoiceCreateRequest;
import com.school.backend.features.fees.dto.FeeDtos.StructureRequest;
import com.school.backend.features.fees.entity.FeePaymentTransaction;
import com.school.backend.features.fees.entity.FeeStructure;
import com.school.backend.features.fees.entity.PaymentStatus;
import com.school.backend.features.fees.entity.StudentFeeInvoice;
import java.util.List;

public interface FeeService {

    List<FeeStructure> listStructures(Long classId);

    FeeStructure createStructure(StructureRequest request);

    FeeStructure updateStructure(Long id, StructureRequest request);

    void deleteStructure(Long id);

    List<StudentFeeInvoice> listInvoices(Long studentId, PaymentStatus status);

    StudentFeeInvoice createInvoice(InvoiceCreateRequest request);

    FeePaymentTransaction collectPayment(CollectPaymentRequest request);

    List<FeePaymentTransaction> listPayments(Long studentId, Long invoiceId);
}