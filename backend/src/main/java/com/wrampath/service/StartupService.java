package com.wrampath.service;

import com.wrampath.dto.CsvImportResponse;
import com.wrampath.dto.StartupRequest;
import com.wrampath.dto.StartupResponse;
import com.wrampath.entity.*;
import com.wrampath.exception.ApiException;
import com.wrampath.repository.StartupMatchRepository;
import com.wrampath.repository.StartupRepository;
import com.wrampath.security.CurrentUserService;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

@Service
public class StartupService {

    private final StartupRepository startupRepository;
    private final StartupMatchRepository startupMatchRepository;
    private final CurrentUserService currentUserService;
    private final UserProfileService userProfileService;
    private final MatchingService matchingService;

    public StartupService(StartupRepository startupRepository,
                          StartupMatchRepository startupMatchRepository,
                          CurrentUserService currentUserService,
                          UserProfileService userProfileService,
                          MatchingService matchingService) {
        this.startupRepository = startupRepository;
        this.startupMatchRepository = startupMatchRepository;
        this.currentUserService = currentUserService;
        this.userProfileService = userProfileService;
        this.matchingService = matchingService;
    }

    @Transactional(readOnly = true)
    public Page<StartupResponse> discoverStartups(String q,
                                                  String industry,
                                                  String location,
                                                  String fundingStage,
                                                  String employeeSize,
                                                  String technology,
                                                  String jobRole,
                                                  String sortBy,
                                                  int page,
                                                  int size) {
        User user = currentUserService.getCurrentUser();
        UserProfile profile = userProfileService.getOrCreateProfileEntity(user);

        Specification<Startup> spec = (root, query, cb) -> {
            query.distinct(true);
            List<Predicate> predicates = new ArrayList<>();

            if (q != null && !q.isBlank()) {
                String pattern = "%" + q.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("industry")), pattern),
                        cb.like(cb.lower(root.get("location")), pattern)
                ));
            }
            if (industry != null && !industry.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("industry")), industry.trim().toLowerCase()));
            }
            if (location != null && !location.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("location")), location.trim().toLowerCase()));
            }
            if (fundingStage != null && !fundingStage.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("fundingStage")), "%" + fundingStage.trim().toLowerCase() + "%"));
            }
            if (employeeSize != null && !employeeSize.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("employeeSize")), employeeSize.trim().toLowerCase()));
            }
            if (technology != null && !technology.isBlank()) {
                Join<Startup, StartupTechnology> techJoin = root.join("technologies", JoinType.INNER);
                predicates.add(cb.like(cb.lower(techJoin.get("technologyName")), "%" + technology.trim().toLowerCase() + "%"));
            }
            if (jobRole != null && !jobRole.isBlank()) {
                String jr = jobRole.trim().toLowerCase();
                if (jr.contains("engineer") || jr.contains("developer") || jr.contains("backend") || jr.contains("frontend")) {
                    Join<Startup, StartupTechnology> techJoin = root.join("technologies", JoinType.LEFT);
                    predicates.add(cb.isNotNull(techJoin.get("technologyName")));
                } else {
                    predicates.add(cb.or(
                            cb.like(cb.lower(root.get("description")), "%" + jr + "%"),
                            cb.isNotNull(root.get("careersPage"))
                    ));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // If sorting by match score, fetch matched list and sort in memory, then paginate
        if ("match".equalsIgnoreCase(sortBy)) {
            List<Startup> all = startupRepository.findAll(spec);
            List<StartupResponse> mapped = all.stream()
                    .map(s -> toResponseWithMatch(s, profile))
                    .sorted(Comparator.comparing(StartupResponse::getMatchPercentage, Comparator.nullsLast(Comparator.reverseOrder())))
                    .toList();
            int start = Math.min(page * size, mapped.size());
            int end = Math.min(start + size, mapped.size());
            return new PageImpl<>(mapped.subList(start, end), PageRequest.of(page, size), mapped.size());
        }

        Sort sort = switch (sortBy != null ? sortBy : "name") {
            case "foundedYearDesc" -> Sort.by(Sort.Direction.DESC, "foundedYear");
            case "foundedYearAsc" -> Sort.by(Sort.Direction.ASC, "foundedYear");
            default -> Sort.by(Sort.Direction.ASC, "name");
        };

        Page<Startup> startupPage = startupRepository.findAll(spec, PageRequest.of(page, size, sort));
        return startupPage.map(s -> toResponseWithMatch(s, profile));
    }

    @Transactional(readOnly = true)
    public StartupResponse getStartupById(Long id) {
        User user = currentUserService.getCurrentUser();
        UserProfile profile = userProfileService.getOrCreateProfileEntity(user);
        Startup startup = startupRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Startup not found with id: " + id));
        return toResponseWithMatch(startup, profile);
    }

    @Transactional
    public StartupResponse createStartup(StartupRequest request) {
        if (startupRepository.existsByNameIgnoreCase(request.getName().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "Startup already exists: " + request.getName());
        }
        Startup startup = new Startup();
        applyRequest(startup, request);
        Startup saved = startupRepository.save(startup);
        User user = currentUserService.getCurrentUser();
        return toResponseWithMatch(saved, userProfileService.getOrCreateProfileEntity(user));
    }

    @Transactional
    public StartupResponse updateStartup(Long id, StartupRequest request) {
        Startup startup = startupRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Startup not found with id: " + id));
        applyRequest(startup, request);
        Startup saved = startupRepository.save(startup);
        User user = currentUserService.getCurrentUser();
        return toResponseWithMatch(saved, userProfileService.getOrCreateProfileEntity(user));
    }

    @Transactional
    public void deleteStartup(Long id) {
        if (!startupRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Startup not found with id: " + id);
        }
        startupRepository.deleteById(id);
    }

    @Transactional
    public CsvImportResponse importCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please upload a non-empty CSV file");
        }
        int totalRows = 0;
        int imported = 0;
        int skipped = 0;
        List<String> errors = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "CSV file is empty");
            }
            String line;
            int rowNum = 1;
            while ((line = reader.readLine()) != null) {
                rowNum++;
                if (line.isBlank()) continue;
                totalRows++;
                List<String> cols = parseCsvLine(line);
                if (cols.size() < 6) {
                    errors.add("Row " + rowNum + ": Expected at least 6 columns (name,website,industry,description,location,source_url)");
                    continue;
                }
                String name = cols.get(0).trim();
                if (name.isEmpty()) {
                    errors.add("Row " + rowNum + ": Startup name is empty");
                    continue;
                }
                if (startupRepository.existsByNameIgnoreCase(name)) {
                    skipped++;
                    continue;
                }

                Startup s = new Startup();
                s.setName(name);
                s.setWebsite(cols.get(1).trim());
                s.setIndustry(cols.get(2).trim());
                s.setDescription(cols.get(3).trim());
                s.setLocation(cols.get(4).trim());
                s.setSourceUrl(cols.get(5).trim());
                if (cols.size() > 6 && !cols.get(6).isBlank()) {
                    try { s.setFoundedYear(Integer.parseInt(cols.get(6).trim())); } catch (NumberFormatException ignored) {}
                }
                if (cols.size() > 7 && !cols.get(7).isBlank()) s.setEmployeeSize(cols.get(7).trim());
                if (cols.size() > 8 && !cols.get(8).isBlank()) s.setFundingStage(cols.get(8).trim());
                if (cols.size() > 9 && !cols.get(9).isBlank()) s.setCareersPage(cols.get(9).trim());
                if (cols.size() > 10 && !cols.get(10).isBlank()) s.setLinkedinUrl(cols.get(10).trim());
                if (cols.size() > 11 && !cols.get(11).isBlank()) {
                    for (String tech : cols.get(11).split("\\|")) {
                        if (!tech.isBlank()) {
                            s.getTechnologies().add(new StartupTechnology(s, tech.trim()));
                        }
                    }
                }
                s.setLastVerifiedDate(LocalDate.now());
                startupRepository.save(s);
                imported++;
            }
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Failed to read CSV file: " + ex.getMessage());
        }

        return new CsvImportResponse(totalRows, imported, skipped, errors);
    }

    @Transactional(readOnly = true)
    public Map<String, List<String>> getFilterOptions() {
        Map<String, List<String>> opts = new LinkedHashMap<>();
        opts.put("industries", startupRepository.findDistinctIndustries());
        opts.put("locations", startupRepository.findDistinctLocations());
        opts.put("fundingStages", startupRepository.findDistinctFundingStages());
        opts.put("employeeSizes", startupRepository.findDistinctEmployeeSizes());
        opts.put("technologies", startupRepository.findDistinctTechnologies());
        return opts;
    }

    private void applyRequest(Startup s, StartupRequest req) {
        s.setName(req.getName().trim());
        s.setWebsite(req.getWebsite().trim());
        s.setIndustry(req.getIndustry().trim());
        s.setDescription(req.getDescription().trim());
        s.setLocation(req.getLocation().trim());
        s.setFoundedYear(req.getFoundedYear());
        s.setEmployeeSize(req.getEmployeeSize());
        s.setFundingStage(req.getFundingStage());
        s.setCareersPage(req.getCareersPage());
        s.setLinkedinUrl(req.getLinkedinUrl());
        s.setSourceUrl(req.getSourceUrl().trim());
        s.setLastVerifiedDate(req.getLastVerifiedDate() != null ? req.getLastVerifiedDate() : LocalDate.now());

        s.getTechnologies().clear();
        if (req.getTechnologies() != null) {
            Set<String> seen = new LinkedHashSet<>();
            for (String tech : req.getTechnologies()) {
                if (tech != null && !tech.isBlank() && seen.add(tech.trim().toLowerCase())) {
                    s.getTechnologies().add(new StartupTechnology(s, tech.trim()));
                }
            }
        }
    }

    private StartupResponse toResponseWithMatch(Startup s, UserProfile profile) {
        StartupResponse r = new StartupResponse();
        r.setId(s.getId());
        r.setName(s.getName());
        r.setWebsite(s.getWebsite());
        r.setIndustry(s.getIndustry());
        r.setDescription(s.getDescription());
        r.setLocation(s.getLocation());
        r.setFoundedYear(s.getFoundedYear());
        r.setEmployeeSize(s.getEmployeeSize());
        r.setFundingStage(s.getFundingStage());
        r.setCareersPage(s.getCareersPage());
        r.setLinkedinUrl(s.getLinkedinUrl());
        r.setCompanyContactEmail(s.getCompanyContactEmail());
        r.setCompanyContactType(s.getCompanyContactType());
        r.setCompanyContactSource(s.getCompanyContactSource());
        r.setCompanyContactVerifiedDate(s.getCompanyContactVerifiedDate());
        r.setSourceUrl(s.getSourceUrl());
        r.setLastVerifiedDate(s.getLastVerifiedDate());
        r.setTechnologies(s.getTechnologies().stream().map(StartupTechnology::getTechnologyName).toList());

        List<StartupResponse.FounderSummary> founderSummaries = s.getFounders().stream().map(f -> {
            StartupResponse.FounderSummary fs = new StartupResponse.FounderSummary();
            fs.setId(f.getId());
            fs.setFounderName(f.getFounderName());
            fs.setDesignation(f.getDesignation());
            fs.setVerificationStatus(f.getVerificationStatus().name());
            fs.setPublicEmail(f.getPublicEmail());
            return fs;
        }).toList();
        r.setFounders(founderSummaries);

        if (!s.getFounders().isEmpty()) {
            Founder primary = s.getFounders().get(0);
            MatchingService.MatchBreakdown b = matchingService.computeMatchBreakdown(profile, primary, s);
            r.setMatchPercentage(b.totalScore);
            r.setMatchReason(b.matchReason);
        } else {
            Founder synthetic = new Founder();
            synthetic.setDesignation("Founder");
            MatchingService.MatchBreakdown b = matchingService.computeMatchBreakdown(profile, synthetic, s);
            r.setMatchPercentage(b.totalScore);
            r.setMatchReason(b.matchReason);
        }

        return r;
    }

    private List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result;
    }
}
