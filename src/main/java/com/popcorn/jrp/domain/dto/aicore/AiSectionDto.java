package com.popcorn.jrp.domain.dto.aicore;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiSectionDto {
    private String category; // EXPERIENCE, EDUCATION, PROJECT, SKILL
    private String title;
    private String organization;
    private String startDate;
    private String endDate;
    private List<String> description;
}
