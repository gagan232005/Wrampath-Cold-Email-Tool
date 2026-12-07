package com.wrampath.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "founders", uniqueConstraints = {
        @UniqueConstraint(name = "uk_founder_startup_name", columnNames = {"startup_id", "founder_name"})
})
public class Founder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "startup_id", nullable = false, foreignKey = @ForeignKey(name = "fk_founders_startup"))
    private Startup startup;

    @Column(name = "founder_name", nullable = false, length = 180)
    private String founderName;

    @Column(nullable = false, length = 150)
    private String designation;

    @Column(columnDefinition = "TEXT")
    private String background;

    @Column(name = "professional_experience", columnDefinition = "TEXT")
    private String professionalExperience;

    @Column(name = "linkedin_url", length = 300)
    private String linkedinUrl;

    @Column(name = "public_email", length = 190)
    private String publicEmail;

    @Column(name = "email_source", length = 250)
    private String emailSource;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 30)
    private VerificationStatus verificationStatus = VerificationStatus.UNAVAILABLE;

    @Column(name = "verification_date")
    private LocalDate verificationDate;

    @Column(name = "source_url", nullable = false, length = 350)
    private String sourceUrl;

    @OneToMany(mappedBy = "founder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FounderSkill> skills = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Startup getStartup() { return startup; }
    public void setStartup(Startup startup) { this.startup = startup; }

    public String getFounderName() { return founderName; }
    public void setFounderName(String founderName) { this.founderName = founderName; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public String getBackground() { return background; }
    public void setBackground(String background) { this.background = background; }

    public String getProfessionalExperience() { return professionalExperience; }
    public void setProfessionalExperience(String professionalExperience) { this.professionalExperience = professionalExperience; }

    public String getLinkedinUrl() { return linkedinUrl; }
    public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }

    public String getPublicEmail() { return publicEmail; }
    public void setPublicEmail(String publicEmail) { this.publicEmail = publicEmail; }

    public String getEmailSource() { return emailSource; }
    public void setEmailSource(String emailSource) { this.emailSource = emailSource; }

    public VerificationStatus getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(VerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }

    public LocalDate getVerificationDate() { return verificationDate; }
    public void setVerificationDate(LocalDate verificationDate) { this.verificationDate = verificationDate; }

    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }

    public List<FounderSkill> getSkills() { return skills; }
    public void setSkills(List<FounderSkill> skills) { this.skills = skills; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
