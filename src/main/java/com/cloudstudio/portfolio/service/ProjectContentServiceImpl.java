package com.cloudstudio.portfolio.service;

import com.cloudstudio.portfolio.content.JsonContentLoader;
import com.cloudstudio.portfolio.model.ProjectsContent;
import org.springframework.stereotype.Service;

@Service
public class ProjectContentServiceImpl implements ProjectContentService {

    private static final String PROJECTS_CONTENT_FILE = "projects.json";

    private final JsonContentLoader contentLoader;

    public ProjectContentServiceImpl(JsonContentLoader contentLoader) {
        this.contentLoader = contentLoader;
    }

    @Override
    public ProjectsContent getProjectsContent() {
        return contentLoader.load(PROJECTS_CONTENT_FILE, ProjectsContent.class);
    }
}
