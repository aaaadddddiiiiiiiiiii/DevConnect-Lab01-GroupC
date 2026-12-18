package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ─── Inherited from JpaRepository (used by the service) ─────────
    // save(), findById(), findAll(Sort)

    // ─── Derived query methods (duplicate rule: one title per owner) ─
    // projectOwner.id is reached with the nested property path "ProjectOwnerId"
    boolean existsByProjectOwnerIdAndProjectTitleIgnoreCase(Long ownerId, String projectTitle);

    boolean existsByProjectOwnerIdAndProjectTitleIgnoreCaseAndProjectIdNot(
            Long ownerId, String projectTitle, Long projectId);

    // ─── Custom JPQL ─────────────────────────────────────────────────
    /**
     * Projects whose tech stack (Project.techStack -> Skill) contains the skill (case-insensitive).
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s " +
            "WHERE LOWER(s.name) = LOWER(:skill) ORDER BY p.projectId")
    List<Project> findBySkillName(@Param("skill") String skill);

    /**
     * Projects a developer is involved in: projects they own (Project.projectOwner)
     * plus projects they are a member of (Project.members -> ProjectMember.developer).
     * LEFT JOIN keeps owned projects that have no member rows; DISTINCT removes repeats.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.projectOwner.id = :developerId OR m.developer.id = :developerId " +
            "ORDER BY p.projectId")
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}
