package com.cloudstudio.portfolio.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class ProjectsContent {

    private String pageTitle;
    private String kickerLabel;
    private List<String> headingLines;
    private String intro;
    private String codePrefix;
    private String technologySeparator;
    private int focusMaxLength;
    private String imageBasePath;
    private String defaultImage;
    private List<String> fallbackImages;
    private Map<String, String> projectImages;
    private String emptyMessage;
    private Labels labels = new Labels();

    @Getter
    @Setter
    @NoArgsConstructor
    public static class Labels {
        private String focus;
        private String stack;
        private String problem;
        private String solution;
        private String inspectCaseStudy;
        private String closeCaseStudy;
        private String github;
        private String liveDemo;
        private String defaultFocus;
        private String emptyProblem;
        private String emptySolution;
        private String emptyTechnologies;
        private String defaultStatus;
        private String defaultTitle;
        private String previewAltSuffix;
    }
}
