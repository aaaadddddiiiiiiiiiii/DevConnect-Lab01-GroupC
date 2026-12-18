package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final String DEFAULT_SORT_FIELD = "name";
    // Only real entity fields can be sorted on; anything else falls back to "name".
    private static final Set<String> SORTABLE_FIELDS =
            Set.of("id", "name", "email", "city", "yearsOfExperience", "createdAt");

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    // ─── Reads ────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(int page, int size, String sort, String order) {
        if (size > MAX_PAGE_SIZE) size = MAX_PAGE_SIZE;
        if (size < 1) size = DEFAULT_PAGE_SIZE;
        if (page < 0) page = 0;
        if (sort == null || !SORTABLE_FIELDS.contains(sort)) sort = DEFAULT_SORT_FIELD;

        Sort.Direction direction = "desc".equalsIgnoreCase(order) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort));

        Page<DeveloperResponseDTO> dtoPage = developerRepository.findAll(pageable).map(DeveloperResponseDTO::from);
        return PageResponseDTO.of(dtoPage);
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long id) {
        return DeveloperResponseDTO.from(findDeveloper(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new IllegalArgumentException("Skill must not be blank");
        }
        return developerRepository.findBySkillName(skill.trim())
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    // ─── Writes ───────────────────────────────────────────────────────

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequest request) {
        if (developerRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new DuplicateResourceException("Developer", "email", request.getEmail());
        }
        if (developerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new DuplicateResourceException("Developer", "phoneNumber", request.getPhoneNumber());
        }

        // DTO -> new entity (id and timestamps are set by JPA, never by the client)
        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setSkills(skillResolver.resolve(request.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(Long id, UpdateDeveloperRequestDTO request) {
        Developer developer = findDeveloper(id);
        checkEmailFree(request.getEmail(), id);
        checkPhoneFree(request.getPhoneNumber(), id);

        // PUT: every editable field is overwritten; omitted optional fields become null / empty.
        // id and createdAt are kept from the existing row.
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setSkills(skillResolver.resolve(request.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(Long id, PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloper(id);

        // PATCH: only non-null fields are applied.
        if (request.getName() != null) developer.setName(request.getName());
        if (request.getEmail() != null) {
            checkEmailFree(request.getEmail(), id);
            developer.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) {
            checkPhoneFree(request.getPhoneNumber(), id);
            developer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getBio() != null) developer.setBio(request.getBio());
        if (request.getYearsOfExperience() != null) developer.setYearsOfExperience(request.getYearsOfExperience());
        // Optional text fields: "" clears the value.
        if (request.getCity() != null) developer.setCity(emptyToNull(request.getCity()));
        if (request.getGithubUrl() != null) developer.setGithubInURL(emptyToNull(request.getGithubUrl()));
        if (request.getLinkedInUrl() != null) developer.setLinkedInURL(emptyToNull(request.getLinkedInUrl()));
        if (request.getSkills() != null) developer.setSkills(skillResolver.resolve(request.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    // ─── Helpers ──────────────────────────────────────────────────────

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
    }

    private void checkEmailFree(String email, Long id) {
        if (developerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("Developer", "email", email);
        }
    }

    private void checkPhoneFree(String phoneNumber, Long id) {
        if (developerRepository.existsByPhoneNumberAndIdNot(phoneNumber, id)) {
            throw new DuplicateResourceException("Developer", "phoneNumber", phoneNumber);
        }
    }

    private static String emptyToNull(String value) {
        return value.isBlank() ? null : value;
    }
}
