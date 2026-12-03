package com.devtrack.sprint.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class SprintIssueId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "sprint_id", nullable = false)
    private Long sprintId;

    @Column(name = "issue_id", nullable = false)
    private Long issueId;
}