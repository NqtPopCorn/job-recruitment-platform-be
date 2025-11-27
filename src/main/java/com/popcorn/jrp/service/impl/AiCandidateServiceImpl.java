package com.popcorn.jrp.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.popcorn.jrp.aicore.GeminiCvService;
import com.popcorn.jrp.domain.dto.aicore.AiCvHistoryDto;
import com.popcorn.jrp.domain.dto.aicore.AiCvParsingResponse;
import com.popcorn.jrp.domain.dto.aicore.AiSectionDto;
import com.popcorn.jrp.domain.entity.CandidateEntity;
import com.popcorn.jrp.domain.entity.CandidateSectionEntity;
import com.popcorn.jrp.domain.entity.JobEntity;
import com.popcorn.jrp.domain.entity.ResumeAIBuilderEntity;
import com.popcorn.jrp.domain.entity.ResumeAISectionEntity;
import com.popcorn.jrp.domain.mapper.ResumeAIManualMapper;
import com.popcorn.jrp.exception.NotFoundException;
import com.popcorn.jrp.repository.CandidateRepository; // Giả định bạn có repo này
import com.popcorn.jrp.repository.CandidateSectionRepository; // Giả định bạn có repo này
import com.popcorn.jrp.repository.JobRepository;
import com.popcorn.jrp.repository.ResumeAIBuilderRepository;
import com.popcorn.jrp.service.AiCandidateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AiCandidateServiceImpl implements AiCandidateService {

    private final GeminiCvService geminiCvService;
    private final CandidateRepository candidateRepository;
    private final CandidateSectionRepository candidateSectionRepository;
    private final ObjectMapper objectMapper;
    private final JobRepository jobRepository;
    private final ResumeAIBuilderRepository resumeAIBuilderRepository;
    private final ResumeAIManualMapper resumeAIManualMapper;

    @Transactional
    @Override
    public void generateCvForCandidate(Long candidateId, String rawCvText) {
        // // 1. Gọi AI để lấy dữ liệu đã cấu trúc
        // AiCvParsingResponse aiData = geminiCvService.parseCvFromText(rawCvText);
        //
        // // 2. Lấy Candidate hiện tại từ DB
        // CandidateEntity candidate = candidateRepository.findById(candidateId)
        // .orElseThrow(() -> new RuntimeException("Candidate not found"));
        //
        // // 3. Update thông tin chung (CandidateEntity)
        // candidate.setName(aiData.getFullName());
        // candidate.setDesignation(aiData.getDesignation());
        // candidate.setEmail(aiData.getEmail());
        // candidate.setPhone(aiData.getPhone());
        // candidate.setDescription(aiData.getSummary());
        //
        // if (aiData.getSkills() != null) {
        // candidate.setSkills(aiData.getSkills()); // Entity đang dùng List<String> +
        // Converter
        // }
        // if (aiData.getLanguages() != null) {
        // candidate.setLanguages(aiData.getLanguages());
        // }
        //
        // candidateRepository.save(candidate);
        //
        // // 4. Update các Section (CandidateSectionEntity)
        // // Cách tiếp cận: Xóa các section cũ để tạo lại từ đầu (tùy nghiệp vụ)
        // // Hoặc bạn có thể check trùng lặp nếu muốn giữ lại cái cũ.
        // // Ở đây tôi demo cách xóa cũ thêm mới cho sạch.
        //
        // // candidateSectionRepository.deleteAllByCandidateId(candidateId); // Cần
        // implement trong Repo
        //
        // if (aiData.getSections() != null) {
        // for (AiCvParsingResponse.AiSectionDto sectionDto : aiData.getSections()) {
        // CandidateSectionEntity section = CandidateSectionEntity.builder()
        // .candidate(candidate)
        // .category(sectionDto.getCategory()) // EXPERIENCE, EDUCATION...
        // .title(sectionDto.getTitle())
        // .organization(sectionDto.getOrganization())
        // .text(sectionDto.getDescription())
        // .startTime(parseDate(sectionDto.getStartDate()))
        // .endTime(parseDate(sectionDto.getEndDate()))
        // .build();
        //
        // candidateSectionRepository.save(section);
        // }
        // }
    }

    @Transactional
    @Override
    public AiCvParsingResponse generateOrImproveCv(Long userId, Long jobId) {
        CandidateEntity candidate = candidateRepository.findByUserId(
                userId)
                .orElseThrow(() -> new NotFoundException("Candidate with user id " + userId));

        JobEntity job = jobRepository.findById(jobId)
                .orElseThrow(() -> new NotFoundException("JobId " + jobId));

        List<CandidateSectionEntity> sections = candidateSectionRepository.findByCandidateId(candidate.getId());

        // Chuẩn bị DTO gửi cho AI
        AiCvParsingResponse currentData = new AiCvParsingResponse();
        currentData.setFullName(candidate.getName());
        currentData.setDesignation(candidate.getDesignation());
        currentData.setSummary(candidate.getDescription());
        currentData.setSkills(candidate.getSkills());
        currentData.setEmail(candidate.getEmail());
        currentData.setPhone(candidate.getPhone());
        currentData.setLanguages(candidate.getLanguages());
        currentData.setCity(candidate.getCity());

        List<AiSectionDto> sectionDtos = sections.stream().map(s -> {
            AiSectionDto dto = AiSectionDto.builder()
                    .category(s.getCategory())
                    .title(s.getTitle())
                    .organization(s
                            .getOrganization())
                    .description(Collections.singletonList(s
                            .getText()))
                    .startDate(s.getStartTime() != null ? s.getStartTime().toString()
                            : null)
                    .endDate(s.getEndTime() != null ? s.getEndTime().toString()
                            : null)
                    .build();
            return dto;
        }).toList();
        currentData.setSections(sectionDtos);

        try {
            String inputJson = objectMapper.writeValueAsString(currentData);

            // Gọi AI để cải thiện CV
            AiCvParsingResponse improvedData = geminiCvService.improveCvContent(job, inputJson);

            // Lưu vào bảng ResumeAIBuilderEntity
            ResumeAIBuilderEntity resume = ResumeAIBuilderEntity.builder()
                    .candidate(candidate)
                    .jobId(jobId)
                    .templateId(1L) // mặc định
                    .summary(improvedData.getSummary())
                    .skills(improvedData.getSkills())
                    .build();

            List<ResumeAISectionEntity> resumeSections = improvedData.getSections().stream().map(secDto -> {
                ResumeAISectionEntity s = ResumeAISectionEntity.builder()
                        .resume(resume)
                        .category(secDto.getCategory())
                        .title(secDto.getTitle())
                        .organization(secDto.getOrganization())
                        .startDate(parseDate(secDto.getStartDate()))
                        .endDate(parseDate(secDto.getEndDate()))
                        .description(secDto.getDescription())
                        .build();
                return s;
            }).toList();

            resume.setSections(resumeSections);
            resumeAIBuilderRepository.save(resume);

            // Cập nhật lại CandidateEntity
            // candidate.setDescription(improvedData.getSummary());
            // candidate.setDesignation(improvedData.getDesignation());
            // if (improvedData.getSkills() != null)
            // candidate.setSkills(improvedData.getSkills());
            // candidateRepository.save(candidate);

            return improvedData;

        } catch (Exception e) {
            throw new RuntimeException("Error processing CV: " + e.getMessage());
        }
    }

    public List<AiCvHistoryDto> getCvHistory(Long userId, Long jobId) {
        // Check candidate and job
        CandidateEntity candidate = candidateRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Candidate with user id " + userId));

        JobEntity job = jobRepository.findById(jobId)
                .orElseThrow(() -> new NotFoundException("Job with id " + jobId));

        // Get resumes
        List<ResumeAIBuilderEntity> resumes = resumeAIBuilderRepository
                .findByCandidate_UserIdAndJobIdOrderByCreatedAtDesc(userId, jobId);

        return resumes.stream()
                .map(r -> AiCvHistoryDto.builder()
                        .id(r.getId())
                        .fullName(r.getCandidate().getName())
                        .jobId(r.getJobId())
                        .summary(r.getSummary())
                        .createdAt(r.getCreatedAt())
                        .build())
                .toList();
    }

    @Override
    public AiCvParsingResponse getCvById(Long resumeAIBuilderId) {
        ResumeAIBuilderEntity resume = resumeAIBuilderRepository.findById(
                resumeAIBuilderId)
                .orElseThrow(() -> new NotFoundException("Resume not found"));

        // Map thủ công sang DTO
        return resumeAIManualMapper.toAiCvParsingResponse(resume);
    }

    @Transactional
    @Override
    public void deleteCv(Long candidateId, Long resumeId) {
        ResumeAIBuilderEntity resume = resumeAIBuilderRepository.findById(resumeId)
                .orElseThrow(() -> new NotFoundException("Resume not found"));

        if (!resume.getCandidate().getId().equals(candidateId)) {
            throw new NotFoundException("Resume does not belong to candidate");
        }

        resumeAIBuilderRepository.delete(resume);
    }

    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty() || dateStr.equalsIgnoreCase("Present"))
            return null;
        try {
            return LocalDate.parse(dateStr, DateTimeFormatter.ISO_DATE);
        } catch (Exception e) {
            return null;
        }
    }
}