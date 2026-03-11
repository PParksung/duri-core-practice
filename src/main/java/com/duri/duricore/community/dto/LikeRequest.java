package com.duri.duricore.community.dto;

import com.duri.duricore.community.entity.LikeTargetType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LikeRequest {

    private Long userId;
    private LikeTargetType targetType;
    private Long targetId;
}
