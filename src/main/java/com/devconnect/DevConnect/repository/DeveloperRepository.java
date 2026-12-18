package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // ─── Inherited from JpaRepository (used by the service) ─────────
    // save(), findById(), findAll(Pageable), existsById()

    // ─── Derived query methods ───────────────────────────────────────
    Optional<Developer> findByEmail(String email);

    Optional<Developer> findByPhoneNumber(String phoneNumber);

    // Duplicate checks on create
    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    // Duplicate checks on update: "is this value used by ANOTHER developer?"
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByPhoneNumberAndIdNot(String phoneNumber, Long id);

    // ─── Custom JPQL ─────────────────────────────────────────────────
    /**
     * Developers who have a skill with the given name (case-insensitive).
     * JPQL uses entity/field names: Developer.skills -> Skill.name.
     * DISTINCT stops a developer appearing twice when joining the skills collection.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s " +
            "WHERE LOWER(s.name) = LOWER(:skill) ORDER BY d.name")
    List<Developer> findBySkillName(@Param("skill") String skill);
}
