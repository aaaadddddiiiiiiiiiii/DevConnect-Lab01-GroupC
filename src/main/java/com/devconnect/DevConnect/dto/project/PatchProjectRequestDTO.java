package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for PATCH /api/v1/projects/{projectId} (partial update).
 *
 * Rules:
 *  - A field that is omitted OR sent as null is left unchanged.
 *  - githubUrl: send "" to clear it.
 *  - skills: omitted/null = unchanged, [] = clear the tech stack, ["Java"] = replace it.
 *  - projectTitle / projectDescription can be changed but not cleared.
 */
public class PatchProjectRequestDTO {

    @Size(min = 1, max = 255, message = "Project title must be between 1 and 255 characters")
    private String projectTitle;

    @Size(min = 1, max = 255, message = "Project description must be between 1 and 255 characters")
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
