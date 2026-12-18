package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    // ─── Reads ────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return toDtos(projectRepository.findAll(Sort.by("projectId")));
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        return ProjectResponseDTO.from(findProject(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new IllegalArgumentException("Skill must not be blank");
        }
        return toDtos(projectRepository.findBySkillName(skill.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectByDeveloperId(Long developerId) {
        // Unknown developer -> 404; known developer with no projects -> empty list.
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return toDtos(projectRepository.findByDeveloperId(developerId));
    }

    // ─── Writes ───────────────────────────────────────────────────────

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        // Resolve the owner ID through the repository before assigning the relationship.
        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", request.getOwnerId()));

        if (projectRepository.existsByProjectOwnerIdAndProjectTitleIgnoreCase(owner.getId(), request.getProjectTitle())) {
            throw new DuplicateResourceException("Project", "projectTitle", request.getProjectTitle());
        }

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setGitHubUrl(request.getGithubUrl());
        project.setTechStack(skillResolver.resolve(request.getSkills()));
        project.setProjectOwner(owner);

        // The owner is also recorded as a member with role ADMIN (saved via cascade; Group C has no OWNER role).
        ProjectMember ownerMembership = new ProjectMember();
        ownerMembership.setDeveloper(owner);
        ownerMembership.setProject(project);
        ownerMembership.setRole(ProjectMemberRole.ADMIN);
        List<ProjectMember> members = new ArrayList<>();
        members.add(ownerMembership);
        project.setMembers(members);

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO request) {
        Project project = findProject(projectId);
        checkTitleFree(project, request.getProjectTitle());

        // PUT: overwrite every editable field. projectId, owner, members and createdAt are kept.
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setGitHubUrl(request.getGithubUrl());
        project.setTechStack(skillResolver.resolve(request.getSkills()));

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request) {
        Project project = findProject(projectId);

        // PATCH: only non-null fields are applied.
        if (request.getProjectTitle() != null) {
            checkTitleFree(project, request.getProjectTitle());
            project.setProjectTitle(request.getProjectTitle());
        }
        if (request.getProjectDescription() != null) project.setProjectDescription(request.getProjectDescription());
        if (request.getGithubUrl() != null) {
            project.setGitHubUrl(request.getGithubUrl().isBlank() ? null : request.getGithubUrl());
        }
        if (request.getSkills() != null) project.setTechStack(skillResolver.resolve(request.getSkills()));

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    // ─── Helpers ──────────────────────────────────────────────────────

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));
    }

    /** Duplicate rule: an owner cannot have two projects with the same title. */
    private void checkTitleFree(Project project, String newTitle) {
        Long ownerId = project.getProjectOwner().getId();
        if (projectRepository.existsByProjectOwnerIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                ownerId, newTitle, project.getProjectId())) {
            throw new DuplicateResourceException("Project", "projectTitle", newTitle);
        }
    }

    private static List<ProjectResponseDTO> toDtos(List<Project> projects) {
        return projects.stream().map(ProjectResponseDTO::from).toList();
    }
}
