package com.popcorn.jrp.controller;

import com.popcorn.jrp.domain.dto.aicore.AiCvHistoryDto;
import com.popcorn.jrp.domain.dto.aicore.AiCvParsingResponse;
import com.popcorn.jrp.domain.entity.CandidateEntity;
import com.popcorn.jrp.domain.entity.ResumeAIBuilderEntity;
import com.popcorn.jrp.domain.response.ApiDataResponse;
import com.popcorn.jrp.domain.response.ApiResultsResponse;
import com.popcorn.jrp.exception.NotFoundException;
import com.popcorn.jrp.repository.CandidateRepository;
import com.popcorn.jrp.security.JwtUtil;
import com.popcorn.jrp.service.AiCandidateService;
import com.popcorn.jrp.service.impl.AiCandidateServiceImpl;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai-cv")
@RequiredArgsConstructor
public class AiCvController {

    private final AiCandidateService aiCandidateService;

    /**
     * 1. Improve CV theo Job
     * POST /api/v1/ai-cv/improve/job/{jobId}
     */
    @PostMapping("/improve/job/{jobId}")
    public ResponseEntity<?> improveCv(@PathVariable Long jobId,
            Authentication authentication) {
        try {
            Long userId = Long.valueOf(authentication.getName());
            AiCvParsingResponse cv = aiCandidateService.generateOrImproveCv(userId, jobId);
            ApiDataResponse<AiCvParsingResponse> res = ApiDataResponse.<AiCvParsingResponse>builder()
                    .statusCode(HttpStatus.CREATED.value())
                    .message("Create resume ai builder successfully")
                    .data(cv)
                    .build();
            return ResponseEntity.status(HttpStatus.CREATED.value()).body(res);
        } catch (NumberFormatException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid User ID in token");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }

    /**
     * 3. Lấy lịch sử các phiên bản CV AI
     * GET /api/v1/ai-cv/history
     */
    @GetMapping("/history")
    public ResponseEntity<?> getCvHistory(
            @RequestParam(required = false) Long jobId,
            Authentication authentication) {
        try {
            Long userId = Long.valueOf(authentication.getName());
            Long jobIdL = Long.valueOf(jobId);
            List<AiCvHistoryDto> history = aiCandidateService.getCvHistory(userId, jobIdL);

            ApiResultsResponse<AiCvHistoryDto> res = ApiResultsResponse.<AiCvHistoryDto>builder()
                    .statusCode(HttpStatus.OK.value())
                    .message("CV history fetched successfully")
                    .results(history)
                    .build();

            return ResponseEntity.ok(res);
        } catch (NumberFormatException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid User ID in token");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }

    /**
     * 4. Lấy CV theo version/resumeId
     * GET /api/v1/ai-cv/{resumeId}
     */
    @GetMapping("/{resumeId}")
    public ResponseEntity<ApiDataResponse<AiCvParsingResponse>> getCvById(
            @PathVariable Long resumeId,
            Authentication authentication) {

        AiCvParsingResponse resume = aiCandidateService.getCvById(resumeId);

        ApiDataResponse<AiCvParsingResponse> res = ApiDataResponse.<AiCvParsingResponse>builder()
                .statusCode(HttpStatus.OK.value())
                .message("Get resume successfully")
                .data(resume)
                .build();

        return ResponseEntity.ok(res);
    }

    /**
     * 5. Xóa CV AI
     * DELETE /api/v1/ai-cv/{resumeId}
     */
    @DeleteMapping("/{resumeId}")
    public ResponseEntity<?> deleteCv(@PathVariable Long resumeId, Authentication authentication) {
        try {
            Long userId = Long.valueOf(authentication.getName());
            aiCandidateService.deleteCv(userId, resumeId);
            return ResponseEntity.ok("Deleted successfully");
        } catch (NotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (NumberFormatException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid User ID in token");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
}