package com.wrampath.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "startup_matches", uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_founder_match", columnNames = {"user_id", "founder_id"})
})
public class StartupMatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_matches_user"))
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "founder_id", nullable = false, foreignKey = @ForeignKey(name = "fk_matches_founder"))
    private Founder founder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "startup_id", nullable = false, foreignKey = @ForeignKey(name = "fk_matches_startup"))
    private Startup startup;

    @Column(name = "total_score", nullable = false)
    private double totalScore;

    @Column(name = "skills_score", nullable = false)
    private double skillsScore;

    @Column(name = "industry_score", nullable = false)
    private double industryScore;

    @Column(name = "project_score", nullable = false)
    private double projectScore;

    @Column(name = "education_experience_score", nullable = false)
    private double educationExperienceScore;

    @Column(name = "role_score", nullable = false)
    private double roleScore;

    @Column(name = "location_score", nullable = false)
    private double locationScore;

    @Column(name = "shared_skills", columnDefinition = "TEXT")
    private String sharedSkills;

    @Column(name = "relevant_projects", columnDefinition = "TEXT")
    private String relevantProjects;

    @Column(name = "industry_connection", length = 255)
    private String industryConnection;

    @Column(name = "match_reason", nullable = false, columnDefinition = "TEXT")
    private String matchReason;

    @Column(name = "calculated_at", nullable = false)
    private LocalDateTime calculatedAt;

    @PrePersist
    @PreUpdate
    protected void onCalc() {
        this.calculatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Founder getFounder() { return founder; }
    public void setFounder(Founder founder) { this.founder = founder; }

    public Startup getStartup() { return startup; }
    public void setStartup(Startup startup) { this.startup = startup; }

    public double getTotalScore() { return totalScore; }
    public void setTotalScore(double totalScore) { this.totalScore = totalScore; }

    public double getSkillsScore() { return skillsScore; }
    public void setSkillsScore(double skillsScore) { this.skillsScore = skillsScore; }

    public double getIndustryScore() { return industryScore; }
    public void setIndustryScore(double industryScore) { this.industryScore = industryScore; }

    public double getProjectScore() { return projectScore; }
    public void setProjectScore(double projectScore) { this.projectScore = projectScore; }

    public double getEducationExperienceScore() { return educationExperienceScore; }
    public void setEducationExperienceScore(double educationExperienceScore) { this.educationExperienceScore = educationExperienceScore; }

    public double getRoleScore() { return roleScore; }
    public void setRoleScore(double roleScore) { this.roleScore = roleScore; }

    public double getLocationScore() { return locationScore; }
    public void setLocationScore(double locationScore) { this.locationScore = locationScore; }

    public String getSharedSkills() { return sharedSkills; }
    public void setSharedSkills(String sharedSkills) { this.sharedSkills = sharedSkills; }

    public String getRelevantProjects() { return relevantProjects; }
    public void setRelevantProjects(String relevantProjects) { this.relevantProjects = relevantProjects; }

    public String getIndustryConnection() { return industryConnection; }
    public void setIndustryConnection(String industryConnection) { this.industryConnection = industryConnection; }

    public String getMatchReason() { return matchReason; }
    public void setMatchReason(String matchReason) { this.matchReason = matchReason; }

    public LocalDateTime getCalculatedAt() { return calculatedAt; }
    public void setCalculatedAt(LocalDateTime calculatedAt) { this.calculatedAt = calculatedAt; }
}
