package com.duri.duricore.community.controller;

import com.duri.duricore.community.dto.LikeResponse;
import com.duri.duricore.community.entity.LikeTargetType;
import com.duri.duricore.community.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/community/likes")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    @PostMapping
    public ResponseEntity<LikeResponse> add(
            @RequestParam Long userId,
            @RequestParam LikeTargetType targetType,
            @RequestParam Long targetId) {
        return ResponseEntity.ok(likeService.add(userId, targetType, targetId));
    }

    @DeleteMapping
    public ResponseEntity<LikeResponse> remove(
            @RequestParam Long userId,
            @RequestParam LikeTargetType targetType,
            @RequestParam Long targetId) {
        return ResponseEntity.ok(likeService.remove(userId, targetType, targetId));
    }

    @GetMapping
    public ResponseEntity<LikeResponse> get(
            @RequestParam(required = false) Long userId,
            @RequestParam LikeTargetType targetType,
            @RequestParam Long targetId) {
        return ResponseEntity.ok(likeService.get(userId, targetType, targetId));
    }
}
