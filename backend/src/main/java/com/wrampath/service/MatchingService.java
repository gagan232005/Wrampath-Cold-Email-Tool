package com.wrampath.service;

import com.wrampath.dto.MatchResponse;
import com.wrampath.entity.*;
import com.wrampath.repository.FounderRepository;
import com.wrampath.repository.StartupMatchRepository;
import com.wrampath.security.CurrentUserService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MatchingService {

    public static final double WEIGHT_SKILLS = 0.30;
    public static final double WEIGHT_INDUSTRY = 0.20;
    public static final double WEIGHT_PROJECTS = 0.20;
    public static final double WEIGHT_EDUCATION_EXPERIENCE = 0.10;
    public static final double WEIGHT_ROLE = 0.15;
    public static final double WEIGHT_LOCATION = 0.05;

    private final FounderRepository founderRepository;
    private final StartupMatchRepository startupMatchRepository;
    private final UserProfileService userProfileService;
    private final CurrentUserService currentUserService;

    public MatchingService(FounderRepository founderRepository,
                           StartupMatchRepository startupMatchRepository,
                           UserProfileService userProfileService,
                           CurrentUserService currentUserService) {
        this.founderRepository = founderRepository;
        this.startupMatchRepository = startupMatchRepository;
        this.userProfileService = userProfileService;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public List<MatchResponse> getMatchesForCurrentUser(boolean recalculate) {
        User user = currentUserService.getCurrentUser();
        UserProfile profile = userProfileService.getOrCreateProfileEntity(user);
        List<Founder> allFounders = founderRepository.findAll();

        if (recalculate || startupMatchRepository.findByUserIdOrderByTotalScoreDesc(user.getId()).size() != allFounders.size()) {
            recomputeAndSaveAll(user, profile, allFounders);
        }

        return startupMatchRepository.findByUserIdOrderByTotalScoreDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public List<MatchResponse> getRecommendedMatchesForCurrentUser(boolean recalculate) {
        return getMatchesForCurrentUser(recalculate).stream()
                .filter(m -> m.getTotalScore() >= 35.0)
                .toList();
    }    public List<MatchResponse> getTopMatchesForCurrentUser(int limit) {
        User user = currentUserService.getCurrentUser();
        UserProfile profile = userProfileService.getOrCreateProfileEntity(user);
        List<Founder> allFounders = founderRepository.findAll();
        if (startupMatchRepository.findByUserIdOrderByTotalScoreDesc(user.getId()).size() != allFounders.size()) {
            recomputeAndSaveAll(user, profile, allFounders);
        }
        return startupMatchRepository.findByUserIdOrderByTotalScoreDesc(user.getId(), PageRequest.of(0, limit))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public MatchResponse computeAndSaveForFounder(User user, UserProfile profile, Founder founder) {
        MatchBreakdown b = computeMatchBreakdown(profile, founder, founder.getStartup());
        StartupMatch match = startupMatchRepository.findByUserIdAndFounderId(user.getId(), founder.getId())
                .orElseGet(StartupMatch::new);
        applyBreakdown(match, user, founder, b);
        return toResponse(startupMatchRepository.save(match));
    }

    private void recomputeAndSaveAll(User user, UserProfile profile, List<Founder> founders) {
        Map<Long, StartupMatch> existingByFounder = startupMatchRepository.findByUserIdOrderByTotalScoreDesc(user.getId())
                .stream()
                .collect(Collectors.toMap(m -> m.getFounder().getId(), m -> m, (a, b) -> a));

        List<StartupMatch> toSave = new ArrayList<>();
        for (Founder founder : founders) {
            MatchBreakdown b = computeMatchBreakdown(profile, founder, founder.getStartup());
            StartupMatch match = existingByFounder.getOrDefault(founder.getId(), new StartupMatch());
            applyBreakdown(match, user, founder, b);
            toSave.add(match);
        }
        startupMatchRepository.saveAll(toSave);
    }

    private void applyBreakdown(StartupMatch match, User user, Founder founder, MatchBreakdown b) {
        match.setUser(user);
        match.setFounder(founder);
        match.setStartup(founder.getStartup());
        match.setTotalScore(b.totalScore);
        match.setSkillsScore(b.skillsScore);
        match.setIndustryScore(b.industryScore);
        match.setProjectScore(b.projectScore);
        match.setEducationExperienceScore(b.educationExperienceScore);
        match.setRoleScore(b.roleScore);
        match.setLocationScore(b.locationScore);
        match.setSharedSkills(String.join(", ", b.sharedSkills));
        match.setRelevantProjects(String.join("; ", b.relevantProjects));
        match.setIndustryConnection(b.industryConnection);
        match.setMatchReason(b.matchReason);
    }

    /**
     * Pure, independently testable Java matching engine.
     * Formula:
     * Score = (Skills * 0.30) + (Industry * 0.20) + (Projects * 0.20)
     *       + (Education/Experience * 0.10) + (Role * 0.15) + (Location * 0.05)
     */
    public MatchBreakdown computeMatchBreakdown(UserProfile profile, Founder founder, Startup startup) {
        Set<String> userSkills = collectUserSkills(profile);
        Set<String> targetSkills = collectTargetSkills(founder, startup);

        // 1. Skills similarity (0 - 100)
        List<String> sharedSkills = new ArrayList<>();
        for (String target : targetSkills) {
            for (String userSkill : userSkills) {
                if (userSkill.equalsIgnoreCase(target)
                        || (userSkill.length() > 2 && target.toLowerCase().contains(userSkill.toLowerCase()))
                        || (target.length() > 2 && userSkill.toLowerCase().contains(target.toLowerCase()))) {
                    sharedSkills.add(target);
                    break;
                }
            }
        }
        double skillsScore;
        if (userSkills.isEmpty() || targetSkills.isEmpty()) {
            skillsScore = 0.0;
        } else {
            double overlapRatio = (double) sharedSkills.size() / Math.min(targetSkills.size(), Math.max(userSkills.size(), 3));
            skillsScore = Math.min(100.0, round1(overlapRatio * 100.0));
        }

        // 2. Industry interest (0 - 100)
        List<String> preferredIndustries = UserProfileService.splitList(profile.getPreferredIndustries());
        String interests = safeLower(profile.getInterests());
        String startupIndustry = startup.getIndustry();
        double industryScore = 0.0;
        String industryConnection = "No explicit industry overlap yet";
        boolean directIndustryMatch = preferredIndustries.stream()
                .anyMatch(i -> i.equalsIgnoreCase(startupIndustry)
                        || startupIndustry.toLowerCase().contains(i.toLowerCase())
                        || i.toLowerCase().contains(startupIndustry.toLowerCase()));
        if (directIndustryMatch) {
            industryScore = 100.0;
            industryConnection = "Matches your preferred industry: " + startupIndustry;
        } else if (!interests.isEmpty() && (interests.contains(startupIndustry.toLowerCase())
                || startup.getDescription().toLowerCase().contains(interests))) {
            industryScore = 75.0;
            industryConnection = "Aligns with your stated interest in " + startupIndustry;
        } else if (!preferredIndustries.isEmpty()) {
            industryScore = 20.0;
            industryConnection = startupIndustry + " (adjacent to your listed sectors)";
        }

        // 3. Project relevance (0 - 100)
        List<String> relevantProjects = new ArrayList<>();
        String startupContext = (startup.getDescription() + " " + startup.getIndustry() + " " + String.join(" ", targetSkills)).toLowerCase();
        if (profile.getProjects() != null) {
            for (UserProject project : profile.getProjects()) {
                String projText = (safeLower(project.getTitle()) + " " + safeLower(project.getDescription()) + " " + safeLower(project.getTechnologies()));
                long hits = targetSkills.stream()
                        .filter(sk -> projText.contains(sk.toLowerCase()))
                        .count();
                if (hits > 0 || projText.contains(startupIndustry.toLowerCase())) {
                    relevantProjects.add(project.getTitle());
                }
            }
        }
        double projectScore = 0.0;
        if (profile.getProjects() != null && !profile.getProjects().isEmpty()) {
            if (!relevantProjects.isEmpty()) {
                projectScore = Math.min(100.0, 50.0 + (relevantProjects.size() * 25.0));
            } else {
                // Check if project descriptions share domain words with startup description
                boolean anyDomainWord = profile.getProjects().stream().anyMatch(p ->
                        sharesMeaningfulTokens(safeLower(p.getDescription()) + " " + safeLower(p.getTitle()), startupContext));
                projectScore = anyDomainWord ? 40.0 : 15.0;
            }
        }

        // 4. Education and experience alignment (0 - 100)
        double eduExpScore = 0.0;
        String founderText = (safeLower(founder.getBackground()) + " " + safeLower(founder.getProfessionalExperience())).trim();
        if (notBlank(profile.getCollege()) && founderText.contains(profile.getCollege().toLowerCase())) {
            eduExpScore += 55.0;
        } else if (notBlank(profile.getBranch()) && founderText.contains(profile.getBranch().toLowerCase())) {
            eduExpScore += 35.0;
        } else if (notBlank(profile.getDegree()) || notBlank(profile.getCollege())) {
            eduExpScore += 20.0;
        }
        if (notBlank(profile.getWorkExperience()) || notBlank(profile.getInternships()) || notBlank(profile.getPreviousCompanies())) {
            String userExp = safeLower(profile.getWorkExperience()) + " " + safeLower(profile.getInternships()) + " " + safeLower(profile.getPreviousCompanies());
            if (sharesMeaningfulTokens(userExp, founderText + " " + startupContext)) {
                eduExpScore += 45.0;
            } else {
                eduExpScore += 25.0;
            }
        }
        eduExpScore = Math.min(100.0, eduExpScore);

        // 5. Career role relevance (0 - 100)
        List<String> preferredRoles = UserProfileService.splitList(profile.getPreferredJobRoles());
        double roleScore = 0.0;
        if (!preferredRoles.isEmpty()) {
            boolean techStartup = targetSkills.stream().anyMatch(s ->
                    List.of("java", "python", "react", "node.js", "go", "aws", "kubernetes", "ml", "ai").contains(s.toLowerCase()));
            boolean matchesEngineering = preferredRoles.stream().anyMatch(r -> {
                String lr = r.toLowerCase();
                return lr.contains("engineer") || lr.contains("developer") || lr.contains("sde")
                        || lr.contains("backend") || lr.contains("frontend") || lr.contains("full")
                        || lr.contains("data") || lr.contains("ai") || lr.contains("ml");
            });
            boolean matchesProduct = preferredRoles.stream().anyMatch(r -> {
                String lr = r.toLowerCase();
                return lr.contains("product") || lr.contains("analyst") || lr.contains("operations")
                        || lr.contains("growth") || lr.contains("design");
            });
            if (matchesEngineering && techStartup) {
                roleScore = 85.0;
            } else if (matchesProduct && (founder.getDesignation().toLowerCase().contains("ceo")
                    || founder.getDesignation().toLowerCase().contains("product")
                    || founderText.contains("product"))) {
                roleScore = 85.0;
            } else {
                roleScore = 45.0;
            }
        }

        // 6. Location preference (0 - 100)
        List<String> preferredCities = UserProfileService.splitList(profile.getPreferredCities());
        double locationScore = 0.0;
        if (!preferredCities.isEmpty()) {
            boolean cityMatch = preferredCities.stream().anyMatch(c ->
                    c.equalsIgnoreCase(startup.getLocation())
                            || startup.getLocation().toLowerCase().contains(c.toLowerCase())
                            || c.toLowerCase().contains("remote"));
            locationScore = cityMatch ? 100.0 : 20.0;
        }

        double total = round1(
                (skillsScore * WEIGHT_SKILLS)
                        + (industryScore * WEIGHT_INDUSTRY)
                        + (projectScore * WEIGHT_PROJECTS)
                        + (eduExpScore * WEIGHT_EDUCATION_EXPERIENCE)
                        + (roleScore * WEIGHT_ROLE)
                        + (locationScore * WEIGHT_LOCATION)
        );

        String reason = buildReason(startup, founder, sharedSkills, relevantProjects, industryScore, locationScore);

        MatchBreakdown b = new MatchBreakdown();
        b.totalScore = Math.max(0.0, Math.min(100.0, total));
        b.skillsScore = round1(skillsScore);
        b.industryScore = round1(industryScore);
        b.projectScore = round1(projectScore);
        b.educationExperienceScore = round1(eduExpScore);
        b.roleScore = round1(roleScore);
        b.locationScore = round1(locationScore);
        b.sharedSkills = sharedSkills;
        b.relevantProjects = relevantProjects;
        b.industryConnection = industryConnection;
        b.matchReason = reason;
        return b;
    }

    private String buildReason(Startup startup, Founder founder,
                               List<String> sharedSkills,
                               List<String> relevantProjects,
                               double industryScore,
                               double locationScore) {
        List<String> parts = new ArrayList<>();
        if (!sharedSkills.isEmpty()) {
            parts.add("Shared technical alignment in " + String.join(", ", sharedSkills.stream().limit(4).toList()));
        }
        if (industryScore >= 75.0) {
            parts.add("Strong fit with your interest in " + startup.getIndustry());
        }
        if (!relevantProjects.isEmpty()) {
            parts.add("Relevant project experience (" + String.join(", ", relevantProjects.stream().limit(2).toList()) + ")");
        }
        if (locationScore >= 100.0) {
            parts.add("Located in your preferred city (" + startup.getLocation() + ")");
        }
        if (parts.isEmpty()) {
            parts.add(founder.getDesignation() + " at " + startup.getName() + " (" + startup.getIndustry() + ", " + startup.getLocation() + "). Complete more profile skills and preferences to refine this score.");
        }
        return String.join(". ", parts) + ".";
    }

    private Set<String> collectUserSkills(UserProfile profile) {
        Set<String> set = new LinkedHashSet<>();
        if (profile.getSkills() != null) {
            profile.getSkills().forEach(s -> {
                if (notBlank(s.getSkillName())) set.add(s.getSkillName().trim());
            });
        }
        UserProfileService.splitList(profile.getProgrammingLanguages()).forEach(set::add);
        UserProfileService.splitList(profile.getFrameworks()).forEach(set::add);
        return set;
    }

    private Set<String> collectTargetSkills(Founder founder, Startup startup) {
        Set<String> set = new LinkedHashSet<>();
        if (founder.getSkills() != null) {
            founder.getSkills().forEach(s -> {
                if (notBlank(s.getSkillName())) set.add(s.getSkillName().trim());
            });
        }
        if (startup.getTechnologies() != null) {
            startup.getTechnologies().forEach(t -> {
                if (notBlank(t.getTechnologyName())) set.add(t.getTechnologyName().trim());
            });
        }
        return set;
    }

    private boolean sharesMeaningfulTokens(String a, String b) {
        if (a.isBlank() || b.isBlank()) return false;
        Set<String> stop = Set.of("and", "the", "with", "for", "from", "that", "this", "using", "built", "worked", "platform", "system");
        Set<String> tokensA = Arrays.stream(a.split("[^a-z0-9]+"))
                .filter(t -> t.length() >= 4 && !stop.contains(t))
                .collect(Collectors.toSet());
        return Arrays.stream(b.split("[^a-z0-9]+"))
                .anyMatch(t -> t.length() >= 4 && tokensA.contains(t));
    }

    private MatchResponse toResponse(StartupMatch m) {
        MatchResponse r = new MatchResponse();
        r.setMatchId(m.getId());
        r.setFounderId(m.getFounder().getId());
        r.setFounderName(m.getFounder().getFounderName());
        r.setDesignation(m.getFounder().getDesignation());
        r.setFounderLinkedinUrl(m.getFounder().getLinkedinUrl());
        r.setVerificationStatus(m.getFounder().getVerificationStatus().name());
        r.setStartupId(m.getStartup().getId());
        r.setStartupName(m.getStartup().getName());
        r.setStartupIndustry(m.getStartup().getIndustry());
        r.setStartupLocation(m.getStartup().getLocation());
        r.setStartupWebsite(m.getStartup().getWebsite());
        r.setTotalScore(m.getTotalScore());
        r.setSkillsScore(m.getSkillsScore());
        r.setIndustryScore(m.getIndustryScore());
        r.setProjectScore(m.getProjectScore());
        r.setEducationExperienceScore(m.getEducationExperienceScore());
        r.setRoleScore(m.getRoleScore());
        r.setLocationScore(m.getLocationScore());
        r.setSharedSkills(UserProfileService.splitList(m.getSharedSkills()));
        r.setRelevantProjects(m.getRelevantProjects() == null || m.getRelevantProjects().isBlank()
                ? List.of()
                : Arrays.stream(m.getRelevantProjects().split(";")).map(String::trim).filter(s -> !s.isEmpty()).toList());
        r.setIndustryConnection(m.getIndustryConnection());
        r.setMatchReason(m.getMatchReason());
        return r;
    }

    private double round1(double val) {
        return Math.round(val * 10.0) / 10.0;
    }

    private String safeLower(String val) {
        return val == null ? "" : val.toLowerCase();
    }

    private boolean notBlank(String val) {
        return val != null && !val.isBlank();
    }

    public static class MatchBreakdown {
        public double totalScore;
        public double skillsScore;
        public double industryScore;
        public double projectScore;
        public double educationExperienceScore;
        public double roleScore;
        public double locationScore;
        public List<String> sharedSkills = List.of();
        public List<String> relevantProjects = List.of();
        public String industryConnection;
        public String matchReason;
    }
}

