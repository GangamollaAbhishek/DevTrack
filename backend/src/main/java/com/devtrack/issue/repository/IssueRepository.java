package com.devtrack.issue.repository;

import com.devtrack.issue.entity.Issue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {
    Optional<Issue> findByIssueKey(String issueKey);
    List<Issue> findByProjectId(Long projectId);
    List<Issue> findByProjectIdAndStatusId(Long projectId, Long statusId);
    List<Issue> findByAssigneeId(Long assigneeId);

    @Query("SELECT COALESCE(MAX(i.issueNumber), 0) FROM Issue i WHERE i.project.id = :projectId")
    Integer findMaxIssueNumberByProjectId(@Param("projectId") Long projectId);
}