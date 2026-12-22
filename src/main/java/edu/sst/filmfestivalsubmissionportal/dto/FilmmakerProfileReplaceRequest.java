package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 * Body of {@code PUT /api/profiles/{id}}: the full editable state. Every field replaces the stored
 * value: {@code name}, {@code email} and {@code tags} must be present (tags may be an empty list),
 * and a null or missing {@code bio} clears the bio. The ID comes from the path, never the body.
 */
public record FilmmakerProfileReplaceRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @Size(max = 2000) String bio,
        @NotNull @Size(max = 20) Set<@NotBlank @Size(max = 50) String> tags
) {
}
