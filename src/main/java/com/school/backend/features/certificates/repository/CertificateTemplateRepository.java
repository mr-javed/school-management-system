package com.school.backend.features.certificates.repository;

import com.school.backend.features.certificates.entity.CertificateTemplate;
import com.school.backend.features.certificates.entity.CertificateType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CertificateTemplateRepository extends JpaRepository<CertificateTemplate, Long> {
    List<CertificateTemplate> findByTypeAndActiveTrue(CertificateType type);
}