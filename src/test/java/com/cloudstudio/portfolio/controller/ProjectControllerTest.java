package com.cloudstudio.portfolio.controller;

import com.cloudstudio.portfolio.content.JsonContentLoader;
import com.cloudstudio.portfolio.entity.Project;
import com.cloudstudio.portfolio.entity.ProjectStatus;
import com.cloudstudio.portfolio.mapper.ProjectViewMapper;
import com.cloudstudio.portfolio.service.ProjectContentServiceImpl;
import com.cloudstudio.portfolio.service.ProjectService;
import com.cloudstudio.portfolio.service.SocialLinkService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(ProjectController.class)
@Import({ProjectViewMapper.class, ProjectContentServiceImpl.class, JsonContentLoader.class})
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private SocialLinkService socialLinkService;

    @Test
    void rendersProjectsFromDatabaseAndJsonContent() throws Exception {
        Project project = new Project();
        project.setTitle("Cloud ETL Pipeline");
        project.setShortDescription("Automated ingestion pipeline.");
        project.setProblem("Manual CSV exports delayed daily reporting.");
        project.setSolution("Built an idempotent Python and SQL ingestion job.");
        project.setTechnologies(List.of("Python", "PostgreSQL"));
        project.setStatus(ProjectStatus.COMPLETED);
        project.setImageUrl("etl-pipeline.png");
        project.setGithubUrl("https://github.com/example/etl");

        when(projectService.getAllProjects()).thenReturn(List.of(project));
        when(socialLinkService.getAllSocialLinks()).thenReturn(List.of());

        mockMvc.perform(get("/projects"))
                .andExpect(status().isOk())
                .andExpect(view().name("projects"))
                .andExpect(model().attributeExists("projectsPage"))
                .andExpect(content().string(containsString("01 Featured Projects")))
                .andExpect(content().string(containsString("Cloud ETL Pipeline")))
                .andExpect(content().string(containsString("PRJ-01 · Completed")))
                .andExpect(content().string(containsString("/images/projects/etl-pipeline.png")))
                .andExpect(content().string(containsString("https://github.com/example/etl")));
    }

    @Test
    void rendersEmptyStateWhenDatabaseHasNoProjects() throws Exception {
        when(projectService.getAllProjects()).thenReturn(List.of());
        when(socialLinkService.getAllSocialLinks()).thenReturn(List.of());

        mockMvc.perform(get("/projects"))
                .andExpect(status().isOk())
                .andExpect(view().name("projects"))
                .andExpect(content().string(containsString("00 Featured Projects")))
                .andExpect(content().string(containsString("No projects are currently available.")));
    }
}
