package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

/**
 * Small, bounded view of a developer used inside other responses
 * (e.g. a project's owner) instead of the full Developer entity graph.
 */
public class DeveloperSummaryDTO {

    private Long developerId;
    private String developerName;

    public static DeveloperSummaryDTO from(Developer developer) {
        DeveloperSummaryDTO dto = new DeveloperSummaryDTO();
        dto.developerId = developer.getId();
        dto.developerName = developer.getName();
        return dto;
    }

    public Long getDeveloperId() { return developerId; }
    public String getDeveloperName() { return developerName; }
}
