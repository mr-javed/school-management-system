package com.school.backend.features.school_profile.entity;

import com.school.backend.common.audit.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "school_profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SchoolProfile extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String tagline;

    private String affiliationCode;

    private String boardName;

    private String establishedYear;

    private String email;

    private String phone;

    private String website;

    @Column(length = 500)
    private String address;

    private String city;

    private String state;

    private String country;

    private String postalCode;

    private String logoUrl;

    private String darkLogoUrl;

    @Column(length = 2000)
    private String aboutText;
}