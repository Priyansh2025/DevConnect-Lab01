package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.model.Project;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {

        List<ProjectResponse> projects = projectService.getAllProjects();

        return ResponseEntity.ok(projects);
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProjectById(
            @PathVariable Long projectId) {

        Optional<ProjectResponse> project = projectService.getProjectById(projectId);

        if (project.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(project.get());
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponse>> getProjectsBySkill(
            @RequestParam String skill) {

        List<ProjectResponse> projects = projectService.getProjectsBySkill(skill);

        return ResponseEntity.ok(projects);
    }

    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectResponse>> getProjectsByDeveloperId(
            @PathVariable Long developerId) {

        List<ProjectResponse> projects = projectService.getProjectsByDeveloperId(developerId);

        return ResponseEntity.ok(projects);
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @RequestBody CreateProjectRequest request) {

        ProjectResponse newProject = projectService.createProject(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(newProject);
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> replaceProject(
            @PathVariable Long projectId,
            @RequestBody UpdateProjectRequest request) {

        ProjectResponse updatedProject = projectService.replaceProject(projectId, request);

        return ResponseEntity.ok(updatedProject);
    }

    @PatchMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable Long projectId,
            @RequestBody PatchProjectRequest request) {

        ProjectResponse updatedProject = projectService.updateProject(projectId, request);

        return ResponseEntity.ok(updatedProject);
    }

}
