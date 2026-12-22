package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 * Body of {@code PATCH /api/profiles/{id}}. Every field is optional: a field that is missing
 * <em>or explicitly null</em> is left unchanged. A field that is supplied must be valid
 * (for example a supplied name cannot be blank). To clear the bio, send an empty string
 * or use PUT; to remove all tags, send an empty list.
 */
public record FilmmakerProfilePatchRequest(
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 120) String name,
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Email @Size(max = 254) String email,
        @Size(max = 2000) String bio,
        @Size(max = 20) Set<@NotBlank @Size(max = 50) String> tags
) {
}
