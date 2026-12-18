package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

public interface ProjectService {

    /** All projects, ordered by id. Empty list when there are none. */
    List<ProjectResponseDTO> getAllProjects();

    /** One project; throws ResourceNotFoundException (404) if the id is unknown. */
    ProjectResponseDTO getProjectById(Long projectId);

    /** Projects whose tech stack contains the skill (case-insensitive). */
    List<ProjectResponseDTO> getProjectBySkill(String skill);

    /** Projects the developer owns or is a member of; 404 if the developer does not exist. */
    List<ProjectResponseDTO> getProjectByDeveloperId(Long developerId);

    /** Creates a project for an existing owner; 409 if that owner already has the same title. */
    ProjectResponseDTO createProject(CreateProjectRequestDTO request);

    /** Full update (PUT): omitted optional fields are cleared; owner is unchanged. */
    ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO request);

    /** Partial update (PATCH): omitted / null fields stay unchanged. */
    ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request);
}
