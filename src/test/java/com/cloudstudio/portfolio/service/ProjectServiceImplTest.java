package com.cloudstudio.portfolio.service;

import com.cloudstudio.portfolio.entity.Project;
import com.cloudstudio.portfolio.repository.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectServiceImpl projectService;

    @Test
    void getAllProjectsDelegatesToOrderedRepositoryQuery() {
        Project project = new Project();
        project.setTitle("Sales Dashboard");
        when(projectRepository.findAllOrderedWithTechnologies()).thenReturn(List.of(project));

        List<Project> result = projectService.getAllProjects();

        assertThat(result).containsExactly(project);
        verify(projectRepository).findAllOrderedWithTechnologies();
    }
}
