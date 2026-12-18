package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    /** All developer profiles, paged and sorted. */
    PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(int page, int size, String sort, String order);

    /** One developer; throws ResourceNotFoundException (404) if the id is unknown. */
    DeveloperResponseDTO getDeveloperById(Long id);

    /** Developers having the skill (case-insensitive); empty list if none match. */
    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    /** Creates a profile; throws DuplicateResourceException (409) on a used email / phone. */
    DeveloperResponseDTO createDeveloper(CreateDeveloperRequest request);

    /** Full update (PUT): omitted optional fields are cleared. */
    DeveloperResponseDTO replaceDeveloper(Long id, UpdateDeveloperRequestDTO request);

    /** Partial update (PATCH): omitted / null fields stay unchanged. */
    DeveloperResponseDTO updateDeveloper(Long id, PatchDeveloperRequestDTO request);
}
