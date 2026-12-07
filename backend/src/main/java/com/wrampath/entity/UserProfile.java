package com.wrampath.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_profiles", uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_profiles_user", columnNames = "user_id")
})
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_user_profiles_user"))
    private User user;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(nullable = false, length = 190)
    private String email;

    @Column(length = 220)
    private String college;

    @Column(length = 120)
    private String degree;

    @Column(length = 120)
    private String branch;

    @Column(name = "graduation_year")
    private Integer graduationYear;

    @Column(name = "programming_languages", columnDefinition = "TEXT")
    private String programmingLanguages;

    @Column(columnDefinition = "TEXT")
    private String frameworks;

    @Column(name = "previous_companies", columnDefinition = "TEXT")
    private String previousCompanies;

    @Column(columnDefinition = "TEXT")
    private String internships;

    @Column(name = "work_experience", columnDefinition = "TEXT")
    private String workExperience;

    @Column(columnDefinition = "TEXT")
    private String interests;

    @Column(name = "preferred_job_roles", columnDefinition = "TEXT")
    private String preferredJobRoles;

    @Column(name = "preferred_cities", columnDefinition = "TEXT")
    private String preferredCities;

    @Column(name = "preferred_industries", columnDefinition = "TEXT")
    private String preferredIndustries;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(name = "resume_filename", length = 255)
    private String resumeFilename;

    @Lob
    @Column(name = "resume_raw_text", columnDefinition = "LONGTEXT")
    private String resumeRawText;

    @Column(name = "profile_completion_pct", nullable = false)
    private int profileCompletionPct = 0;

    @OneToMany(mappedBy = "userProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserEducation> educations = new ArrayList<>();

    @OneToMany(mappedBy = "userProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserSkill> skills = new ArrayList<>();

    @OneToMany(mappedBy = "userProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserProject> projects = new ArrayList<>();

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

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }

    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public Integer getGraduationYear() { return graduationYear; }
    public void setGraduationYear(Integer graduationYear) { this.graduationYear = graduationYear; }

    public String getProgrammingLanguages() { return programmingLanguages; }
    public void setProgrammingLanguages(String programmingLanguages) { this.programmingLanguages = programmingLanguages; }

    public String getFrameworks() { return frameworks; }
    public void setFrameworks(String frameworks) { this.frameworks = frameworks; }

    public String getPreviousCompanies() { return previousCompanies; }
    public void setPreviousCompanies(String previousCompanies) { this.previousCompanies = previousCompanies; }

    public String getInternships() { return internships; }
    public void setInternships(String internships) { this.internships = internships; }

    public String getWorkExperience() { return workExperience; }
    public void setWorkExperience(String workExperience) { this.workExperience = workExperience; }

    public String getInterests() { return interests; }
    public void setInterests(String interests) { this.interests = interests; }

    public String getPreferredJobRoles() { return preferredJobRoles; }
    public void setPreferredJobRoles(String preferredJobRoles) { this.preferredJobRoles = preferredJobRoles; }

    public String getPreferredCities() { return preferredCities; }
    public void setPreferredCities(String preferredCities) { this.preferredCities = preferredCities; }

    public String getPreferredIndustries() { return preferredIndustries; }
    public void setPreferredIndustries(String preferredIndustries) { this.preferredIndustries = preferredIndustries; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getResumeFilename() { return resumeFilename; }
    public void setResumeFilename(String resumeFilename) { this.resumeFilename = resumeFilename; }

    public String getResumeRawText() { return resumeRawText; }
    public void setResumeRawText(String resumeRawText) { this.resumeRawText = resumeRawText; }

    public int getProfileCompletionPct() { return profileCompletionPct; }
    public void setProfileCompletionPct(int profileCompletionPct) { this.profileCompletionPct = profileCompletionPct; }

    public List<UserEducation> getEducations() { return educations; }
    public void setEducations(List<UserEducation> educations) { this.educations = educations; }

    public List<UserSkill> getSkills() { return skills; }
    public void setSkills(List<UserSkill> skills) { this.skills = skills; }

    public List<UserProject> getProjects() { return projects; }
    public void setProjects(List<UserProject> projects) { this.projects = projects; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
