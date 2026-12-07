package com.wrampath.controller;

import com.wrampath.dto.OutreachRequest;
import com.wrampath.dto.OutreachResponse;
import com.wrampath.dto.OutreachStatusUpdateRequest;
import com.wrampath.entity.OutreachStatus;
import com.wrampath.service.OutreachService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/outreach")
@Tag(name = "Outreach Tracker", description = "Track cold outreach history, statuses, notes, and follow-up dates")
public class OutreachController {

    private final OutreachService outreachService;

    public OutreachController(OutreachService outreachService) {
        this.outreachService = outreachService;
    }

    @GetMapping
    @Operation(summary = "List outreach history with optional status and text search")
    public ResponseEntity<List<OutreachResponse>> listOutreach(
            @RequestParam(required = false) OutreachStatus status,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(outreachService.listOutreach(status, q));
    }

    @PostMapping
    @Operation(summary = "Record a new outreach item")
    public ResponseEntity<OutreachResponse> createOutreach(@Valid @RequestBody OutreachRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(outreachService.createOutreach(request));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update outreach status, notes, or follow-up reminder date")
    public ResponseEntity<OutreachResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody OutreachStatusUpdateRequest request) {
        return ResponseEntity.ok(outreachService.updateStatus(id, request));
    }
}
