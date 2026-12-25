package com.cloudstudio.portfolio.mapper;

import com.cloudstudio.portfolio.dto.ProjectCardDto;
import com.cloudstudio.portfolio.dto.ProjectsPageDto;
import com.cloudstudio.portfolio.entity.Project;
import com.cloudstudio.portfolio.entity.ProjectStatus;
import com.cloudstudio.portfolio.model.ProjectsContent;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectViewMapperTest {

    private final ProjectViewMapper mapper = new ProjectViewMapper();

    @Test
    void mapsDatabaseProjectsWithJsonContentAndFallbackImages() {
        ProjectsContent content = buildContent();

        Project first = new Project();
        first.setTitle("Executive Sales Analytics");
        first.setShortDescription("Interactive revenue dashboard.");
        first.setProblem("Finance teams lacked timely visibility into regional sales performance across branches.");
        first.setSolution("Built a semantic Power BI model fed by automated SQL views.");
        first.setTechnologies(List.of("Power BI", "SQL", "DAX"));
        first.setStatus(ProjectStatus.COMPLETED);
        first.setGithubUrl("https://github.com/example/sales");
        first.setDemoUrl("https://demo.example.com/sales");
        first.setFeatured(true);

        Project second = new Project();
        second.setTitle("Demand Forecasting");
        second.setShortDescription("Time-series demand model.");
        second.setProblem("High stockout rates.");
        second.setSolution("Python forecasting pipeline.");
        second.setTechnologies(List.of("Python", "Pandas"));
        second.setStatus(ProjectStatus.IN_PROGRESS);

        ProjectsPageDto page = mapper.toPageDto(List.of(first, second), content);

        assertThat(page.isEmpty()).isFalse();
        assertThat(page.kickerText()).isEqualTo("01 \u2014 02 Featured Projects");
        assertThat(page.projects()).hasSize(2);

        ProjectCardDto card1 = page.projects().get(0);
        assertThat(card1.code()).isEqualTo("PRJ-01");
        assertThat(card1.indexLabel()).isEqualTo("01. Completed");
        assertThat(card1.codeAndStatus()).isEqualTo("PRJ-01 · Completed");
        assertThat(card1.technologiesText()).isEqualTo("Power BI · SQL · DAX");
        assertThat(card1.imageUrl()).isEqualTo("/images/projects/sales-dashboard.png");
        assertThat(card1.focus()).hasSizeLessThanOrEqualTo(48).endsWith("...");
        assertThat(card1.hasLinks()).isTrue();

        ProjectCardDto card2 = page.projects().get(1);
        assertThat(card2.code()).isEqualTo("PRJ-02");
        assertThat(card2.imageUrl()).isEqualTo("/images/projects/forecasting-model.png");
        assertThat(card2.focus()).isEqualTo("High stockout rates.");
        assertThat(card2.hasLinks()).isFalse();
    }

    @Test
    void handlesEmptyProjectListNullFieldsAndUnsafeUrls() {
        ProjectsContent content = buildContent();

        ProjectsPageDto emptyPage = mapper.toPageDto(List.of(), content);
        assertThat(emptyPage.isEmpty()).isTrue();
        assertThat(emptyPage.kickerText()).isEqualTo("00 Featured Projects");

        Project sparse = new Project();
        sparse.setTitle("   ");
        sparse.setGithubUrl("javascript:alert(1)");
        sparse.setDemoUrl("   ");

        ProjectsPageDto singlePage = mapper.toPageDto(List.of(sparse), content);
        assertThat(singlePage.kickerText()).isEqualTo("01 Featured Projects");

        ProjectCardDto card = singlePage.projects().get(0);
        assertThat(card.title()).isEqualTo("Untitled Project");
        assertThat(card.statusLabel()).isEqualTo("In Progress");
        assertThat(card.focus()).isEqualTo("Business solution");
        assertThat(card.technologiesText()).isEqualTo("Not specified");
        assertThat(card.problem()).isEqualTo("No problem statement is available.");
        assertThat(card.solution()).isEqualTo("No solution statement is available.");
        assertThat(card.imageUrl()).isEqualTo("/images/projects/sales-dashboard.png");
        assertThat(card.githubUrl()).isNull();
        assertThat(card.demoUrl()).isNull();
        assertThat(card.hasLinks()).isFalse();
    }

    @Test
    void resolvesMappedImageByTitleOrCodeFromJsonContent() {
        ProjectsContent content = buildContent();
        content.setProjectImages(Map.of(
                "ETL Pipeline", "https://cdn.example.com/etl.png",
                "PRJ-02", "custom-code-image.png"
        ));

        Project first = new Project();
        first.setTitle("etl pipeline");

        Project second = new Project();
        second.setTitle("Unmapped Title");

        ProjectsPageDto page = mapper.toPageDto(List.of(first, second), content);
        assertThat(page.projects().get(0).imageUrl()).isEqualTo("https://cdn.example.com/etl.png");
        assertThat(page.projects().get(1).imageUrl()).isEqualTo("/images/projects/custom-code-image.png");
    }

    private ProjectsContent buildContent() {
        ProjectsContent content = new ProjectsContent();
        content.setPageTitle("Projects | Portfolio");
        content.setKickerLabel("Featured Projects");
        content.setHeadingLines(List.of("Production systems", "& case studies"));
        content.setIntro("Intro copy");
        content.setCodePrefix("PRJ");
        content.setTechnologySeparator(" · ");
        content.setFocusMaxLength(48);
        content.setImageBasePath("/images/projects/");
        content.setDefaultImage("sales-dashboard.png");
        content.setFallbackImages(List.of("sales-dashboard.png", "forecasting-model.png"));
        content.setEmptyMessage("No projects yet.");

        ProjectsContent.Labels labels = new ProjectsContent.Labels();
        labels.setFocus("Focus");
        labels.setStack("Stack");
        labels.setProblem("Problem");
        labels.setSolution("Solution");
        labels.setInspectCaseStudy("Inspect case study");
        labels.setCloseCaseStudy("Close case study");
        labels.setGithub("GitHub");
        labels.setLiveDemo("Live Demo");
        labels.setDefaultFocus("Business solution");
        labels.setEmptyProblem("No problem statement is available.");
        labels.setEmptySolution("No solution statement is available.");
        labels.setEmptyTechnologies("Not specified");
        labels.setDefaultStatus("In Progress");
        labels.setDefaultTitle("Untitled Project");
        labels.setPreviewAltSuffix("project preview");
        content.setLabels(labels);
        return content;
    }
}
