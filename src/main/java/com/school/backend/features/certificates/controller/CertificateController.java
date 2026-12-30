package com.school.backend.features.certificates.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.certificates.dto.CertificateDtos.IssueRequest;
import com.school.backend.features.certificates.dto.CertificateDtos.TemplateRequest;
import com.school.backend.features.certificates.dto.CertificateDtos.VerificationResponse;
import com.school.backend.features.certificates.entity.CertificateTemplate;
import com.school.backend.features.certificates.entity.CertificateType;
import com.school.backend.features.certificates.entity.IssuedCertificate;
import com.school.backend.features.certificates.service.CertificateService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/certificates")
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateService certificateService;

    @GetMapping("/templates")
    public ApiResponse<List<CertificateTemplate>> listTemplates(
            @RequestParam(required = false) CertificateType type) {
        return ApiResponse.ok(certificateService.listTemplates(type));
    }

    @PostMapping("/templates")
    public ApiResponse<CertificateTemplate> createTemplate(@Valid @RequestBody TemplateRequest req) {
        return ApiResponse.ok("Template created", certificateService.saveTemplate(req));
    }

    @GetMapping
    public ApiResponse<List<IssuedCertificate>> listIssued(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long staffId) {
        return ApiResponse.ok(certificateService.listIssued(studentId, staffId));
    }

    @PostMapping("/issue")
    public ApiResponse<IssuedCertificate> issue(@Valid @RequestBody IssueRequest req) {
        return ApiResponse.ok("Certificate issued", certificateService.issue(req));
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        byte[] pdf = certificateService.renderPdf(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=certificate-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @PatchMapping("/{id}/revoke")
    public ApiResponse<IssuedCertificate> revoke(@PathVariable Long id) {
        return ApiResponse.ok("Certificate revoked", certificateService.revoke(id));
    }

    @GetMapping("/verify/{token}")
    public ApiResponse<VerificationResponse> verify(@PathVariable String token) {
        return ApiResponse.ok(certificateService.verify(token));
    }
}