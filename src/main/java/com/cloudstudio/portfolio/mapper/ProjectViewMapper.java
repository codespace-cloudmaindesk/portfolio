package com.cloudstudio.portfolio.mapper;

import com.cloudstudio.portfolio.dto.ProjectCardDto;
import com.cloudstudio.portfolio.dto.ProjectsPageDto;
import com.cloudstudio.portfolio.entity.Project;
import com.cloudstudio.portfolio.model.ProjectsContent;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Maps database {@link Project} entities and JSON {@link ProjectsContent} into view DTOs.
 */
@Component
public class ProjectViewMapper {

    private static final String ELLIPSIS = "...";
    private static final String SEPARATOR_DEFAULT = " · ";

    public ProjectsPageDto toPageDto(List<Project> projects, ProjectsContent content) {
        ProjectsContent safeContent = content != null ? content : new ProjectsContent();
        List<Project> safeProjects = projects != null ? projects : List.of();

        List<ProjectCardDto> cards = new ArrayList<>(safeProjects.size());
        for (int i = 0; i < safeProjects.size(); i++) {
            Project project = safeProjects.get(i);
            if (project != null) {
                cards.add(toCardDto(project, i, cards.size() + 1, safeContent));
            }
        }

        String kickerText = buildKickerText(cards.size(), safeContent.getKickerLabel());
        return new ProjectsPageDto(safeContent, kickerText, List.copyOf(cards));
    }

    private ProjectCardDto toCardDto(Project project, int index, int position, ProjectsContent content) {
        ProjectsContent.Labels labels = content.getLabels() != null
                ? content.getLabels()
                : new ProjectsContent.Labels();

        String number = formatIndex(position);
        String prefix = trimToEmpty(content.getCodePrefix());
        String code = prefix.isEmpty() ? number : prefix + "-" + number;

        String statusLabel = project.getStatus() != null
                ? project.getStatus().getDisplayName()
                : trimToEmpty(labels.getDefaultStatus());

        String indexLabel = statusLabel.isEmpty() ? number : number + ". " + statusLabel;
        String codeAndStatus = statusLabel.isEmpty() ? code : code + SEPARATOR_DEFAULT + statusLabel;
        String title = firstNonBlank(project.getTitle(), trimToEmpty(labels.getDefaultTitle()));
        String shortDescription = trimToEmpty(project.getShortDescription());

        String focus = abbreviate(
                project.getProblem(),
                content.getFocusMaxLength(),
                trimToEmpty(labels.getDefaultFocus())
        );
        String technologiesText = joinTechnologies(
                project.getTechnologies(),
                content.getTechnologySeparator(),
                trimToEmpty(labels.getEmptyTechnologies())
        );

        String problem = firstNonBlank(project.getProblem(), trimToEmpty(labels.getEmptyProblem()));
        String solution = firstNonBlank(project.getSolution(), trimToEmpty(labels.getEmptySolution()));
        String imageUrl = resolveImageUrl(project, title, index, content);

        String altSuffix = trimToEmpty(labels.getPreviewAltSuffix());
        String imageAlt = altSuffix.isEmpty() ? title : title + " " + altSuffix;

        return new ProjectCardDto(
                number,
                code,
                statusLabel,
                indexLabel,
                codeAndStatus,
                title,
                shortDescription,
                focus,
                technologiesText,
                problem,
                solution,
                imageUrl,
                imageAlt,
                "case-title-" + position,
                sanitizeUrl(project.getGithubUrl()),
                sanitizeUrl(project.getDemoUrl()),
                project.isFeatured()
        );
    }

    private String buildKickerText(int count, String kickerLabel) {
        String label = trimToEmpty(kickerLabel);
        String range;
        if (count == 0) {
            range = "00";
        } else if (count == 1) {
            range = "01";
        } else {
            range = "01 \u2014 " + formatIndex(count);
        }
        return label.isEmpty() ? range : range + " " + label;
    }

    private String formatIndex(int value) {
        return String.format(Locale.ROOT, "%02d", value);
    }

    private String joinTechnologies(List<String> technologies, String separator, String emptyFallback) {
        if (technologies == null || technologies.isEmpty()) {
            return emptyFallback;
        }
        String effectiveSeparator = separator != null && !separator.isEmpty() ? separator : SEPARATOR_DEFAULT;
        List<String> cleaned = technologies.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        return cleaned.isEmpty() ? emptyFallback : String.join(effectiveSeparator, cleaned);
    }

    private String abbreviate(String text, int maxLength, String fallback) {
        String cleaned = trimToEmpty(text);
        if (cleaned.isEmpty()) {
            return fallback;
        }
        if (maxLength <= 0 || cleaned.length() <= maxLength) {
            return cleaned;
        }
        if (maxLength <= ELLIPSIS.length()) {
            return cleaned.substring(0, maxLength);
        }
        return cleaned.substring(0, maxLength - ELLIPSIS.length()).trim() + ELLIPSIS;
    }

    private String resolveImageUrl(Project project, String resolvedTitle, int index, ProjectsContent content) {
        String candidate = trimToNull(project.getImageUrl());
        if (candidate == null) {
            candidate = findMappedImage(resolvedTitle, content.getProjectImages());
        }
        if (candidate == null) {
            candidate = findFallbackImageByIndex(index, content.getFallbackImages());
        }
        if (candidate == null) {
            candidate = trimToNull(content.getDefaultImage());
        }
        if (candidate == null) {
            return "";
        }
        return normalizeImagePath(candidate, content.getImageBasePath());
    }

    private String findMappedImage(String title, Map<String, String> projectImages) {
        if (projectImages == null || projectImages.isEmpty() || title.isEmpty()) {
            return null;
        }
        String direct = trimToNull(projectImages.get(title));
        if (direct != null) {
            return direct;
        }
        for (Map.Entry<String, String> entry : projectImages.entrySet()) {
            if (entry.getKey() != null && entry.getKey().trim().equalsIgnoreCase(title)) {
                return trimToNull(entry.getValue());
            }
        }
        return null;
    }

    private String findFallbackImageByIndex(int index, List<String> fallbackImages) {
        if (fallbackImages == null || index < 0 || index >= fallbackImages.size()) {
            return null;
        }
        return trimToNull(fallbackImages.get(index));
    }

    private String normalizeImagePath(String image, String basePath) {
        if (image.startsWith("/") || isHttpUrl(image)) {
            return image;
        }
        String base = trimToEmpty(basePath);
        if (base.isEmpty()) {
            return "/" + image;
        }
        return base.endsWith("/") ? base + image : base + "/" + image;
    }

    private String sanitizeUrl(String rawUrl) {
        String trimmed = trimToNull(rawUrl);
        if (trimmed == null) {
            return null;
        }
        if (trimmed.startsWith("/") || isHttpUrl(trimmed)) {
            return trimmed;
        }
        return null;
    }

    private boolean isHttpUrl(String value) {
        String lower = value.toLowerCase(Locale.ROOT);
        return lower.startsWith("https://") || lower.startsWith("http://");
    }

    private String firstNonBlank(String primary, String fallback) {
        String cleaned = trimToNull(primary);
        return cleaned != null ? cleaned : fallback;
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
