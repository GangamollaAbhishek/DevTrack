package com.devtrack.issue.api;

import java.util.List;
import java.util.Optional;

/** Extended Issue contract exposing findById, search, changeStatus, and assign in issue.api. */
public interface IssueOperationsContract {

    Optional<IssueDto> findById(Long id);

    List<IssueDto> search(IssueSearchCriteria criteria);

    IssueDto changeStatus(Long issueId, IssueStatus newStatus);

    IssueDto assignee(Long issueId, Long assigneeId);
}