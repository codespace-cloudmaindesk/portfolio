package com.cloudstudio.portfolio.controller;

import com.cloudstudio.portfolio.dto.ProjectsPageDto;
import com.cloudstudio.portfolio.entity.Project;
import com.cloudstudio.portfolio.mapper.ProjectViewMapper;
import com.cloudstudio.portfolio.model.ProjectsContent;
import com.cloudstudio.portfolio.service.ProjectContentService;
import com.cloudstudio.portfolio.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class ProjectController {

    private final ProjectService projectService;
    private final ProjectContentService projectContentService;
    private final ProjectViewMapper projectViewMapper;

    public ProjectController(
            ProjectService projectService,
            ProjectContentService projectContentService,
            ProjectViewMapper projectViewMapper
    ) {
        this.projectService = projectService;
        this.projectContentService = projectContentService;
        this.projectViewMapper = projectViewMapper;
    }

    @GetMapping("/projects")
    public String viewProjects(Model model) {
        List<Project> projects = projectService.getAllProjects();
        ProjectsContent content = projectContentService.getProjectsContent();
        ProjectsPageDto projectsPage = projectViewMapper.toPageDto(projects, content);
        model.addAttribute("projectsPage", projectsPage);
        return "projects";
    }
}
