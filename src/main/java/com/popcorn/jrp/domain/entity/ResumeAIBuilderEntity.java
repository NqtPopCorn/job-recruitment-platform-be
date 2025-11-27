package com.popcorn.jrp.domain.entity;

import java.util.ArrayList;
import java.util.List;

import com.popcorn.jrp.helper.JsonListStringConverter;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "resume_ai_builder")
@Getter
@Setter
public class ResumeAIBuilderEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private CandidateEntity candidate;

    @Column(nullable = false)
    private Long jobId;

    @Column(nullable = false)
    private Long templateId = 1L; // mặc định templateId = 1

    @Column(columnDefinition = "TEXT")
    private String summary; // Summary tổng hợp

    @Convert(converter = JsonListStringConverter.class)
    @Column(columnDefinition = "JSON")
    private List<String> skills;

    @Column(columnDefinition = "JSON")
    private String additionalInfo; // JSON lưu thông tin khác nếu cần

    @OneToMany(mappedBy = "resume", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ResumeAISectionEntity> sections = new ArrayList<>();
}
