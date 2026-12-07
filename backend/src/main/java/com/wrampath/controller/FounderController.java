package com.wrampath.controller;

import com.wrampath.dto.FounderRequest;
import com.wrampath.dto.FounderResponse;
import com.wrampath.service.FounderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/founders")
@Tag(name = "Founders", description = "Browse, inspect, and manage curated Indian startup founders")
public class FounderController {

    private final FounderService founderService;

    public FounderController(FounderService founderService) {
        this.founderService = founderService;
    }

    @GetMapping
    @Operation(summary = "List and filter startup founders")
    public ResponseEntity<Page<FounderResponse>> listFounders(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) String location,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(founderService.listFounders(q, industry, location, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get detailed founder profile with match explanation")
    public ResponseEntity<FounderResponse> getFounder(@PathVariable Long id) {
        return ResponseEntity.ok(founderService.getFounderById(id));
    }

    @PostMapping
    @Operation(summary = "Add a new founder record")
    public ResponseEntity<FounderResponse> createFounder(@Valid @RequestBody FounderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(founderService.createFounder(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a founder record")
    public ResponseEntity<FounderResponse> updateFounder(@PathVariable Long id,
                                                         @Valid @RequestBody FounderRequest request) {
        return ResponseEntity.ok(founderService.updateFounder(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a founder record")
    public ResponseEntity<Void> deleteFounder(@PathVariable Long id) {
        founderService.deleteFounder(id);
        return ResponseEntity.noContent().build();
    }
}
