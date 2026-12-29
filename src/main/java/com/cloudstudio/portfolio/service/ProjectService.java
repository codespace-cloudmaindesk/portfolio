package com.cloudstudio.portfolio.service;

import com.cloudstudio.portfolio.entity.Project;
import java.util.List;

public interface ProjectService{
    List<Project> getAllProjects();
    List<Project> getFeaturedProjects();
}


