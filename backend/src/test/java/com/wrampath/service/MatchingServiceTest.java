package com.wrampath.service;

import com.wrampath.entity.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MatchingServiceTest {

    @Test
    void computesExactWeightedScoreAndExplainsMatches() {
        MatchingService service = new MatchingService(null, null, null, null);

        UserProfile profile = new UserProfile();
        profile.setFullName("Aarav Sharma");
        profile.setCollege("IIT Bombay");
        profile.setDegree("B.Tech");
        profile.setBranch("Computer Science");
        profile.setProgrammingLanguages("Java, Go");
        profile.setFrameworks("Spring Boot, React");
        profile.setPreferredIndustries("FinTech");
        profile.setPreferredJobRoles("Backend Engineer");
        profile.setPreferredCities("Bengaluru");
        profile.setWorkExperience("Software Engineering Intern at FinTech startup");

        UserSkill sk1 = new UserSkill();
        sk1.setSkillName("Java");
        UserSkill sk2 = new UserSkill();
        sk2.setSkillName("AWS");
        profile.setSkills(List.of(sk1, sk2));

        UserProject proj = new UserProject();
        proj.setTitle("UPI Payment Gateway Simulator");
        proj.setDescription("Built a distributed payments service using Java and Spring Boot");
        proj.setTechnologies("Java, Spring Boot, MySQL");
        profile.setProjects(List.of(proj));

        Startup startup = new Startup();
        startup.setName("Razorpay");
        startup.setIndustry("FinTech");
        startup.setLocation("Bengaluru");
        startup.setDescription("Full-stack payments platform for Indian businesses.");
        startup.setTechnologies(List.of(
                new StartupTechnology(startup, "Java"),
                new StartupTechnology(startup, "Go"),
                new StartupTechnology(startup, "React"),
                new StartupTechnology(startup, "AWS")
        ));

        Founder founder = new Founder();
        founder.setStartup(startup);
        founder.setFounderName("Harshil Mathur");
        founder.setDesignation("CEO & Co-founder");
        founder.setBackground("IIT Roorkee alumnus building payments infrastructure.");
        founder.setSkills(List.of(
                new FounderSkill(founder, "FinTech"),
                new FounderSkill(founder, "Java")
        ));

        MatchingService.MatchBreakdown b = service.computeMatchBreakdown(profile, founder, startup);

        assertTrue(b.totalScore > 75.0 && b.totalScore <= 100.0, "Expected high match score, got: " + b.totalScore);
        assertEquals(100.0, b.industryScore);
        assertEquals(100.0, b.locationScore);
        assertFalse(b.sharedSkills.isEmpty());
        assertTrue(b.relevantProjects.contains("UPI Payment Gateway Simulator"));
        assertTrue(b.matchReason.contains("Bengaluru"));

        double expectedTotal = Math.round(((b.skillsScore * 0.30)
                + (b.industryScore * 0.20)
                + (b.projectScore * 0.20)
                + (b.educationExperienceScore * 0.10)
                + (b.roleScore * 0.15)
                + (b.locationScore * 0.05)) * 10.0) / 10.0;
        assertEquals(expectedTotal, b.totalScore);
    }
}
