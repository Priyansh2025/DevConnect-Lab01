package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {

        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponse> getAllDevelopers() {

        List<Developer> developers = developerRepository.findAll();

        List<DeveloperResponse> responses = new ArrayList<>();

        for (Developer developer : developers) {
            responses.add(mapToResponse(developer));
        }

        return responses;
    }

    @Override
    public Optional<DeveloperResponse> getDeveloperById(Long id) {

        Optional<Developer> developer = developerRepository.findById(id);

        if (developer.isPresent()) {
            return Optional.of(mapToResponse(developer.get()));
        }

        return Optional.empty();
    }

    @Override
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {

        List<Developer> developers = developerRepository.getDeveloperBySkill(skill);

        List<DeveloperResponse> responses = new ArrayList<>();

        for (Developer developer : developers) {
            responses.add(mapToResponse(developer));
        }

        return responses;
    }

    @Override
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if (request.getName() == null ||
                request.getEmail() == null ||
                request.getPhoneNumber() == null ||
                request.getBio() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Required fields are missing");
        }

        if (developerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already exists");
        }

        if (developerRepository.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Phone number already exists");
        }

        Developer developer = new Developer();

        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());

        if (request.getSkillIds() != null) {
            developer.setSkills(resolveSkills(request.getSkillIds()));
        }

        Developer savedDeveloper = developerRepository.save(developer);

        return mapToResponse(savedDeveloper);
    }

    @Override
    public DeveloperResponse replaceDeveloper(
            Long id, UpdateDeveloperRequest request) {

        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found"));

        if (request.getName() == null ||
                request.getEmail() == null ||
                request.getPhoneNumber() == null ||
                request.getBio() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Required fields are missing");
        }

        checkDuplicates(request.getEmail(), request.getPhoneNumber(), id);

        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());

        if (request.getSkillIds() != null) {
            developer.setSkills(resolveSkills(request.getSkillIds()));
        } else {
            developer.setSkills(new ArrayList<>());
        }

        Developer savedDeveloper = developerRepository.saveAndFlush(developer);

        return mapToResponse(savedDeveloper);
    }

    @Override
    public DeveloperResponse updateDeveloper(
            Long id, PatchDeveloperRequest request) {

        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found"));

        String email = request.getEmail() != null
                ? request.getEmail()
                : developer.getEmail();

        String phoneNumber = request.getPhoneNumber() != null
                ? request.getPhoneNumber()
                : developer.getPhoneNumber();

        checkDuplicates(email, phoneNumber, id);

        if (request.getName() != null) {
            developer.setName(request.getName());
        }

        if (request.getEmail() != null) {
            developer.setEmail(request.getEmail());
        }

        if (request.getPhoneNumber() != null) {
            developer.setPhoneNumber(request.getPhoneNumber());
        }

        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }

        if (request.getCity() != null) {
            developer.setCity(request.getCity());
        }

        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }

        if (request.getGithubUrl() != null) {
            developer.setGithubInURL(request.getGithubUrl());
        }

        if (request.getLinkedInUrl() != null) {
            developer.setLinkedInURL(request.getLinkedInUrl());
        }

        if (request.getSkillIds() != null) {
            developer.setSkills(resolveSkills(request.getSkillIds()));
        }

        Developer savedDeveloper = developerRepository.saveAndFlush(developer);

        return mapToResponse(savedDeveloper);
    }

    private DeveloperResponse mapToResponse(Developer developer) {

        DeveloperResponse response = new DeveloperResponse();

        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGithubInURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());

        List<Long> skillIds = new ArrayList<>();

        for (Skill skill : developer.getSkills()) {
            skillIds.add(skill.getId());
        }

        response.setSkillIds(skillIds);

        return response;
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {

        List<Skill> skills = new ArrayList<>();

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

    private void checkDuplicates(String email, String phoneNumber, Long id) {

        Optional<Developer> emailDeveloper = developerRepository.findByEmail(email);

        if (emailDeveloper.isPresent() &&
                !emailDeveloper.get().getId().equals(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already exists");
        }

        Optional<Developer> phoneDeveloper = developerRepository.findByPhoneNumber(phoneNumber);

        if (phoneDeveloper.isPresent() &&
                !phoneDeveloper.get().getId().equals(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Phone number already exists");
        }
    }

}
