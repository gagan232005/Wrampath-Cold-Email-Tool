package com.wrampath.dto;

import java.time.LocalDateTime;
import java.util.List;

public class UserProfileResponse {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String college;
    private String degree;
    private String branch;
    private Integer graduationYear;
    private List<String> skills;
    private List<String> programmingLanguages;
    private List<String> frameworks;
    private String previousCompanies;
    private String internships;
    private String workExperience;
    private String interests;
    private List<String> preferredJobRoles;
    private List<String> preferredCities;
    private List<String> preferredIndustries;
    private String bio;
    private String resumeFilename;
    private int profileCompletionPct;
    private List<UserProfileRequest.EducationItem> educations;
    private List<UserProfileRequest.ProjectItem> projects;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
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
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
    public List<String> getProgrammingLanguages() { return programmingLanguages; }
    public void setProgrammingLanguages(List<String> programmingLanguages) { this.programmingLanguages = programmingLanguages; }
    public List<String> getFrameworks() { return frameworks; }
    public void setFrameworks(List<String> frameworks) { this.frameworks = frameworks; }
    public String getPreviousCompanies() { return previousCompanies; }
    public void setPreviousCompanies(String previousCompanies) { this.previousCompanies = previousCompanies; }
    public String getInternships() { return internships; }
    public void setInternships(String internships) { this.internships = internships; }
    public String getWorkExperience() { return workExperience; }
    public void setWorkExperience(String workExperience) { this.workExperience = workExperience; }
    public String getInterests() { return interests; }
    public void setInterests(String interests) { this.interests = interests; }
    public List<String> getPreferredJobRoles() { return preferredJobRoles; }
    public void setPreferredJobRoles(List<String> preferredJobRoles) { this.preferredJobRoles = preferredJobRoles; }
    public List<String> getPreferredCities() { return preferredCities; }
    public void setPreferredCities(List<String> preferredCities) { this.preferredCities = preferredCities; }
    public List<String> getPreferredIndustries() { return preferredIndustries; }
    public void setPreferredIndustries(List<String> preferredIndustries) { this.preferredIndustries = preferredIndustries; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getResumeFilename() { return resumeFilename; }
    public void setResumeFilename(String resumeFilename) { this.resumeFilename = resumeFilename; }
    public int getProfileCompletionPct() { return profileCompletionPct; }
    public void setProfileCompletionPct(int profileCompletionPct) { this.profileCompletionPct = profileCompletionPct; }
    public List<UserProfileRequest.EducationItem> getEducations() { return educations; }
    public void setEducations(List<UserProfileRequest.EducationItem> educations) { this.educations = educations; }
    public List<UserProfileRequest.ProjectItem> getProjects() { return projects; }
    public void setProjects(List<UserProfileRequest.ProjectItem> projects) { this.projects = projects; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
