package com.wrampath.service;

import com.wrampath.dto.ResumeParseResponse;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class ResumeParserServiceTest {

    @Test
    void extractsEducationSkillsAndProjectsFromPdf() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                cs.newLineAtOffset(50, 720);
                String[] lines = {
                        "Riya Kulkarni",
                        "EDUCATION",
                        "NIT Surathkal - B.Tech in Computer Science (2025)",
                        "SKILLS",
                        "Java, Python, React, Spring Boot, MySQL, Docker",
                        "PROJECTS",
                        "FinTrack API | Java, Spring Boot, MySQL",
                        "- Built an expense analytics service with REST APIs"
                };
                for (String line : lines) {
                    cs.showText(line);
                    cs.newLineAtOffset(0, -16);
                }
                cs.endText();
            }
            doc.save(baos);
        }

        ResumeParserService parser = new ResumeParserService(null, null, null);
        MockMultipartFile file = new MockMultipartFile("file", "riya_cv.pdf", "application/pdf", baos.toByteArray());
        String rawText = parser.extractTextFromPdfBytes(file);
        ResumeParseResponse parsed = parser.extractStructuredSuggestions("riya_cv.pdf", rawText);

        assertEquals("riya_cv.pdf", parsed.getFilename());
        assertEquals("B.Tech", parsed.getSuggestedDegree());
        assertEquals(2025, parsed.getSuggestedGraduationYear());
        assertTrue(parsed.getSuggestedProgrammingLanguages().contains("Java"));
        assertTrue(parsed.getSuggestedFrameworks().contains("Spring Boot"));
        assertFalse(parsed.getSuggestedProjects().isEmpty());
        assertNotNull(parsed.getReviewNotice());
    }
}
