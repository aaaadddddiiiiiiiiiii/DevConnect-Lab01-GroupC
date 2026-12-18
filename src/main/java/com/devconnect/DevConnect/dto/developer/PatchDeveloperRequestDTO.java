package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Request body for PATCH /api/v1/developers/{id} (partial update).
 *
 * Rules:
 *  - A field that is omitted OR sent as null is left unchanged.
 *  - To clear an optional text field (city, githubUrl, linkedInUrl) send an empty string "".
 *  - skills: omitted/null = unchanged, [] = remove all skills, ["Java"] = replace the list.
 * Required fields (name, email, phoneNumber, bio, yearsOfExperience) can be changed but not cleared.
 */
public class PatchDeveloperRequestDTO {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Email(message = "Email must be a valid email address")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @Pattern(
            regexp = "^\\+[1-9]\\d{0,2}-\\d{5,16}$",
            message = "Phone number must follow +<Country Code>-<PhoneNumber> format (e.g., +91-9876543210)"
    )
    private String phoneNumber;

    @Size(min = 1, max = 1000, message = "Bio must be between 1 and 1000 characters")
    private String bio;

    @Size(max = 255, message = "City must not exceed 255 characters")
    private String city;

    @PositiveOrZero(message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    @Size(max = 255, message = "Github URL must not exceed 255 characters")
    private String githubUrl;

    @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
    private String linkedInUrl;

    private List<String> skills;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public Double getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Double yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }

    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }

    public String getLinkedInUrl() { return linkedInUrl; }
    public void setLinkedInUrl(String linkedInUrl) { this.linkedInUrl = linkedInUrl; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
}
