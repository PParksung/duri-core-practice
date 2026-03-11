package com.duri.duricore.community.controller;

import com.duri.duricore.community.dto.*;
import com.duri.duricore.community.entity.ReportStatus;
import com.duri.duricore.community.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<PageResponse<AdminUserResponse>> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(adminService.listUsers(page, size));
    }

    @GetMapping("/users/reported")
    public ResponseEntity<PageResponse<AdminUserResponse>> listReportedUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(adminService.listReportedUsers(page, size));
    }

    @PatchMapping("/users/{userId}/status")
    public ResponseEntity<Void> updateUserStatus(
            @PathVariable Long userId,
            @RequestBody AdminUserStatusRequest request) {
        adminService.updateUserStatus(userId, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/posts/{postId}/hide")
    public ResponseEntity<Void> hidePost(@PathVariable Long postId) {
        adminService.hidePost(postId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/posts/{postId}")
    public ResponseEntity<Void> deletePost(@PathVariable Long postId) {
        adminService.deletePost(postId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/comments/{commentId}/hide")
    public ResponseEntity<Void> hideComment(@PathVariable Long commentId) {
        adminService.hideComment(commentId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long commentId) {
        adminService.deleteComment(commentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reports")
    public ResponseEntity<PageResponse<ReportResponse>> listReports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) ReportStatus status) {
        return ResponseEntity.ok(adminService.listReports(page, size, status));
    }

    @GetMapping("/reports/{reportId}")
    public ResponseEntity<ReportResponse> getReport(@PathVariable Long reportId) {
        return ResponseEntity.ok(adminService.getReport(reportId));
    }

    @PostMapping("/reports/{reportId}/process")
    public ResponseEntity<ReportResponse> processReport(
            @PathVariable Long reportId,
            @RequestBody ReportProcessRequest request) {
        return ResponseEntity.ok(adminService.processReport(reportId, request));
    }
}
