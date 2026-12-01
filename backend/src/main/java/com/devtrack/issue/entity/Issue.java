package com.devtrack.issue.entity;

import com.devtrack.project.entity.Project;
import com.devtrack.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(
    name = "issues",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_issues_project_number", columnNames = {"project_id", "issue_number"}),
        @UniqueConstraint(name = "uk_issues_issue_key", columnNames = {"issue_key"})
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Issue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false, foreignKey = @ForeignKey(name = "fk_issue_project"))
    private Project project;

    @Column(name = "issue_number", nullable = false)
    private Integer issueNumber;

    /** Format: <PROJECT_KEY>-<ISSUE_NUMBER> (e.g., DEV-1) */
    @Column(name = "issue_key", nullable = false, unique = true, length = 32)
    private String issueKey;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "issue_type_id", nullable = false)
    private Long issueTypeId;

    @Column(name = "status_id", nullable = false)
    private Long statusId;

    @Column(name = "priority_id", nullable = false)
    private Long priorityId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_id", nullable = false, foreignKey = @ForeignKey(name = "fk_issue_reporter_user"))
    private User reporter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id", foreignKey = @ForeignKey(name = "fk_issue_assignee_user"))
    private User assignee;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}