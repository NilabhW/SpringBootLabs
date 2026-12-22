package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 * Body of {@code PUT /api/listings/{id}}: the full editable state. {@code title}, {@code tags}
 * and {@code ownerId} must be present (tags may be an empty list); a null or missing
 * {@code synopsis} clears it. Changing {@code ownerId} moves the listing to another existing profile.
 */
public record FilmEntryReplaceRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 4000) String synopsis,
        @NotNull @Size(max = 20) Set<@NotBlank @Size(max = 50) String> tags,
        @NotNull @Positive Long ownerId
) {
}
