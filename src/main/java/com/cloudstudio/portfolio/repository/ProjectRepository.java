package com.cloudstudio.portfolio.repository;

import com.cloudstudio.portfolio.entity.Project;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * Fetches all projects in deterministic display order while loading technologies in a single query.
     */
    @EntityGraph(attributePaths = "technologies")
    @Query("SELECT p FROM Project p ORDER BY p.featured DESC, p.createdAt ASC, p.id ASC")
    List<Project> findAllOrderedWithTechnologies();
}
