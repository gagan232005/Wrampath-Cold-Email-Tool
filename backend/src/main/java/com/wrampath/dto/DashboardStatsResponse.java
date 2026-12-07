package com.wrampath.dto;

import java.util.List;
import java.util.Map;

public class DashboardStatsResponse {
    private int profileCompletionPct;
    private long totalStartups;
    private long totalFounders;
    private long recommendedFounders;
    private double averageMatchScore;
    private long emailsGenerated;
    private long emailsSent;
    private long pendingApprovals;
    private long repliesRecorded;
    private boolean ollamaAvailable;
    private boolean smtpConfigured;
    private boolean testModeEnforced;
    private List<Map<String, Object>> outreachActivityChart;
    private List<Map<String, Object>> emailStatusDistribution;
    private List<Map<String, Object>> startupIndustryDistribution;
    private List<Map<String, Object>> matchingScoreDistribution;
    private List<MatchResponse> topMatches;
    private List<OutreachResponse> recentActivity;

    public int getProfileCompletionPct() { return profileCompletionPct; }
    public void setProfileCompletionPct(int profileCompletionPct) { this.profileCompletionPct = profileCompletionPct; }
    public long getTotalStartups() { return totalStartups; }
    public void setTotalStartups(long totalStartups) { this.totalStartups = totalStartups; }
    public long getTotalFounders() { return totalFounders; }
    public void setTotalFounders(long totalFounders) { this.totalFounders = totalFounders; }
    public long getRecommendedFounders() { return recommendedFounders; }
    public void setRecommendedFounders(long recommendedFounders) { this.recommendedFounders = recommendedFounders; }
    public double getAverageMatchScore() { return averageMatchScore; }
    public void setAverageMatchScore(double averageMatchScore) { this.averageMatchScore = averageMatchScore; }
    public long getEmailsGenerated() { return emailsGenerated; }
    public void setEmailsGenerated(long emailsGenerated) { this.emailsGenerated = emailsGenerated; }
    public long getEmailsSent() { return emailsSent; }
    public void setEmailsSent(long emailsSent) { this.emailsSent = emailsSent; }
    public long getPendingApprovals() { return pendingApprovals; }
    public void setPendingApprovals(long pendingApprovals) { this.pendingApprovals = pendingApprovals; }
    public long getRepliesRecorded() { return repliesRecorded; }
    public void setRepliesRecorded(long repliesRecorded) { this.repliesRecorded = repliesRecorded; }
    public boolean isOllamaAvailable() { return ollamaAvailable; }
    public void setOllamaAvailable(boolean ollamaAvailable) { this.ollamaAvailable = ollamaAvailable; }
    public boolean isSmtpConfigured() { return smtpConfigured; }
    public void setSmtpConfigured(boolean smtpConfigured) { this.smtpConfigured = smtpConfigured; }
    public boolean isTestModeEnforced() { return testModeEnforced; }
    public void setTestModeEnforced(boolean testModeEnforced) { this.testModeEnforced = testModeEnforced; }
    public List<Map<String, Object>> getOutreachActivityChart() { return outreachActivityChart; }
    public void setOutreachActivityChart(List<Map<String, Object>> outreachActivityChart) { this.outreachActivityChart = outreachActivityChart; }
    public List<Map<String, Object>> getEmailStatusDistribution() { return emailStatusDistribution; }
    public void setEmailStatusDistribution(List<Map<String, Object>> emailStatusDistribution) { this.emailStatusDistribution = emailStatusDistribution; }
    public List<Map<String, Object>> getStartupIndustryDistribution() { return startupIndustryDistribution; }
    public void setStartupIndustryDistribution(List<Map<String, Object>> startupIndustryDistribution) { this.startupIndustryDistribution = startupIndustryDistribution; }
    public List<Map<String, Object>> getMatchingScoreDistribution() { return matchingScoreDistribution; }
    public void setMatchingScoreDistribution(List<Map<String, Object>> matchingScoreDistribution) { this.matchingScoreDistribution = matchingScoreDistribution; }
    public List<MatchResponse> getTopMatches() { return topMatches; }
    public void setTopMatches(List<MatchResponse> topMatches) { this.topMatches = topMatches; }
    public List<OutreachResponse> getRecentActivity() { return recentActivity; }
    public void setRecentActivity(List<OutreachResponse> recentActivity) { this.recentActivity = recentActivity; }
}
