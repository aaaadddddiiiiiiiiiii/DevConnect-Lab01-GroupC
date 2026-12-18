package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Turns skill names from request DTOs into Skill entities.
 * Existing skills are looked up by name (case-insensitive); unknown names are saved as new skills.
 * Blank names are ignored and duplicates ("java", "Java") are collapsed.
 * Used by both the Developer and Project services.
 */
@Component
public class SkillResolver {

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolve(List<String> names) {
        if (names == null) {
            return new ArrayList<>();
        }
        Map<String, String> unique = new LinkedHashMap<>();
        for (String name : names) {
            if (name != null && !name.isBlank()) {
                unique.putIfAbsent(name.trim().toLowerCase(), name.trim());
            }
        }
        List<Skill> skills = new ArrayList<>();
        for (String name : unique.values()) {
            skills.add(skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name))));
        }
        return skills;
    }
}
