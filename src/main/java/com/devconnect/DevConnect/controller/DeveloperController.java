package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.service.DeveloperService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @GetMapping
    public ResponseEntity<List<DeveloperResponse>> getAllDevelopers() {

        return ResponseEntity.ok(developerService.getAllDevelopers());
    }

    // Path Variable
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponse> getDeveloperByID(
            @PathVariable Long id) {

        Optional<DeveloperResponse> developer = developerService.getDeveloperById(id);

        if (developer.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(developer.get());
    }

    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponse>> getDevelopersBySkill(
            @RequestParam String skill) {

        return ResponseEntity.ok(
                developerService.getDeveloperBySkill(skill));
    }

    @PostMapping
    public ResponseEntity<DeveloperResponse> createDeveloper(
            @RequestBody CreateDeveloperRequest request) {

        DeveloperResponse newDeveloper = developerService.createDeveloper(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(newDeveloper);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponse> replaceDeveloper(
            @PathVariable Long id,
            @RequestBody UpdateDeveloperRequest request) {

        return ResponseEntity.ok(
                developerService.replaceDeveloper(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponse> updateDeveloper(
            @PathVariable Long id,
            @RequestBody PatchDeveloperRequest request) {

        return ResponseEntity.ok(
                developerService.updateDeveloper(id, request));
    }

}
