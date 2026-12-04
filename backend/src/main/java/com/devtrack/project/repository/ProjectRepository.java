package com.devtrack.project.repository;

import com.devtrack.project.api.ProjectStatus;
import com.devtrack.project.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findByProjectKeyIgnoreCase(String projectKey);

    boolean existsByProjectKeyIgnoreCase(String projectKey);

    boolean existsByProjectKeyIgnoreCaseAndIdNot(String projectKey, Long id);

    List<Project> findByLeadUserId(Long leadUserId);

    List<Project> findByOrganizationId(Long organizationId);

    @Query("""
            SELECT p FROM Project p
            WHERE (:status IS NULL OR p.status = :status)
              AND (:query IS NULL OR :query = ''
                   OR LOWER(p.projectKey) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(COALESCE(p.description, '')) LIKE LOWER(CONCAT('%', :query, '%')))
            """)
    Page<Project> search(@Param("query") String query,
                         @Param("status") ProjectStatus status,
                         Pageable pageable);
}