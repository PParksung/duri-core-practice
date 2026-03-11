package com.duri.duricore.community.controller;

import com.duri.duricore.community.dto.ReportCreateRequest;
import com.duri.duricore.community.dto.ReportResponse;
import com.duri.duricore.community.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/community/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping
    public ResponseEntity<ReportResponse> create(@RequestBody @Valid ReportCreateRequest request) {
        return ResponseEntity.ok(reportService.create(request));
    }

    @GetMapping("/{reportId}")
    public ResponseEntity<ReportResponse> getById(@PathVariable Long reportId) {
        return ResponseEntity.ok(reportService.getById(reportId));
    }
}
