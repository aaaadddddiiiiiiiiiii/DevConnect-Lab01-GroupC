package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for PUT /api/v1/projects/{projectId} (full replacement).
 *
 * Replaces every editable field; omitted optional fields (githubUrl, skills) are cleared.
 * The owner is fixed at creation and cannot be changed here, which is why this
 * is a separate DTO from CreateProjectRequestDTO (no ownerId field).
 */
public class UpdateProjectRequestDTO {

    @NotBlank(message = "Project title is required")
    @Size(max = 255, message = "Project title must not exceed 255 characters")
    private String projectTitle;

    @NotBlank(message = "Project description is required")
    @Size(max = 255, message = "Project description must not exceed 255 characters")
    private String projectDescription;

    @Size(max = 255, message = "Github URL must not exceed 255 characters")
    private String githubUrl;

    private List<String> skills;

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }

    public String getProjectDescription() { return projectDescription; }
    public void setProjectDescription(String projectDescription) { this.projectDescription = projectDescription; }

    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
}
