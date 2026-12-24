package com.cloudstudio.portfolio.dto;

import com.cloudstudio.portfolio.model.ProjectsContent;

import java.util.List;

/**
 * Immutable presentation model for the projects page combining JSON content and database projects.
 */
public record ProjectsPageDto(
        ProjectsContent content,
        String kickerText,
        List<ProjectCardDto> projects
) {

    public boolean isEmpty() {
        return projects == null || projects.isEmpty();
    }
}
