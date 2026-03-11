package com.duri.duricore.community.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostListItemResponse {

    private Long postId;
    private Long userId;
    private String authorUsername;
    private String title;
    private Integer viewCount;
    private Integer likeCount;
    private LocalDateTime createdAt;
}
