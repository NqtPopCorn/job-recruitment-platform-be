package com.popcorn.jrp.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.popcorn.jrp.domain.entity.ResumeAIBuilderEntity;

@Repository
public interface ResumeAIBuilderRepository extends JpaRepository<ResumeAIBuilderEntity, Long> {

    // Lấy CV mới nhất của 1 candidate cho 1 job
    Optional<ResumeAIBuilderEntity> findTopByCandidateIdAndJobIdOrderByCreatedAtDesc(Long candidateId, Long jobId);

    // Lấy tất cả CV của candidate, sắp xếp theo createdAt giảm dần
    List<ResumeAIBuilderEntity> findByCandidateIdOrderByCreatedAtDesc(Long candidateId);

    List<ResumeAIBuilderEntity> findByCandidate_UserIdAndJobIdOrderByCreatedAtDesc(Long userId, Long jobId);

}
