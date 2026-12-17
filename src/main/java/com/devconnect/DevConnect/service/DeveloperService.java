package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.*;

import java.util.List;
import java.util.Optional;

public interface DeveloperService {

    // Retrieve all developer profiles
    List<DeveloperResponse> getAllDevelopers();

    // Retrieve a developer by ID
    Optional<DeveloperResponse> getDeveloperById(Long id);

    // Search developers by skill (case-insensitive)
    List<DeveloperResponse> getDeveloperBySkill(String skill);

    // Create a new developer
    DeveloperResponse createDeveloper(
            CreateDeveloperRequest createDeveloperRequest);

    // PUT - Full update
    DeveloperResponse replaceDeveloper(
            Long id, UpdateDeveloperRequest request);

    // PATCH - Partial update
    DeveloperResponse updateDeveloper(
            Long id, PatchDeveloperRequest request);
}