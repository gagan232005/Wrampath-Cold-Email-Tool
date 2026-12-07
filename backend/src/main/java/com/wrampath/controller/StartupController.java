package com.wrampath.controller;

import com.wrampath.dto.CsvImportResponse;
import com.wrampath.dto.StartupRequest;
import com.wrampath.dto.StartupResponse;
import com.wrampath.service.StartupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/startups")
@Tag(name = "Startups", description = "Indian startup discovery, management, and CSV import")
public class StartupController {

    private final StartupService startupService;

    public StartupController(StartupService startupService) {
        this.startupService = startupService;
    }

    @GetMapping
    @Operation(summary = "Search, filter, sort, and paginate Indian startups")
    public ResponseEntity<Page<StartupResponse>> getStartups(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String fundingStage,
            @RequestParam(required = false) String employeeSize,
            @RequestParam(required = false) String technology,
            @RequestParam(required = false) String jobRole,
            @RequestParam(defaultValue = "match") String sortBy,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(startupService.discoverStartups(
                q, industry, location, fundingStage, employeeSize, technology, jobRole, sortBy, page, size));
    }

    @GetMapping("/filters")
    @Operation(summary = "Get distinct filter values for startup discovery")
    public ResponseEntity<Map<String, List<String>>> getFilterOptions() {
        return ResponseEntity.ok(startupService.getFilterOptions());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get detailed startup profile by ID")
    public ResponseEntity<StartupResponse> getStartup(@PathVariable Long id) {
        return ResponseEntity.ok(startupService.getStartupById(id));
    }

    @PostMapping
    @Operation(summary = "Add a new curated Indian startup record")
    public ResponseEntity<StartupResponse> createStartup(@Valid @RequestBody StartupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(startupService.createStartup(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing startup record")
    public ResponseEntity<StartupResponse> updateStartup(@PathVariable Long id,
                                                         @Valid @RequestBody StartupRequest request) {
        return ResponseEntity.ok(startupService.updateStartup(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a startup record")
    public ResponseEntity<Void> deleteStartup(@PathVariable Long id) {
        startupService.deleteStartup(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Bulk import startups from CSV")
    public ResponseEntity<CsvImportResponse> importCsv(@RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(startupService.importCsv(file));
    }
}
