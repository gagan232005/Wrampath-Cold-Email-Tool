package com.wrampath.controller;

import com.wrampath.dto.ResumeParseResponse;
import com.wrampath.service.ResumeParserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/profile/resume")
@Tag(name = "Resume Parser", description = "Upload PDF resume and extract structured profile suggestions")
public class ResumeController {

    private final ResumeParserService resumeParserService;

    public ResumeController(ResumeParserService resumeParserService) {
        this.resumeParserService = resumeParserService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload PDF resume and extract reviewable profile suggestions")
    public ResponseEntity<ResumeParseResponse> uploadResume(@RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(resumeParserService.parseResumePdf(file));
    }
}
