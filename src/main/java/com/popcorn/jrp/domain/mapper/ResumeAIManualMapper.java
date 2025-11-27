package com.popcorn.jrp.domain.mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.popcorn.jrp.domain.dto.aicore.AiCvParsingResponse;
import com.popcorn.jrp.domain.dto.aicore.AiSectionDto;
import com.popcorn.jrp.domain.entity.ResumeAIBuilderEntity;
import com.popcorn.jrp.domain.entity.ResumeAISectionEntity;

@Service
public class ResumeAIManualMapper {

    /**
     * Map một ResumeAIBuilderEntity sang AiCvParsingResponse
     */
    public AiCvParsingResponse toAiCvParsingResponse(ResumeAIBuilderEntity resume) {
        if (resume == null)
            return null;

        AiCvParsingResponse dto = new AiCvParsingResponse();

        // Candidate info
        if (resume.getCandidate() != null) {
            dto.setFullName(resume.getCandidate().getName());
            dto.setDesignation(resume.getCandidate().getDesignation());
            dto.setEmail(resume.getCandidate().getEmail());
            dto.setPhone(resume.getCandidate().getPhone());
            dto.setLanguages(resume.getCandidate().getLanguages());
            dto.setCity(resume.getCandidate().getCity());
        }

        // CV info
        dto.setSummary(resume.getSummary());
        dto.setSkills(resume.getSkills());

        // Sections
        if (resume.getSections() != null) {
            List<AiSectionDto> sections = resume.getSections().stream()
                    .map(this::toAiSectionDto)
                    .collect(Collectors.toList());
            dto.setSections(sections);
        } else {
            dto.setSections(new ArrayList<>());
        }

        return dto;
    }

    /**
     * Map một ResumeAISectionEntity sang AiSectionDto
     */
    public AiSectionDto toAiSectionDto(ResumeAISectionEntity section) {
        if (section == null)
            return null;

        AiSectionDto dto = new AiSectionDto();
        dto.setCategory(section.getCategory());
        dto.setTitle(section.getTitle());
        dto.setOrganization(section.getOrganization());
        dto.setStartDate(section.getStartDate() != null ? section.getStartDate().toString() : null);
        dto.setEndDate(section.getEndDate() != null ? section.getEndDate().toString() : null);
        dto.setDescription(section.getDescription() != null ? section.getDescription() : new ArrayList<>());

        return dto;
    }

    /**
     * Map danh sách ResumeAIBuilderEntity sang danh sách AiCvParsingResponse
     * Useful for CV history
     */
    public List<AiCvParsingResponse> toAiCvParsingResponseList(List<ResumeAIBuilderEntity> resumes) {
        if (resumes == null)
            return new ArrayList<>();
        return resumes.stream()
                .map(this::toAiCvParsingResponse)
                .collect(Collectors.toList());
    }
}
