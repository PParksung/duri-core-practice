package com.duri.duricore.community.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostShareResponse {

    /** 공유용 URL */
    private String shareUrl;

    /** SNS 공유용 메타 (제목 등) */
    private String title;
    private String description;
}
