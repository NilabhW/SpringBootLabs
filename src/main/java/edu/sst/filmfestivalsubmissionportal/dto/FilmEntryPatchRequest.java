package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 * Body of {@code PATCH /api/listings/{id}}. Every field is optional: a field that is missing
 * <em>or explicitly null</em> is left unchanged. A supplied field must be valid. To clear the
 * synopsis, send an empty string or use PUT; to remove all tags, send an empty list.
 */
public record FilmEntryPatchRequest(
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") @Size(max = 200) String title,
        @Size(max = 4000) String synopsis,
        @Size(max = 20) Set<@NotBlank @Size(max = 50) String> tags,
        @Positive Long ownerId
) {
}
