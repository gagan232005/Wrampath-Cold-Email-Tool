package com.wrampath.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public class UserProfileRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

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
    private List<EducationItem> educations;
    private List<ProjectItem> projects;

    public static class EducationItem {
        private String institution;
        private String degree;
        private String fieldOfStudy;
        private Integer startYear;
        private Integer endYear;
        private String gradeOrCgpa;
        private String sourceType;

        public String getInstitution() { return institution; }
        public void setInstitution(String institution) { this.institution = institution; }
        public String getDegree() { return degree; }
        public void setDegree(String degree) { this.degree = degree; }
        public String getFieldOfStudy() { return fieldOfStudy; }
        public void setFieldOfStudy(String fieldOfStudy) { this.fieldOfStudy = fieldOfStudy; }
        public Integer getStartYear() { return startYear; }
        public void setStartYear(Integer startYear) { this.startYear = startYear; }
        public Integer getEndYear() { return endYear; }
        public void setEndYear(Integer endYear) { this.endYear = endYear; }
        public String getGradeOrCgpa() { return gradeOrCgpa; }
        public void setGradeOrCgpa(String gradeOrCgpa) { this.gradeOrCgpa = gradeOrCgpa; }
        public String getSourceType() { return sourceType; }
        public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    }

    public static class ProjectItem {
        private String title;
        private String description;
        private String technologies;
        private String projectUrl;
        private String duration;
        private String sourceType;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getTechnologies() { return technologies; }
        public void setTechnologies(String technologies) { this.technologies = technologies; }
        public String getProjectUrl() { return projectUrl; }
        public void setProjectUrl(String projectUrl) { this.projectUrl = projectUrl; }
        public String getDuration() { return duration; }
        public void setDuration(String duration) { this.duration = duration; }
        public String getSourceType() { return sourceType; }
        public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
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
    public List<EducationItem> getEducations() { return educations; }
    public void setEducations(List<EducationItem> educations) { this.educations = educations; }
    public List<ProjectItem> getProjects() { return projects; }
    public void setProjects(List<ProjectItem> projects) { this.projects = projects; }
}
