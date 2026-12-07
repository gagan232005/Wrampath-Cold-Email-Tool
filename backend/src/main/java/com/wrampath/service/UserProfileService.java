package com.wrampath.service;

import com.wrampath.dto.UserProfileRequest;
import com.wrampath.dto.UserProfileResponse;
import com.wrampath.entity.*;
import com.wrampath.repository.UserProfileRepository;
import com.wrampath.security.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final CurrentUserService currentUserService;

    public UserProfileService(UserProfileRepository userProfileRepository,
                              CurrentUserService currentUserService) {
        this.userProfileRepository = userProfileRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentProfile() {
        User user = currentUserService.getCurrentUser();
        UserProfile profile = userProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> createDefaultProfile(user));
        return toResponse(profile);
    }

    @Transactional
    public UserProfileResponse updateCurrentProfile(UserProfileRequest request) {
        User user = currentUserService.getCurrentUser();
        UserProfile profile = userProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> createDefaultProfile(user));

        profile.setFullName(request.getFullName().trim());
        user.setFullName(request.getFullName().trim());
        profile.setCollege(trimOrNull(request.getCollege()));
        profile.setDegree(trimOrNull(request.getDegree()));
        profile.setBranch(trimOrNull(request.getBranch()));
        profile.setGraduationYear(request.getGraduationYear());
        profile.setProgrammingLanguages(joinList(request.getProgrammingLanguages()));
        profile.setFrameworks(joinList(request.getFrameworks()));
        profile.setPreviousCompanies(trimOrNull(request.getPreviousCompanies()));
        profile.setInternships(trimOrNull(request.getInternships()));
        profile.setWorkExperience(trimOrNull(request.getWorkExperience()));
        profile.setInterests(trimOrNull(request.getInterests()));
        profile.setPreferredJobRoles(joinList(request.getPreferredJobRoles()));
        profile.setPreferredCities(joinList(request.getPreferredCities()));
        profile.setPreferredIndustries(joinList(request.getPreferredIndustries()));
        profile.setBio(trimOrNull(request.getBio()));

        // Synchronize normalized skills in place. Do not clear and recreate the
        // collection: with orphanRemoval=true Hibernate may INSERT a skill before
        // deleting the old row, violating uk_user_skill_name.
        syncSkills(profile, request);

        // Update normalized educations
        profile.getEducations().clear();
        if (request.getEducations() != null) {
            for (UserProfileRequest.EducationItem item : request.getEducations()) {
                if (item.getInstitution() == null || item.getInstitution().isBlank()) continue;
                UserEducation edu = new UserEducation();
                edu.setUserProfile(profile);
                edu.setInstitution(item.getInstitution().trim());
                edu.setDegree(trimOrNull(item.getDegree()));
                edu.setFieldOfStudy(trimOrNull(item.getFieldOfStudy()));
                edu.setStartYear(item.getStartYear());
                edu.setEndYear(item.getEndYear());
                edu.setGradeOrCgpa(trimOrNull(item.getGradeOrCgpa()));
                edu.setSourceType(item.getSourceType() != null ? item.getSourceType() : "MANUAL");
                profile.getEducations().add(edu);
            }
        }

        // Update normalized projects
        profile.getProjects().clear();
        if (request.getProjects() != null) {
            for (UserProfileRequest.ProjectItem item : request.getProjects()) {
                if (item.getTitle() == null || item.getTitle().isBlank()) continue;
                UserProject proj = new UserProject();
                proj.setUserProfile(profile);
                proj.setTitle(item.getTitle().trim());
                proj.setDescription(trimOrNull(item.getDescription()));
                proj.setTechnologies(trimOrNull(item.getTechnologies()));
                proj.setProjectUrl(trimOrNull(item.getProjectUrl()));
                proj.setDuration(trimOrNull(item.getDuration()));
                proj.setSourceType(item.getSourceType() != null ? item.getSourceType() : "MANUAL");
                profile.getProjects().add(proj);
            }
        }

        profile.setProfileCompletionPct(calculateCompletionPct(profile));
        UserProfile saved = userProfileRepository.save(profile);
        return toResponse(saved);
    }

    public UserProfile getOrCreateProfileEntity(User user) {
        return userProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> userProfileRepository.save(createDefaultProfile(user)));
    }

    private UserProfile createDefaultProfile(User user) {
        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setFullName(user.getFullName());
        profile.setEmail(user.getEmail());
        profile.setProfileCompletionPct(15);
        return profile;
    }

    private void syncSkills(UserProfile profile, UserProfileRequest request) {
        // Preserve the existing precedence: general skills, then languages,
        // then frameworks. A skill is stored only once, case-insensitively.
        Map<String, String> desired = new LinkedHashMap<>();
        Map<String, String> desiredNames = new LinkedHashMap<>();
        addDesiredSkills(desired, desiredNames, request.getSkills(), "GENERAL");
        addDesiredSkills(desired, desiredNames, request.getProgrammingLanguages(), "LANGUAGE");
        addDesiredSkills(desired, desiredNames, request.getFrameworks(), "FRAMEWORK");

        Map<String, UserSkill> existing = new LinkedHashMap<>();
        Iterator<UserSkill> iterator = profile.getSkills().iterator();

        while (iterator.hasNext()) {
            UserSkill current = iterator.next();
            String key = normalizeSkillKey(current.getSkillName());

            // Remove stale rows and any duplicate entries already present in the
            // in-memory collection. Existing matching rows are kept and updated.
            if (!desired.containsKey(key) || existing.containsKey(key)) {
                iterator.remove();
            } else {
                existing.put(key, current);
            }
        }

        for (Map.Entry<String, String> entry : desired.entrySet()) {
            String key = entry.getKey();
            String category = entry.getValue();
            UserSkill skill = existing.get(key);

            if (skill != null) {
                // Reuse the managed entity so its database row is updated,
                // not deleted and re-inserted.
                skill.setSkillName(desiredNames.get(key));
                skill.setCategory(category);
                if (skill.getSourceType() == null || skill.getSourceType().isBlank()) {
                    skill.setSourceType("MANUAL");
                }
            } else {
                UserSkill newSkill = new UserSkill();
                newSkill.setUserProfile(profile);
                newSkill.setSkillName(desiredNames.get(key));
                newSkill.setCategory(category);
                newSkill.setSourceType("MANUAL");
                profile.getSkills().add(newSkill);
            }
        }
    }

    private void addDesiredSkills(Map<String, String> desired,
                                  Map<String, String> desiredNames,
                                  List<String> items,
                                  String category) {
        if (items == null) return;
        for (String item : items) {
            if (item == null || item.isBlank()) continue;
            String clean = item.trim();
            String key = normalizeSkillKey(clean);
            if (!desired.containsKey(key)) {
                desired.put(key, category);
                desiredNames.put(key, clean);
            }
        }
    }

    private String normalizeSkillKey(String skillName) {
        return skillName == null ? "" : skillName.trim().toLowerCase(Locale.ROOT);
    }

    public int calculateCompletionPct(UserProfile p) {
        int score = 0;
        if (notBlank(p.getFullName())) score += 10;
        if (notBlank(p.getEmail())) score += 5;
        if (notBlank(p.getCollege()) || !p.getEducations().isEmpty()) score += 10;
        if (notBlank(p.getDegree()) && notBlank(p.getBranch())) score += 10;
        if (p.getGraduationYear() != null) score += 5;
        if (!p.getSkills().isEmpty()) score += 15;
        if (notBlank(p.getProgrammingLanguages()) || notBlank(p.getFrameworks())) score += 10;
        if (!p.getProjects().isEmpty()) score += 10;
        if (notBlank(p.getWorkExperience()) || notBlank(p.getInternships()) || notBlank(p.getPreviousCompanies())) score += 10;
        if (notBlank(p.getPreferredJobRoles())) score += 5;
        if (notBlank(p.getPreferredCities())) score += 5;
        if (notBlank(p.getPreferredIndustries()) || notBlank(p.getInterests())) score += 5;
        return Math.min(100, score);
    }

    public UserProfileResponse toResponse(UserProfile p) {
        UserProfileResponse res = new UserProfileResponse();
        res.setId(p.getId());
        res.setUserId(p.getUser().getId());
        res.setFullName(p.getFullName());
        res.setEmail(p.getEmail());
        res.setCollege(p.getCollege());
        res.setDegree(p.getDegree());
        res.setBranch(p.getBranch());
        res.setGraduationYear(p.getGraduationYear());
        res.setSkills(p.getSkills().stream().map(UserSkill::getSkillName).toList());
        res.setProgrammingLanguages(splitList(p.getProgrammingLanguages()));
        res.setFrameworks(splitList(p.getFrameworks()));
        res.setPreviousCompanies(p.getPreviousCompanies());
        res.setInternships(p.getInternships());
        res.setWorkExperience(p.getWorkExperience());
        res.setInterests(p.getInterests());
        res.setPreferredJobRoles(splitList(p.getPreferredJobRoles()));
        res.setPreferredCities(splitList(p.getPreferredCities()));
        res.setPreferredIndustries(splitList(p.getPreferredIndustries()));
        res.setBio(p.getBio());
        res.setResumeFilename(p.getResumeFilename());
        res.setProfileCompletionPct(p.getProfileCompletionPct());
        res.setUpdatedAt(p.getUpdatedAt());

        res.setEducations(p.getEducations().stream().map(e -> {
            UserProfileRequest.EducationItem item = new UserProfileRequest.EducationItem();
            item.setInstitution(e.getInstitution());
            item.setDegree(e.getDegree());
            item.setFieldOfStudy(e.getFieldOfStudy());
            item.setStartYear(e.getStartYear());
            item.setEndYear(e.getEndYear());
            item.setGradeOrCgpa(e.getGradeOrCgpa());
            item.setSourceType(e.getSourceType());
            return item;
        }).toList());

        res.setProjects(p.getProjects().stream().map(pr -> {
            UserProfileRequest.ProjectItem item = new UserProfileRequest.ProjectItem();
            item.setTitle(pr.getTitle());
            item.setDescription(pr.getDescription());
            item.setTechnologies(pr.getTechnologies());
            item.setProjectUrl(pr.getProjectUrl());
            item.setDuration(pr.getDuration());
            item.setSourceType(pr.getSourceType());
            return item;
        }).toList());

        return res;
    }

    public static List<String> splitList(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private String joinList(List<String> items) {
        if (items == null || items.isEmpty()) return null;
        return items.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .collect(Collectors.joining(", "));
    }

    private String trimOrNull(String val) {
        if (val == null || val.isBlank()) return null;
        return val.trim();
    }

    private boolean notBlank(String val) {
        return val != null && !val.isBlank();
    }
}
