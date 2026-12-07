package com.wrampath.service;

import com.wrampath.dto.ResumeParseResponse;
import com.wrampath.dto.UserProfileRequest;
import com.wrampath.entity.User;
import com.wrampath.entity.UserProfile;
import com.wrampath.exception.ApiException;
import com.wrampath.repository.UserProfileRepository;
import com.wrampath.security.CurrentUserService;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ResumeParserService {

    private static final List<String> KNOWN_LANGUAGES = List.of(
            "Java", "Python", "JavaScript", "TypeScript", "C++", "C#", "Go", "Golang",
            "Rust", "Kotlin", "Swift", "SQL", "Ruby", "PHP", "Scala", "R", "Dart"
    );

    private static final List<String> KNOWN_FRAMEWORKS = List.of(
            "Spring Boot", "Spring", "React", "React.js", "Next.js", "Node.js", "Express",
            "Django", "Flask", "FastAPI", "Angular", "Vue.js", "Tailwind CSS", "Hibernate",
            "Flutter", "TensorFlow", "PyTorch", "LangChain", "Scikit-learn"
    );

    private static final List<String> KNOWN_GENERAL_SKILLS = List.of(
            "MySQL", "PostgreSQL", "MongoDB", "Redis", "Kafka", "Docker", "Kubernetes",
            "AWS", "GCP", "Azure", "REST API", "GraphQL", "Microservices", "Git", "CI/CD",
            "Machine Learning", "Deep Learning", "NLP", "LLM", "Data Structures", "System Design",
            "Product Management", "UI/UX", "Figma", "FinTech", "Payments", "Linux", "Agile"
    );

    private static final List<String> DEGREE_KEYWORDS = List.of(
            "B.Tech", "B.E.", "BTech", "BE", "M.Tech", "MTech", "B.Sc", "M.Sc",
            "BCA", "MCA", "MBA", "B.Des", "Ph.D", "Bachelor of Technology", "Bachelor of Engineering"
    );

    private static final List<String> BRANCH_KEYWORDS = List.of(
            "Computer Science", "CSE", "Information Technology", "Electronics", "ECE",
            "Electrical", "Mechanical", "Data Science", "Artificial Intelligence", "AI & ML"
    );

    private final CurrentUserService currentUserService;
    private final UserProfileService userProfileService;
    private final UserProfileRepository userProfileRepository;

    public ResumeParserService(CurrentUserService currentUserService,
                               UserProfileService userProfileService,
                               UserProfileRepository userProfileRepository) {
        this.currentUserService = currentUserService;
        this.userProfileService = userProfileService;
        this.userProfileRepository = userProfileRepository;
    }

    @Transactional
    public ResumeParseResponse parseResumePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please upload a non-empty PDF file");
        }
        String filename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "resume.pdf";
        if (!filename.toLowerCase().endsWith(".pdf")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only PDF resume files are supported");
        }

        String rawText = extractTextFromPdfBytes(file);
        if (rawText.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No readable text found in the PDF. Ensure it is not a scanned image-only PDF.");
        }

        // Store raw resume reference on profile, WITHOUT overwriting user's approved fields
        User user = currentUserService.getCurrentUser();
        UserProfile profile = userProfileService.getOrCreateProfileEntity(user);
        profile.setResumeFilename(filename);
        profile.setResumeRawText(rawText);
        userProfileRepository.save(profile);

        return extractStructuredSuggestions(filename, rawText);
    }

    public String extractTextFromPdfBytes(MultipartFile file) {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Failed to parse PDF file: " + ex.getMessage());
        }
    }

    public ResumeParseResponse extractStructuredSuggestions(String filename, String rawText) {
        ResumeParseResponse response = new ResumeParseResponse();
        response.setFilename(filename);
        response.setExtractedTextPreview(rawText.length() > 1200 ? rawText.substring(0, 1200) + "..." : rawText);

        List<String> uncertainFields = new ArrayList<>();

        // 1. Programming languages, frameworks, and general skills
        List<String> langs = matchKeywords(rawText, KNOWN_LANGUAGES);
        List<String> frameworks = matchKeywords(rawText, KNOWN_FRAMEWORKS);
        List<String> generalSkills = matchKeywords(rawText, KNOWN_GENERAL_SKILLS);
        Set<String> combinedSkills = new LinkedHashSet<>();
        combinedSkills.addAll(generalSkills);
        combinedSkills.addAll(langs);
        combinedSkills.addAll(frameworks);

        response.setSuggestedProgrammingLanguages(langs);
        response.setSuggestedFrameworks(frameworks);
        response.setSuggestedSkills(new ArrayList<>(combinedSkills));
        if (combinedSkills.isEmpty()) {
            uncertainFields.add("skills");
        }

        // 2. Education (college, degree, branch, graduation year)
        String college = extractCollege(rawText);
        String degree = firstMatch(rawText, DEGREE_KEYWORDS);
        String branch = firstMatch(rawText, BRANCH_KEYWORDS);
        Integer gradYear = extractGraduationYear(rawText);

        response.setSuggestedCollege(college);
        response.setSuggestedDegree(degree);
        response.setSuggestedBranch(branch);
        response.setSuggestedGraduationYear(gradYear);
        if (college == null) uncertainFields.add("college");
        if (degree == null) uncertainFields.add("degree");
        if (gradYear == null) uncertainFields.add("graduationYear");

        // 3. Experience, internships, previous companies
        String experienceSection = extractSection(rawText, List.of("EXPERIENCE", "WORK EXPERIENCE", "INTERNSHIPS", "EMPLOYMENT"),
                List.of("PROJECTS", "EDUCATION", "SKILLS", "ACHIEVEMENTS", "CERTIFICATIONS"));
        String internships = extractInternships(rawText, experienceSection);
        String companies = extractCompanies(experienceSection);

        response.setSuggestedWorkExperience(experienceSection);
        response.setSuggestedInternships(internships);
        response.setSuggestedPreviousCompanies(companies);
        uncertainFields.add("previousCompanies");
        uncertainFields.add("workExperience");

        // 4. Projects
        List<UserProfileRequest.ProjectItem> projects = extractProjects(rawText);
        response.setSuggestedProjects(projects);
        if (projects.isEmpty()) {
            uncertainFields.add("projects");
        }

        response.setUncertainFields(uncertainFields);
        response.setReviewNotice(
                "Automated PDF extraction provides suggestions only. Please verify and edit all extracted education, experience, companies, and project details before saving."
        );
        return response;
    }

    private List<String> matchKeywords(String text, List<String> keywords) {
        List<String> found = new ArrayList<>();
        String lower = text.toLowerCase();
        for (String kw : keywords) {
            String escaped = Pattern.quote(kw.toLowerCase());
            Pattern p = Pattern.compile("(?<![a-z0-9])" + escaped + "(?![a-z0-9])");
            if (p.matcher(lower).find()) {
                found.add(kw);
            }
        }
        return found;
    }

    private String firstMatch(String text, List<String> keywords) {
        for (String kw : keywords) {
            if (text.toLowerCase().contains(kw.toLowerCase())) {
                return kw;
            }
        }
        return null;
    }

    private String extractCollege(String text) {
        String[] lines = text.split("\\r?\\n");
        Pattern pattern = Pattern.compile(".*\\b(Institute of Technology|University|College|IIT|NIT|IIIT|BITS|VIT|SRM|MIT|DTU|NSUT|RVCE|PES)\\b.*", Pattern.CASE_INSENSITIVE);
        for (String line : lines) {
            String clean = line.trim();
            if (clean.length() > 5 && clean.length() < 150 && pattern.matcher(clean).matches()) {
                return clean;
            }
        }
        return null;
    }

    private Integer extractGraduationYear(String text) {
        String eduSection = extractSection(text, List.of("EDUCATION", "ACADEMIC"), List.of("EXPERIENCE", "PROJECTS", "SKILLS"));
        String target = eduSection != null ? eduSection : text;
        Matcher m = Pattern.compile("\\b(201[8-9]|202[0-9]|2030)\\b").matcher(target);
        Integer latest = null;
        while (m.find()) {
            int y = Integer.parseInt(m.group(1));
            if (latest == null || y > latest) {
                latest = y;
            }
        }
        return latest;
    }

    private String extractSection(String text, List<String> startHeaders, List<String> stopHeaders) {
        String[] lines = text.split("\\r?\\n");
        StringBuilder sb = new StringBuilder();
        boolean capturing = false;
        for (String line : lines) {
            String trimmed = line.trim();
            String upper = trimmed.toUpperCase();
            if (!capturing) {
                if (trimmed.length() <= 40 && startHeaders.stream().anyMatch(upper::contains)) {
                    capturing = true;
                }
            } else {
                if (trimmed.length() <= 40 && stopHeaders.stream().anyMatch(h -> upper.equals(h) || upper.startsWith(h + " ") || upper.endsWith(" " + h))) {
                    break;
                }
                if (!trimmed.isEmpty()) {
                    sb.append(trimmed).append("\n");
                }
            }
        }
        String result = sb.toString().trim();
        return result.isEmpty() ? null : (result.length() > 1000 ? result.substring(0, 1000) : result);
    }

    private String extractInternships(String rawText, String expSection) {
        String source = expSection != null ? expSection : rawText;
        StringBuilder sb = new StringBuilder();
        for (String line : source.split("\\r?\\n")) {
            if (line.toLowerCase().contains("intern")) {
                sb.append(line.trim()).append("; ");
            }
        }
        String res = sb.toString().trim();
        return res.isEmpty() ? null : res;
    }

    private String extractCompanies(String expSection) {
        if (expSection == null) return null;
        List<String> companies = new ArrayList<>();
        Pattern p = Pattern.compile("(?:at|@|with)\\s+([A-Z][A-Za-z0-9&.\\- ]{2,40})");
        Matcher m = p.matcher(expSection);
        while (m.find() && companies.size() < 5) {
            String c = m.group(1).trim();
            if (!companies.contains(c)) {
                companies.add(c);
            }
        }
        return companies.isEmpty() ? null : String.join(", ", companies);
    }

    private List<UserProfileRequest.ProjectItem> extractProjects(String rawText) {
        String section = extractSection(rawText, List.of("PROJECTS", "PERSONAL PROJECTS", "ACADEMIC PROJECTS"),
                List.of("EDUCATION", "SKILLS", "ACHIEVEMENTS", "CERTIFICATIONS", "EXPERIENCE"));
        if (section == null) return List.of();

        List<UserProfileRequest.ProjectItem> items = new ArrayList<>();
        String[] lines = section.split("\\r?\\n");
        UserProfileRequest.ProjectItem current = null;
        for (String line : lines) {
            String clean = line.trim();
            if (clean.isEmpty()) continue;
            boolean looksLikeTitle = !clean.startsWith("-") && !clean.startsWith("•") && clean.length() < 90
                    && (clean.contains("|") || clean.contains("–") || clean.contains("-") || Character.isUpperCase(clean.charAt(0)));
            if (looksLikeTitle && (current == null || (current.getDescription() != null && !current.getDescription().isBlank()))) {
                current = new UserProfileRequest.ProjectItem();
                String[] parts = clean.split("\\|", 2);
                current.setTitle(parts[0].trim());
                if (parts.length > 1) {
                    current.setTechnologies(parts[1].trim());
                }
                current.setSourceType("RESUME");
                items.add(current);
                if (items.size() >= 5) break;
            } else if (current != null) {
                String existing = current.getDescription() != null ? current.getDescription() + " " : "";
                current.setDescription((existing + clean.replaceFirst("^[•\\-*]+\\s*", "")).trim());
            }
        }
        return items;
    }
}
