package com.wrampath.service;

import com.wrampath.dto.DashboardStatsResponse;
import com.wrampath.dto.MatchResponse;
import com.wrampath.dto.OutreachResponse;
import com.wrampath.entity.*;
import com.wrampath.repository.*;
import com.wrampath.security.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final CurrentUserService currentUserService;
    private final UserProfileService userProfileService;
    private final StartupRepository startupRepository;
    private final FounderRepository founderRepository;
    private final EmailDraftRepository emailDraftRepository;
    private final OutreachHistoryRepository outreachHistoryRepository;
    private final MatchingService matchingService;
    private final EmailGenerationService emailGenerationService;
    private final EmailSendingService emailSendingService;
    private final OutreachService outreachService;

    public DashboardService(CurrentUserService currentUserService,
                            UserProfileService userProfileService,
                            StartupRepository startupRepository,
                            FounderRepository founderRepository,
                            EmailDraftRepository emailDraftRepository,
                            OutreachHistoryRepository outreachHistoryRepository,
                            MatchingService matchingService,
                            EmailGenerationService emailGenerationService,
                            EmailSendingService emailSendingService,
                            OutreachService outreachService) {
        this.currentUserService = currentUserService;
        this.userProfileService = userProfileService;
        this.startupRepository = startupRepository;
        this.founderRepository = founderRepository;
        this.emailDraftRepository = emailDraftRepository;
        this.outreachHistoryRepository = outreachHistoryRepository;
        this.matchingService = matchingService;
        this.emailGenerationService = emailGenerationService;
        this.emailSendingService = emailSendingService;
        this.outreachService = outreachService;
    }

    @Transactional
    public DashboardStatsResponse getStats() {
        User user = currentUserService.getCurrentUser();
        UserProfile profile = userProfileService.getOrCreateProfileEntity(user);
        List<MatchResponse> matches = matchingService.getMatchesForCurrentUser(false);

        long totalStartups = startupRepository.count();
        long totalFounders = founderRepository.count();
        long recommendedFounders = matches.stream().filter(m -> m.getTotalScore() >= 35.0).count();
        double avgScore = matches.isEmpty()
                ? 0.0
                : Math.round(matches.stream().mapToDouble(MatchResponse::getTotalScore).average().orElse(0.0) * 10.0) / 10.0;

        long emailsGenerated = emailDraftRepository.countByUserId(user.getId());
        long pendingApprovals = emailDraftRepository.countByUserIdAndApprovedFalse(user.getId());
        long emailsSent = outreachHistoryRepository.countByUserIdAndStatus(user.getId(), OutreachStatus.SENT);
        long repliesRecorded = outreachHistoryRepository.countByUserIdAndStatus(user.getId(), OutreachStatus.REPLIED);

        List<OutreachHistory> outreachList = outreachHistoryRepository.findByUserIdOrderByUpdatedAtDesc(user.getId());

        // 1. Outreach activity chart (grouped by date)
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd");
        Map<String, long[]> dateCounts = new LinkedHashMap<>();
        outreachList.stream()
                .sorted(Comparator.comparing(OutreachHistory::getCreatedAt))
                .forEach(o -> {
                    String day = o.getCreatedAt().format(fmt);
                    long[] arr = dateCounts.computeIfAbsent(day, k -> new long[2]);
                    arr[0]++;
                    if (o.getStatus() == OutreachStatus.SENT || o.getStatus() == OutreachStatus.REPLIED) {
                        arr[1]++;
                    }
                });
        List<Map<String, Object>> outreachActivityChart = dateCounts.entrySet().stream()
                .map(e -> Map.<String, Object>of(
                        "date", e.getKey(),
                        "total", e.getValue()[0],
                        "sent", e.getValue()[1]
                ))
                .toList();

        // 2. Email status distribution
        Map<String, Long> statusMap = new LinkedHashMap<>();
        for (OutreachStatus st : OutreachStatus.values()) {
            statusMap.put(st.name(), 0L);
        }
        outreachList.forEach(o -> statusMap.merge(o.getStatus().name(), 1L, Long::sum));
        List<Map<String, Object>> emailStatusDist = statusMap.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .map(e -> Map.<String, Object>of("status", e.getKey(), "count", e.getValue()))
                .toList();

        // 3. Startup industry distribution
        Map<String, Long> industryMap = startupRepository.findAll().stream()
                .collect(Collectors.groupingBy(Startup::getIndustry, Collectors.counting()));
        List<Map<String, Object>> industryDist = industryMap.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> Map.<String, Object>of("industry", e.getKey(), "count", e.getValue()))
                .toList();

        // 4. Matching score distribution
        long b0 = matches.stream().filter(m -> m.getTotalScore() < 25).count();
        long b25 = matches.stream().filter(m -> m.getTotalScore() >= 25 && m.getTotalScore() < 50).count();
        long b50 = matches.stream().filter(m -> m.getTotalScore() >= 50 && m.getTotalScore() < 75).count();
        long b75 = matches.stream().filter(m -> m.getTotalScore() >= 75).count();
        List<Map<String, Object>> matchScoreDist = List.of(
                Map.of("range", "0-24%", "count", b0),
                Map.of("range", "25-49%", "count", b25),
                Map.of("range", "50-74%", "count", b50),
                Map.of("range", "75-100%", "count", b75)
        );

        DashboardStatsResponse res = new DashboardStatsResponse();
        res.setProfileCompletionPct(profile.getProfileCompletionPct());
        res.setTotalStartups(totalStartups);
        res.setTotalFounders(totalFounders);
        res.setRecommendedFounders(recommendedFounders);
        res.setAverageMatchScore(avgScore);
        res.setEmailsGenerated(emailsGenerated);
        res.setEmailsSent(emailsSent);
        res.setPendingApprovals(pendingApprovals);
        res.setRepliesRecorded(repliesRecorded);
        res.setOllamaAvailable(emailGenerationService.isOllamaAvailable());
        res.setSmtpConfigured(emailSendingService.isSmtpConfigured());
        res.setTestModeEnforced(emailSendingService.isTestModeEnforced());
        res.setOutreachActivityChart(outreachActivityChart);
        res.setEmailStatusDistribution(emailStatusDist);
        res.setStartupIndustryDistribution(industryDist);
        res.setMatchingScoreDistribution(matchScoreDist);
        res.setTopMatches(matches.stream().limit(5).toList());
        res.setRecentActivity(outreachList.stream().limit(6).map(outreachService::toResponse).toList());
        return res;
    }
}
