package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * HTTP layer only: binds input, delegates to ProjectService, returns DTOs.
 * 404 / 409 / 400 come from service exceptions via GlobalExceptionHandler.
 * List endpoints return 200 with [] when nothing matches.
 */
@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // GET /api/v1/projects
    @GetMapping
    public ResponseEntity<List<ProjectResponseDTO>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    // GET /api/v1/projects/{projectId}
    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponseDTO> getProjectById(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getProjectById(projectId));
    }

    // GET /api/v1/projects/search?skill=Java
    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(projectService.getProjectBySkill(skill));
    }

    // GET /api/v1/projects/developer/{developerId}
    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectByDeveloperId(@PathVariable Long developerId) {
        return ResponseEntity.ok(projectService.getProjectByDeveloperId(developerId));
    }

    // POST /api/v1/projects   -> 201 Created
    @PostMapping
    public ResponseEntity<ProjectResponseDTO> createProject(@Valid @RequestBody CreateProjectRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(request));
    }

    // PUT /api/v1/projects/{projectId}   -> full replacement
    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponseDTO> replaceProject(@PathVariable Long projectId,
                                                             @Valid @RequestBody UpdateProjectRequestDTO request) {
        return ResponseEntity.ok(projectService.replaceProject(projectId, request));
    }

    // PATCH /api/v1/projects/{projectId}   -> partial update
    @PatchMapping("/{projectId}")
    public ResponseEntity<ProjectResponseDTO> updateProject(@PathVariable Long projectId,
                                                            @Valid @RequestBody PatchProjectRequestDTO request) {
        return ResponseEntity.ok(projectService.updateProject(projectId, request));
    }
}
