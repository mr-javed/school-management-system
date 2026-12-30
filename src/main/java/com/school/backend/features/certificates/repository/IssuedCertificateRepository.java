package com.school.backend.features.certificates.repository;

import com.school.backend.features.certificates.entity.CertificateType;
import com.school.backend.features.certificates.entity.IssuedCertificate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IssuedCertificateRepository extends JpaRepository<IssuedCertificate, Long> {
    Optional<IssuedCertificate> findByVerificationToken(String verificationToken);

    Optional<IssuedCertificate> findByCertificateNumberIgnoreCase(String certificateNumber);

    List<IssuedCertificate> findByStudentIdOrderByIssueDateDesc(Long studentId);

    List<IssuedCertificate> findByStaffIdOrderByIssueDateDesc(Long staffId);

    long countByType(CertificateType type);
}