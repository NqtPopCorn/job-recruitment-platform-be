package com.popcorn.jrp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.popcorn.jrp.domain.entity.ResumeAISectionEntity;

@Repository
public interface ResumeAISectionRepository extends JpaRepository<ResumeAISectionEntity, Long> {
}
