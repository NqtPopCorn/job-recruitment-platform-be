package com.popcorn.jrp.service.impl;

import com.popcorn.jrp.domain.entity.CandidateEntity;
import com.popcorn.jrp.domain.mapper.CandidateMapper;
import com.popcorn.jrp.domain.request.candidate.CandidateSearchRequest;
import com.popcorn.jrp.domain.request.candidate.UpdateCandidateDto;
import com.popcorn.jrp.domain.response.ApiPageResponse;
import com.popcorn.jrp.domain.response.candidate.*;
import com.popcorn.jrp.exception.BadRequestException;
import com.popcorn.jrp.exception.NotFoundException;
import com.popcorn.jrp.repository.CandidateRepository;
import com.popcorn.jrp.repository.spec.CandidateSpecification;
import com.popcorn.jrp.service.CandidateService;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Service
@Transactional
public class CandidateServiceV1 implements CandidateService {

    CandidateRepository candidateRepository;
    @Qualifier("candidateMapperImpl")
    CandidateMapper mapper;
    CandidateSpecification candidateSpecification;

    @Override
    public ApiPageResponse<CandidateResponse> getCandidates(CandidateSearchRequest request, Pageable pageable) {
        Specification<CandidateEntity> spec = candidateSpecification.getPublicSpecification(request);
        try {
            var page = candidateRepository.findAll(spec, pageable);
            return mapper.toApiPageResponse(page.map(mapper::toResponse));
        } catch (Exception e) {
            throw new BadRequestException("Page request error: " + e.getMessage());
        }
    }

    @Override
    public CandidateDetailsResponse getCandidateById(Long id) {
        CandidateEntity found = candidateRepository.findByIdAndStatusTrueAndIsDeletedFalse(id)
                .orElseThrow(() -> new NotFoundException("Candidate"));
        return mapper.toDetailsResponse(found);
    }

    @Override
    public CandidateDetailsResponse getCandidateByUserId(Long userId) {
        CandidateEntity found = candidateRepository.findByUserIdAndIsDeletedFalse(userId)
                .orElseThrow(() -> new NotFoundException("Candidate"));
        return mapper.toDetailsResponse(found);
    }

    @Override
    public CandidateDetailsResponse updateCandidate(Long id, UpdateCandidateDto dto) {
        CandidateEntity candidateEntity = candidateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Candidate"));
        mapper.updateEntity(candidateEntity, dto);
        candidateRepository.save(candidateEntity);
        return mapper.toDetailsResponse(candidateEntity);
    }

    @Override
    public SoftDeleteCandidateResponse softDeleteCandidate(Long id) {
        CandidateEntity candidateEntity = candidateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Candidate"));
        candidateEntity.setStatus(false);
        candidateEntity.setIsDeleted(true);
        candidateRepository.save(candidateEntity);
        var res = mapper.toSoftDeleteResponse(candidateEntity);
        res.setDeletedAt(LocalDateTime.now());
        return res;
    }

    @Override
    public void deleteCandidate(Long id) {
        CandidateEntity candidateEntity = candidateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Candidate"));
        candidateRepository.delete(candidateEntity);
    }

    @Override
    @Cacheable("industryList")
    // @CacheEvict(cacheNames = "industryList") //delete cache
    public List<String> getIndustryList() {
        return candidateRepository.findAll().stream()
                .map(CandidateEntity::getIndustry)
                .distinct()
                .toList();
    }

    @Override
    @Cacheable("skillList") // just for demo, cache without TTL
    public List<String> getSkillList() {
        return candidateRepository.findAll().stream()
                .flatMap(c -> c.getSkills().stream())
                .distinct()
                .toList();
    }

    @Override
    public Page<CandidateForChat> getCandidatesForChat(String search, Pageable pageable) {
        Specification<CandidateEntity> spec = candidateSpecification.getForChatSpecification(search);
        Page<CandidateEntity> pageEntity = candidateRepository.findAll(spec, pageable);
        Page<CandidateForChat> pageForChat = pageEntity.map(mapper::toForChat);
        return pageForChat;
    }

    @Override
    public CandidateDashboardStatsResponse getDashboardStats(Long candidateId) {
        candidateRepository.findById(candidateId)
                .orElseThrow(() -> new NotFoundException("Candidate not found"));

        Long appliedJobs = candidateRepository.countAppliedJobsByCandidateId(candidateId);
        Long jobAlerts = candidateRepository.countJobAlertsByCandidateId(candidateId);
        Long messages = candidateRepository.countUnreadMessagesByCandidateId(candidateId);
        Long shortlist = candidateRepository.countShortlistedJobsByCandidateId(candidateId);

        return CandidateDashboardStatsResponse.builder()
                .appliedJobs(appliedJobs != null ? appliedJobs : 0L)
                .jobAlerts(jobAlerts != null ? jobAlerts : 0L)
                .messages(messages != null ? messages : 0L)
                .shortlist(shortlist != null ? shortlist : 0L)
                .build();
    }
}