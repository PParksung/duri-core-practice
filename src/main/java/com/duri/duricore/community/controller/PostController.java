package com.duri.duricore.community.controller;

import com.duri.duricore.community.dto.*;
import com.duri.duricore.community.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/community/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public ResponseEntity<PostResponse> create(@RequestBody @Valid PostCreateRequest request) {
        return ResponseEntity.ok(postService.create(request));
    }

    @GetMapping("/{postId}")
    public ResponseEntity<PostResponse> getById(
            @PathVariable Long postId,
            @RequestParam(required = false) Long userId) {
        return ResponseEntity.ok(postService.getById(postId, userId));
    }

    @PutMapping("/{postId}")
    public ResponseEntity<PostResponse> update(
            @PathVariable Long postId,
            @RequestParam Long userId,
            @RequestBody PostUpdateRequest request) {
        return ResponseEntity.ok(postService.update(postId, userId, request));
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long postId,
            @RequestParam Long userId) {
        postService.delete(postId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<PageResponse<PostListItemResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "LATEST") String sortBy,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String searchType) {
        return ResponseEntity.ok(postService.list(page, size, sortBy, keyword, searchType));
    }

    @GetMapping("/{postId}/share")
    public ResponseEntity<PostShareResponse> share(@PathVariable Long postId) {
        return ResponseEntity.ok(postService.getShareInfo(postId));
    }
}
