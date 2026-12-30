package com.school.backend.features.certificates.service;

import com.school.backend.features.certificates.dto.CertificateDtos.IssueRequest;
import com.school.backend.features.certificates.dto.CertificateDtos.TemplateRequest;
import com.school.backend.features.certificates.dto.CertificateDtos.VerificationResponse;
import com.school.backend.features.certificates.entity.CertificateTemplate;
import com.school.backend.features.certificates.entity.CertificateType;
import com.school.backend.features.certificates.entity.IssuedCertificate;
import java.util.List;

public interface CertificateService {

    List<CertificateTemplate> listTemplates(CertificateType type);

    CertificateTemplate saveTemplate(TemplateRequest req);

    List<IssuedCertificate> listIssued(Long studentId, Long staffId);

    IssuedCertificate issue(IssueRequest req);

    byte[] renderPdf(Long certificateId);

    VerificationResponse verify(String token);

    IssuedCertificate revoke(Long certificateId);
}