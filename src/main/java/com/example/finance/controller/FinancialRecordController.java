package com.example.finance.controller;

import com.example.finance.dto.RecordRequest;
import com.example.finance.dto.RecordResponse;
import com.example.finance.entity.RecordType;
import com.example.finance.service.FinancialRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * Controller for managing financial records (Income/Expenses).
 * Enforces Role-Based Access Control (RBAC) and Data Ownership.
 */
@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
@Tag(name = "Financial Records", description = "Endpoints for managing financial records")
public class FinancialRecordController {

    private final FinancialRecordService recordService;

    @Operation(summary = "Create a new financial record")
    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<RecordResponse> createRecord(
            @Valid @RequestBody RecordRequest request,
            Authentication authentication) {
        return new ResponseEntity<>(recordService.createRecord(request, authentication.getName()), HttpStatus.CREATED);
    }

    /**
     * Fetches a paginated list of records.
     * Filtering: type, category, date range, or owner (implicit).
     */
    @Operation(summary = "Get all records with pagination and filtering")
    @GetMapping
    @PreAuthorize("hasAnyAuthority('VIEWER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<Page<RecordResponse>> getAllRecords(
            @RequestParam(required = false) RecordType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            Pageable pageable,
            Authentication authentication) {
        return ResponseEntity.ok(recordService.getAllRecords(authentication.getName(), type, category, keyword,
                startDate, endDate, pageable));
    }

    @Operation(summary = "Search records explicitly")
    @GetMapping("/search")
    @PreAuthorize("hasAnyAuthority('VIEWER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<Page<RecordResponse>> searchRecords(
            @RequestParam String keyword,
            Pageable pageable,
            Authentication authentication) {
        return ResponseEntity
                .ok(recordService.getAllRecords(authentication.getName(), null, null, keyword, null, null, pageable));
    }

    @Operation(summary = "Get record by ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('VIEWER', 'ANALYST', 'ADMIN')")
    public ResponseEntity<RecordResponse> getRecordById(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(recordService.getRecordById(id, authentication.getName()));
    }

    @Operation(summary = "Update an existing record")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<RecordResponse> updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody RecordRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(recordService.updateRecord(id, request, authentication.getName()));
    }

    @Operation(summary = "Hard delete a record")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long id, Authentication authentication) {
        recordService.deleteRecord(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Soft delete a record")
    @PatchMapping("/{id}/soft-delete")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> softDeleteRecord(@PathVariable Long id, Authentication authentication) {
        recordService.softDeleteRecord(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
