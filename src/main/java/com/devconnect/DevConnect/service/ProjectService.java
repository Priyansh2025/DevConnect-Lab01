package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.*;

import java.util.List;
import java.util.Optional;

public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    Optional<ProjectResponse> getProjectById(Long id);

    List<ProjectResponse> getProjectsBySkill(String skill);

    List<ProjectResponse> getProjectsByDeveloperId(Long developerId);

    ProjectResponse createProject(CreateProjectRequest request);

    ProjectResponse replaceProject(Long id, UpdateProjectRequest request);

    ProjectResponse updateProject(Long id, PatchProjectRequest request);
}