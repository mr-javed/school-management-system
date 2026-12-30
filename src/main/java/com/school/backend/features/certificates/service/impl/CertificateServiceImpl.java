package com.school.backend.features.certificates.service.impl;

import com.school.backend.common.exception.ResourceNotFoundException;
import com.school.backend.common.export.PdfGeneratorService;
import com.school.backend.features.certificates.dto.CertificateDtos.IssueRequest;
import com.school.backend.features.certificates.dto.CertificateDtos.TemplateRequest;
import com.school.backend.features.certificates.dto.CertificateDtos.VerificationResponse;
import com.school.backend.features.certificates.entity.CertificateTemplate;
import com.school.backend.features.certificates.entity.CertificateType;
import com.school.backend.features.certificates.entity.IssuedCertificate;
import com.school.backend.features.certificates.repository.CertificateTemplateRepository;
import com.school.backend.features.certificates.repository.IssuedCertificateRepository;
import com.school.backend.features.certificates.service.CertificateService;
import com.school.backend.features.school_profile.repository.SchoolProfileRepository;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CertificateServiceImpl implements CertificateService {

    private final CertificateTemplateRepository templateRepository;
    private final IssuedCertificateRepository issuedRepository;
    private final SchoolProfileRepository schoolProfileRepository;
    private final PdfGeneratorService pdfGeneratorService;

    @Value("${app.verification.base-url:http://localhost:8080/api/v1/certificates/verify}")
    private String verificationBaseUrl;

    @Override
    @Transactional(readOnly = true)
    public List<CertificateTemplate> listTemplates(CertificateType type) {
        return type != null
                ? templateRepository.findByTypeAndActiveTrue(type)
                : templateRepository.findAll();
    }

    @Override
    @Transactional
    public CertificateTemplate saveTemplate(TemplateRequest req) {
        return templateRepository.save(CertificateTemplate.builder()
                .name(req.getName().trim())
                .type(req.getType())
                .bodyTemplate(req.getBodyTemplate())
                .logoUrl(req.getLogoUrl())
                .stampUrl(req.getStampUrl())
                .signatureUrl(req.getSignatureUrl())
                .signatoryTitle(req.getSignatoryTitle() != null && !req.getSignatoryTitle().isBlank()
                        ? req.getSignatoryTitle().trim()
                        : "Principal")
                .active(req.getActive() == null || req.getActive())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<IssuedCertificate> listIssued(Long studentId, Long staffId) {
        if (studentId != null) {
            return issuedRepository.findByStudentIdOrderByIssueDateDesc(studentId);
        }
        if (staffId != null) {
            return issuedRepository.findByStaffIdOrderByIssueDateDesc(staffId);
        }
        return issuedRepository.findAll();
    }

    @Override
    @Transactional
    public IssuedCertificate issue(IssueRequest req) {
        long nextSeq = issuedRepository.countByType(req.getType()) + 1;
        String prefix = req.getType().name().substring(0, Math.min(4, req.getType().name().length()));
        String certNumber = String.format("%s-%d-%05d", prefix, LocalDate.now().getYear(), nextSeq);

        String body = req.getCustomBody();
        if ((body == null || body.isBlank()) && req.getTemplateId() != null) {
            CertificateTemplate tpl = templateRepository.findById(req.getTemplateId())
                    .orElseThrow(() -> new ResourceNotFoundException("Template not found: " + req.getTemplateId()));
            body = tpl.getBodyTemplate()
                    .replace("{{name}}", req.getRecipientName())
                    .replace("{{ref}}", req.getRecipientReference() != null ? req.getRecipientReference() : "")
                    .replace("{{session}}", req.getAcademicSession() != null ? req.getAcademicSession() : "")
                    .replace("{{date}}", (req.getIssueDate() != null ? req.getIssueDate() : LocalDate.now()).toString());
        }
        if (body == null || body.isBlank()) {
            body = "This is to certify that " + req.getRecipientName()
                    + " is a bonafide member of our institution for academic session "
                    + (req.getAcademicSession() != null ? req.getAcademicSession() : "current") + ".";
        }

        return issuedRepository.save(IssuedCertificate.builder()
                .certificateNumber(certNumber)
                .verificationToken(UUID.randomUUID().toString().replace("-", ""))
                .type(req.getType())
                .templateId(req.getTemplateId())
                .studentId(req.getStudentId())
                .staffId(req.getStaffId())
                .recipientName(req.getRecipientName().trim())
                .recipientReference(req.getRecipientReference())
                .academicSession(req.getAcademicSession())
                .renderedBody(body)
                .remarks(req.getRemarks())
                .issueDate(req.getIssueDate() != null ? req.getIssueDate() : LocalDate.now())
                .revoked(false)
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] renderPdf(Long certificateId) {
        IssuedCertificate cert = issuedRepository.findById(certificateId)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate not found: " + certificateId));

        String schoolName = schoolProfileRepository.findAll().stream()
                .findFirst()
                .map(p -> p.getName())
                .orElse("School Management System");

        String signatoryFooter = "Authorized Signatory / Principal";
        if (cert.getTemplateId() != null) {
            signatoryFooter = templateRepository.findById(cert.getTemplateId())
                    .map(CertificateTemplate::getSignatoryTitle)
                    .filter(s -> s != null && !s.isBlank())
                    .orElse(signatoryFooter);
        }

        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("Recipient Name", cert.getRecipientName());
        meta.put("Reference / Admission No", cert.getRecipientReference());
        meta.put("Academic Session", cert.getAcademicSession());
        meta.put("Issue Date", cert.getIssueDate().toString());
        meta.put("Status", cert.isRevoked() ? "REVOKED" : "VALID");

        String base = verificationBaseUrl.endsWith("/")
                ? verificationBaseUrl.substring(0, verificationBaseUrl.length() - 1)
                : verificationBaseUrl;
        String verifyUrl = base + "/" + cert.getVerificationToken();
        return pdfGeneratorService.generateDocumentPdf(
                schoolName,
                cert.getType().name().replace('_', ' '),
                cert.getCertificateNumber(),
                cert.getRenderedBody(),
                meta,
                verifyUrl,
                signatoryFooter);
    }

    @Override
    @Transactional(readOnly = true)
    public VerificationResponse verify(String token) {
        return issuedRepository.findByVerificationToken(token)
                .map(cert -> VerificationResponse.builder()
                        .valid(!cert.isRevoked())
                        .certificateNumber(cert.getCertificateNumber())
                        .type(cert.getType())
                        .recipientName(cert.getRecipientName())
                        .academicSession(cert.getAcademicSession())
                        .issueDate(cert.getIssueDate())
                        .revoked(cert.isRevoked())
                        .build())
                .orElseGet(() -> VerificationResponse.builder().valid(false).build());
    }

    @Override
    @Transactional
    public IssuedCertificate revoke(Long certificateId) {
        IssuedCertificate cert = issuedRepository.findById(certificateId)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate not found: " + certificateId));
        cert.setRevoked(true);
        return issuedRepository.save(cert);
    }
}