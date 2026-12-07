package com.wrampath.service;

import com.wrampath.dto.FounderRequest;
import com.wrampath.dto.FounderResponse;
import com.wrampath.dto.MatchResponse;
import com.wrampath.entity.*;
import com.wrampath.exception.ApiException;
import com.wrampath.repository.FounderRepository;
import com.wrampath.repository.StartupRepository;
import com.wrampath.security.CurrentUserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

@Service
public class FounderService {

    private final FounderRepository founderRepository;
    private final StartupRepository startupRepository;
    private final CurrentUserService currentUserService;
    private final UserProfileService userProfileService;
    private final MatchingService matchingService;

    public FounderService(FounderRepository founderRepository,
                          StartupRepository startupRepository,
                          CurrentUserService currentUserService,
                          UserProfileService userProfileService,
                          MatchingService matchingService) {
        this.founderRepository = founderRepository;
        this.startupRepository = startupRepository;
        this.currentUserService = currentUserService;
        this.userProfileService = userProfileService;
        this.matchingService = matchingService;
    }

    @Transactional(readOnly = true)
    public Page<FounderResponse> listFounders(String q, String industry, String location, int page, int size) {
        User user = currentUserService.getCurrentUser();
        UserProfile profile = userProfileService.getOrCreateProfileEntity(user);
        Page<Founder> founders = founderRepository.searchFounders(
                blankToNull(q), blankToNull(industry), blankToNull(location),
                PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "founderName"))
        );
        return founders.map(f -> toResponse(f, profile));
    }

    @Transactional(readOnly = true)
    public FounderResponse getFounderById(Long id) {
        User user = currentUserService.getCurrentUser();
        UserProfile profile = userProfileService.getOrCreateProfileEntity(user);
        Founder founder = founderRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Founder not found with id: " + id));
        return toResponse(founder, profile);
    }

    @Transactional
    public FounderResponse createFounder(FounderRequest request) {
        Startup startup = startupRepository.findById(request.getStartupId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Startup not found: " + request.getStartupId()));
        if (founderRepository.findByStartupIdAndFounderNameIgnoreCase(startup.getId(), request.getFounderName().trim()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Founder already exists for this startup");
        }
        Founder founder = new Founder();
        founder.setStartup(startup);
        applyRequest(founder, request);
        Founder saved = founderRepository.save(founder);
        User user = currentUserService.getCurrentUser();
        return toResponse(saved, userProfileService.getOrCreateProfileEntity(user));
    }

    @Transactional
    public FounderResponse updateFounder(Long id, FounderRequest request) {
        Founder founder = founderRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Founder not found with id: " + id));
        if (!founder.getStartup().getId().equals(request.getStartupId())) {
            Startup startup = startupRepository.findById(request.getStartupId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Startup not found: " + request.getStartupId()));
            founder.setStartup(startup);
        }
        applyRequest(founder, request);
        Founder saved = founderRepository.save(founder);
        User user = currentUserService.getCurrentUser();
        return toResponse(saved, userProfileService.getOrCreateProfileEntity(user));
    }

    @Transactional
    public void deleteFounder(Long id) {
        if (!founderRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Founder not found with id: " + id);
        }
        founderRepository.deleteById(id);
    }

    private void applyRequest(Founder f, FounderRequest req) {
        f.setFounderName(req.getFounderName().trim());
        f.setDesignation(req.getDesignation().trim());
        f.setBackground(req.getBackground());
        f.setProfessionalExperience(req.getProfessionalExperience());
        f.setLinkedinUrl(req.getLinkedinUrl());
        String email = req.getPublicEmail() != null && !req.getPublicEmail().isBlank() ? req.getPublicEmail().trim() : null;
        f.setPublicEmail(email);
        f.setEmailSource(req.getEmailSource());
        if (email == null) {
            f.setVerificationStatus(VerificationStatus.UNAVAILABLE);
        } else {
            f.setVerificationStatus(req.getVerificationStatus() != null ? req.getVerificationStatus() : VerificationStatus.UNVERIFIED);
        }
        f.setVerificationDate(req.getVerificationDate() != null ? req.getVerificationDate() : LocalDate.now());
        f.setSourceUrl(req.getSourceUrl().trim());

        f.getSkills().clear();
        if (req.getSkills() != null) {
            Set<String> seen = new LinkedHashSet<>();
            for (String skill : req.getSkills()) {
                if (skill != null && !skill.isBlank() && seen.add(skill.trim().toLowerCase())) {
                    f.getSkills().add(new FounderSkill(f, skill.trim()));
                }
            }
        }
    }

    private FounderResponse toResponse(Founder f, UserProfile profile) {
        FounderResponse r = new FounderResponse();
        r.setId(f.getId());
        r.setStartupId(f.getStartup().getId());
        r.setStartupName(f.getStartup().getName());
        r.setStartupIndustry(f.getStartup().getIndustry());
        r.setStartupLocation(f.getStartup().getLocation());
        r.setStartupWebsite(f.getStartup().getWebsite());
        r.setStartupDescription(f.getStartup().getDescription());
        r.setCompanyContactEmail(f.getStartup().getCompanyContactEmail());
        r.setCompanyContactType(f.getStartup().getCompanyContactType());
        r.setCompanyContactSource(f.getStartup().getCompanyContactSource());
        r.setCompanyContactVerifiedDate(f.getStartup().getCompanyContactVerifiedDate());
        r.setFounderName(f.getFounderName());
        r.setDesignation(f.getDesignation());
        r.setBackground(f.getBackground());
        r.setProfessionalExperience(f.getProfessionalExperience());
        r.setLinkedinUrl(f.getLinkedinUrl());
        r.setPublicEmail(f.getPublicEmail());
        r.setEmailSource(f.getEmailSource());
        r.setVerificationStatus(f.getVerificationStatus().name());
        r.setVerificationDate(f.getVerificationDate());
        r.setSourceUrl(f.getSourceUrl());
        r.setSkills(f.getSkills().stream().map(FounderSkill::getSkillName).toList());

        MatchingService.MatchBreakdown b = matchingService.computeMatchBreakdown(profile, f, f.getStartup());
        r.setMatchScore(b.totalScore);
        r.setSharedSkills(b.sharedSkills);
        r.setRelevantProjects(b.relevantProjects);
        r.setIndustryConnection(b.industryConnection);
        r.setMatchReason(b.matchReason);
        return r;
    }

    private String blankToNull(String val) {
        return (val == null || val.isBlank()) ? null : val.trim();
    }
}
