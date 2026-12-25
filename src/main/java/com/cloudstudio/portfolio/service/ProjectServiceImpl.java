package com.cloudstudio.portfolio.service;

import com.cloudstudio.portfolio.entity.Project;
import com.cloudstudio.portfolio.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Project> getAllProjects() {
        return projectRepository.findAllOrderedWithTechnologies();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Project> getFeaturedProjects() {
        return projectRepository.findTop3ByFeaturedTrueOrderByCreatedAtDescIdDesc();
    }
}
