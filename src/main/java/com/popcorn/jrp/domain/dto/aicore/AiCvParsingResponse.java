package com.popcorn.jrp.domain.dto.aicore;

import lombok.Data;
import java.util.List;

@Data
public class AiCvParsingResponse {
    private String fullName;
    private String designation;
    private String email;
    private String phone;
    private String summary;
    private List<String> skills;
    private List<String> languages;
    private String city;

    private List<AiSectionDto> sections;
}
