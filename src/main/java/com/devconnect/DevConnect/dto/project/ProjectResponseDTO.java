package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response body for a single project (also each item of list responses).
 * The owner is a bounded summary (id + name) and members are only counted,
 * so the JSON never contains a recursive Project -> Developer -> Project graph.
 */
public class ProjectResponseDTO {

    private Long projectId;
    private String projectTitle;
    private String projectDescription;
    private String githubUrl;
    private List<String> skills;
    private DeveloperSummaryDTO owner;
    private int memberCount;
    private LocalDateTime createdAt;

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.projectId = project.getProjectId();
        dto.projectTitle = project.getProjectTitle();
        dto.projectDescription = project.getProjectDescription();
        dto.githubUrl = project.getGitHubUrl();
        dto.skills = project.getTechStack() == null
                ? List.of()
                : project.getTechStack().stream().map(Skill::getName).sorted().toList();
        dto.owner = project.getProjectOwner() == null ? null : DeveloperSummaryDTO.from(project.getProjectOwner());
        dto.memberCount = project.getMembers() == null ? 0 : project.getMembers().size();
        dto.createdAt = project.getProjectCreatedAt();
        return dto;
    }

    public Long getProjectId() { return projectId; }
    public String getProjectTitle() { return projectTitle; }
    public String getProjectDescription() { return projectDescription; }
    public String getGithubUrl() { return githubUrl; }
    public List<String> getSkills() { return skills; }
    public DeveloperSummaryDTO getOwner() { return owner; }
    public int getMemberCount() { return memberCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
