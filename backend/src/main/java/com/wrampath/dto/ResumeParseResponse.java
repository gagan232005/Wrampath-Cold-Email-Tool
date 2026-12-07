package com.wrampath.dto;

import java.util.List;

public class ResumeParseResponse {
    private String filename;
    private String extractedTextPreview;
    private String suggestedCollege;
    private String suggestedDegree;
    private String suggestedBranch;
    private Integer suggestedGraduationYear;
    private List<String> suggestedSkills;
    private List<String> suggestedProgrammingLanguages;
    private List<String> suggestedFrameworks;
    private String suggestedPreviousCompanies;
    private String suggestedInternships;
    private String suggestedWorkExperience;
    private List<UserProfileRequest.ProjectItem> suggestedProjects;
    private List<String> uncertainFields;
    private String reviewNotice;

    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
    public String getExtractedTextPreview() { return extractedTextPreview; }
    public void setExtractedTextPreview(String extractedTextPreview) { this.extractedTextPreview = extractedTextPreview; }
    public String getSuggestedCollege() { return suggestedCollege; }
    public void setSuggestedCollege(String suggestedCollege) { this.suggestedCollege = suggestedCollege; }
    public String getSuggestedDegree() { return suggestedDegree; }
    public void setSuggestedDegree(String suggestedDegree) { this.suggestedDegree = suggestedDegree; }
    public String getSuggestedBranch() { return suggestedBranch; }
    public void setSuggestedBranch(String suggestedBranch) { this.suggestedBranch = suggestedBranch; }
    public Integer getSuggestedGraduationYear() { return suggestedGraduationYear; }
    public void setSuggestedGraduationYear(Integer suggestedGraduationYear) { this.suggestedGraduationYear = suggestedGraduationYear; }
    public List<String> getSuggestedSkills() { return suggestedSkills; }
    public void setSuggestedSkills(List<String> suggestedSkills) { this.suggestedSkills = suggestedSkills; }
    public List<String> getSuggestedProgrammingLanguages() { return suggestedProgrammingLanguages; }
    public void setSuggestedProgrammingLanguages(List<String> suggestedProgrammingLanguages) { this.suggestedProgrammingLanguages = suggestedProgrammingLanguages; }
    public List<String> getSuggestedFrameworks() { return suggestedFrameworks; }
    public void setSuggestedFrameworks(List<String> suggestedFrameworks) { this.suggestedFrameworks = suggestedFrameworks; }
    public String getSuggestedPreviousCompanies() { return suggestedPreviousCompanies; }
    public void setSuggestedPreviousCompanies(String suggestedPreviousCompanies) { this.suggestedPreviousCompanies = suggestedPreviousCompanies; }
    public String getSuggestedInternships() { return suggestedInternships; }
    public void setSuggestedInternships(String suggestedInternships) { this.suggestedInternships = suggestedInternships; }
    public String getSuggestedWorkExperience() { return suggestedWorkExperience; }
    public void setSuggestedWorkExperience(String suggestedWorkExperience) { this.suggestedWorkExperience = suggestedWorkExperience; }
    public List<UserProfileRequest.ProjectItem> getSuggestedProjects() { return suggestedProjects; }
    public void setSuggestedProjects(List<UserProfileRequest.ProjectItem> suggestedProjects) { this.suggestedProjects = suggestedProjects; }
    public List<String> getUncertainFields() { return uncertainFields; }
    public void setUncertainFields(List<String> uncertainFields) { this.uncertainFields = uncertainFields; }
    public String getReviewNotice() { return reviewNotice; }
    public void setReviewNotice(String reviewNotice) { this.reviewNotice = reviewNotice; }
}
