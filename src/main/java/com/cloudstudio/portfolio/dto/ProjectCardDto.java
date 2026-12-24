package com.cloudstudio.portfolio.dto;

/**
 * Immutable presentation model for a single project row and its case-study drawer.
 */
public record ProjectCardDto(
        String number,
        String code,
        String statusLabel,
        String indexLabel,
        String codeAndStatus,
        String title,
        String shortDescription,
        String focus,
        String technologiesText,
        String problem,
        String solution,
        String imageUrl,
        String imageAlt,
        String drawerTitleId,
        String githubUrl,
        String demoUrl,
        boolean featured
) {

    public boolean hasLinks() {
        return githubUrl != null || demoUrl != null;
    }
}
