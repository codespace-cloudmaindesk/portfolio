package com.cloudstudio.portfolio.service;

import com.cloudstudio.portfolio.content.JsonContentLoader;
import com.cloudstudio.portfolio.model.ProjectsContent;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectContentServiceImplTest {

    private final ProjectContentService service =
            new ProjectContentServiceImpl(new JsonContentLoader(JsonMapper.builder().build()));

    @Test
    void loadsProjectsJsonContentWithoutMissingFields() {
        ProjectsContent content = service.getProjectsContent();

        assertThat(content.getPageTitle()).isNotBlank();
        assertThat(content.getKickerLabel()).isNotBlank();
        assertThat(content.getHeadingLines()).isNotEmpty();
        assertThat(content.getIntro()).isNotBlank();
        assertThat(content.getCodePrefix()).isNotBlank();
        assertThat(content.getTechnologySeparator()).isNotEmpty();
        assertThat(content.getFocusMaxLength()).isPositive();
        assertThat(content.getImageBasePath()).startsWith("/");
        assertThat(content.getDefaultImage()).isNotBlank();
        assertThat(content.getFallbackImages()).isNotEmpty();
        assertThat(content.getEmptyMessage()).isNotBlank();

        ProjectsContent.Labels labels = content.getLabels();
        assertThat(labels).isNotNull();
        assertThat(labels.getFocus()).isNotBlank();
        assertThat(labels.getStack()).isNotBlank();
        assertThat(labels.getProblem()).isNotBlank();
        assertThat(labels.getSolution()).isNotBlank();
        assertThat(labels.getInspectCaseStudy()).isNotBlank();
        assertThat(labels.getCloseCaseStudy()).isNotBlank();
        assertThat(labels.getGithub()).isNotBlank();
        assertThat(labels.getLiveDemo()).isNotBlank();
    }
}
