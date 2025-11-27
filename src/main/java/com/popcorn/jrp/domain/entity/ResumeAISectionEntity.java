package com.popcorn.jrp.domain.entity;

import java.time.LocalDate;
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
@Table(name = "resume_ai_section")
@Getter
@Setter
public class ResumeAISectionEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false)
    private ResumeAIBuilderEntity resume;

    private String category; // EXPERIENCE, EDUCATION, PROJECT, SKILL
    private String title;
    private String organization;
    private LocalDate startDate;
    private LocalDate endDate;

    @Convert(converter = JsonListStringConverter.class)
    @Column(columnDefinition = "JSON")
    private List<String> description;
}
