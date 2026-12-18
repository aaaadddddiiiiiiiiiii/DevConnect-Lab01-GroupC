package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response body for a single developer (also used as each item of list responses).
 * Skills are flattened to names, and projects are not embedded,
 * so there is no Developer -> Project -> Developer recursion.
 */
public class DeveloperResponseDTO {

    private Long developerId;
    private String developerName;
    private String developerEmail;
    private String developerPhoneNumber;
    private String bio;
    private String city;
    private List<String> skills;
    private String githubUrl;
    private String linkedInUrl;
    private Double yearsOfExperience;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DeveloperResponseDTO() {}

    public static DeveloperResponseDTO from(Developer developer) {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.developerId = developer.getId();
        dto.developerName = developer.getName();
        dto.developerEmail = developer.getEmail();
        dto.developerPhoneNumber = developer.getPhoneNumber();
        dto.bio = developer.getBio();
        dto.city = developer.getCity();
        dto.githubUrl = developer.getGithubInURL();
        dto.linkedInUrl = developer.getLinkedInURL();
        dto.yearsOfExperience = developer.getYearsOfExperience();
        dto.createdAt = developer.getCreatedAt();
        dto.updatedAt = developer.getUpdatedAt();
        dto.skills = developer.getSkills() == null
                ? List.of()
                : developer.getSkills().stream().map(Skill::getName).sorted().toList();
        return dto;
    }

    public Long getDeveloperId() { return developerId; }
    public String getDeveloperName() { return developerName; }
    public String getDeveloperEmail() { return developerEmail; }
    public String getDeveloperPhoneNumber() { return developerPhoneNumber; }
    public String getBio() { return bio; }
    public String getCity() { return city; }
    public List<String> getSkills() { return skills; }
    public String getGithubUrl() { return githubUrl; }
    public String getLinkedInUrl() { return linkedInUrl; }
    public Double getYearsOfExperience() { return yearsOfExperience; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
