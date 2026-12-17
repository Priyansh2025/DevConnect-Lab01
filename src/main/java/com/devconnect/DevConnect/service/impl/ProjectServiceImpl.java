package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;

import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {

        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    private ProjectResponse mapToResponse(Project project) {

        ProjectResponse response = new ProjectResponse();

        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setGitHubUrl(project.getGitHubUrl());
        response.setProjectCreatedAt(project.getProjectCreatedAt());
        response.setProjectUpdatedAt(project.getProjectUpdatedAt());

        response.setOwnerId(project.getProjectOwner().getId());

        List<Long> skillIds = new ArrayList<>();

        for (Skill skill : project.getTechStack()) {
            skillIds.add(skill.getId());
        }

        response.setSkillIds(skillIds);

        List<Long> memberIds = new ArrayList<>();

        for (ProjectMember member : project.getMembers()) {
            memberIds.add(member.getDeveloper().getId());
        }

        response.setMemberIds(memberIds);

        return response;
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {

        List<Skill> skills = new ArrayList<>();

        if (skillIds == null) {
            return skills;
        }

        for (Long id : skillIds) {

            if (id == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Skill ID cannot be null");
            }

            Skill skill = skillRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Skill not found: " + id));

            if (!skills.contains(skill)) {
                skills.add(skill);
            }
        }

        return skills;
    }

    private Developer resolveOwner(Long ownerId) {

        if (ownerId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Owner ID is required");
        }

        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Owner not found: " + ownerId));
    }

    private void updateMembers(Project project, List<Long> memberIds) {

        List<Long> ids = memberIds == null
                ? new ArrayList<>()
                : memberIds;

        List<Developer> developers = new ArrayList<>();

        for (Long id : ids) {

            if (id == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Member ID cannot be null");
            }

            Developer developer = developerRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Member not found: " + id));

            if (!developers.contains(developer)) {
                developers.add(developer);
            }
        }

        project.getMembers().removeIf(member -> !ids.contains(member.getDeveloper().getId()));

        for (Developer developer : developers) {

            boolean alreadyMember = false;

            for (ProjectMember member : project.getMembers()) {
                if (member.getDeveloper().getId().equals(developer.getId())) {
                    alreadyMember = true;
                    break;
                }
            }

            if (!alreadyMember) {

                ProjectMember member = new ProjectMember();

                member.setDeveloper(developer);
                member.setProject(project);
                member.setRole(ProjectMemberRole.MEMBER);

                project.getMembers().add(member);
            }
        }
    }

    @Override
    public List<ProjectResponse> getAllProjects() {

        List<Project> projects = projectRepository.findAll();

        List<ProjectResponse> responses = new ArrayList<>();

        for (Project project : projects) {
            responses.add(mapToResponse(project));
        }

        return responses;
    }

    @Override
    public Optional<ProjectResponse> getProjectById(Long id) {

        Optional<Project> project = projectRepository.findById(id);

        if (project.isPresent()) {
            return Optional.of(mapToResponse(project.get()));
        }

        return Optional.empty();
    }

    @Override
    public List<ProjectResponse> getProjectsBySkill(String skill) {

        List<Project> projects = projectRepository.getProjectsBySkill(skill);

        List<ProjectResponse> responses = new ArrayList<>();

        for (Project project : projects) {
            responses.add(mapToResponse(project));
        }

        return responses;
    }

    @Override
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {

        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Developer not found");
        }

        List<Project> projects = projectRepository.getProjectsByDeveloperId(developerId);

        List<ProjectResponse> responses = new ArrayList<>();

        for (Project project : projects) {
            responses.add(mapToResponse(project));
        }

        return responses;
    }

    @Override
    public ProjectResponse createProject(CreateProjectRequest request) {

        if (request.getProjectTitle() == null ||
                request.getProjectDescription() == null ||
                request.getOwnerId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Required fields are missing");
        }

        Project project = new Project();

        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setGitHubUrl(request.getGitHubUrl());

        project.setProjectOwner(resolveOwner(request.getOwnerId()));

        project.setTechStack(resolveSkills(request.getSkillIds()));

        updateMembers(project, request.getMemberIds());

        Project savedProject = projectRepository.saveAndFlush(project);

        return mapToResponse(savedProject);
    }

    @Override
    public ProjectResponse replaceProject(Long id, UpdateProjectRequest request) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"));

        if (request.getProjectTitle() == null ||
                request.getProjectDescription() == null ||
                request.getOwnerId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Required fields are missing");
        }

        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setGitHubUrl(request.getGitHubUrl());

        project.setProjectOwner(resolveOwner(request.getOwnerId()));

        project.setTechStack(resolveSkills(request.getSkillIds()));

        updateMembers(project, request.getMemberIds());

        project.setProjectUpdatedAt(java.time.LocalDateTime.now());

        Project savedProject = projectRepository.saveAndFlush(project);

        return mapToResponse(savedProject);
    }

    @Override
    public ProjectResponse updateProject(Long id, PatchProjectRequest request) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"));

        if (request.getProjectTitle() != null) {
            project.setProjectTitle(request.getProjectTitle());
        }

        if (request.getProjectDescription() != null) {
            project.setProjectDescription(request.getProjectDescription());
        }

        if (request.getGitHubUrl() != null) {
            project.setGitHubUrl(request.getGitHubUrl());
        }

        if (request.getOwnerId() != null) {
            project.setProjectOwner(resolveOwner(request.getOwnerId()));
        }

        if (request.getSkillIds() != null) {
            project.setTechStack(resolveSkills(request.getSkillIds()));
        }

        if (request.getMemberIds() != null) {
            updateMembers(project, request.getMemberIds());
        }

        project.setProjectUpdatedAt(java.time.LocalDateTime.now());

        Project savedProject = projectRepository.saveAndFlush(project);

        return mapToResponse(savedProject);
    }
}
