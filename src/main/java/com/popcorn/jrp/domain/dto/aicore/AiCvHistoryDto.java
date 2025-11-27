package com.popcorn.jrp.domain.dto.aicore;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiCvHistoryDto {
    private Long id;
    private String fullName;
    private Long jobId;
    private String summary;
    private LocalDateTime createdAt;
}