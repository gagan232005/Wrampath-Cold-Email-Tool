package com.wrampath.dto;

import java.util.List;

public class MatchResponse {
    private Long matchId;
    private Long founderId;
    private String founderName;
    private String designation;
    private String founderLinkedinUrl;
    private String verificationStatus;
    private Long startupId;
    private String startupName;
    private String startupIndustry;
    private String startupLocation;
    private String startupWebsite;
    private double totalScore;
    private double skillsScore;
    private double industryScore;
    private double projectScore;
    private double educationExperienceScore;
    private double roleScore;
    private double locationScore;
    private List<String> sharedSkills;
    private List<String> relevantProjects;
    private String industryConnection;
    private String matchReason;

    public Long getMatchId() { return matchId; }
    public void setMatchId(Long matchId) { this.matchId = matchId; }
    public Long getFounderId() { return founderId; }
    public void setFounderId(Long founderId) { this.founderId = founderId; }
    public String getFounderName() { return founderName; }
    public void setFounderName(String founderName) { this.founderName = founderName; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public String getFounderLinkedinUrl() { return founderLinkedinUrl; }
    public void setFounderLinkedinUrl(String founderLinkedinUrl) { this.founderLinkedinUrl = founderLinkedinUrl; }
    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }
    public Long getStartupId() { return startupId; }
    public void setStartupId(Long startupId) { this.startupId = startupId; }
    public String getStartupName() { return startupName; }
    public void setStartupName(String startupName) { this.startupName = startupName; }
    public String getStartupIndustry() { return startupIndustry; }
    public void setStartupIndustry(String startupIndustry) { this.startupIndustry = startupIndustry; }
    public String getStartupLocation() { return startupLocation; }
    public void setStartupLocation(String startupLocation) { this.startupLocation = startupLocation; }
    public String getStartupWebsite() { return startupWebsite; }
    public void setStartupWebsite(String startupWebsite) { this.startupWebsite = startupWebsite; }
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
    public List<String> getSharedSkills() { return sharedSkills; }
    public void setSharedSkills(List<String> sharedSkills) { this.sharedSkills = sharedSkills; }
    public List<String> getRelevantProjects() { return relevantProjects; }
    public void setRelevantProjects(List<String> relevantProjects) { this.relevantProjects = relevantProjects; }
    public String getIndustryConnection() { return industryConnection; }
    public void setIndustryConnection(String industryConnection) { this.industryConnection = industryConnection; }
    public String getMatchReason() { return matchReason; }
    public void setMatchReason(String matchReason) { this.matchReason = matchReason; }
}
