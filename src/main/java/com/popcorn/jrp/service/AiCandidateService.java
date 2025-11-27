package com.popcorn.jrp.service;

import java.util.List;

import com.popcorn.jrp.domain.dto.aicore.AiCvHistoryDto;
import com.popcorn.jrp.domain.dto.aicore.AiCvParsingResponse;

public interface AiCandidateService {
    void generateCvForCandidate(Long candidateId, String rawCvText);

    AiCvParsingResponse generateOrImproveCv(Long candidateId, Long jobId);

    // Lấy lịch sử CV của candidate
    List<AiCvHistoryDto> getCvHistory(Long userId, Long jobId);

    // Lấy CV theo resumeId, kiểm tra quyền sở hữu
    AiCvParsingResponse getCvById(Long resumeAIBuilderId);

    // Xóa CV theo resumeId, kiểm tra quyền sở hữu
    void deleteCv(Long candidateId, Long resumeId);
}
