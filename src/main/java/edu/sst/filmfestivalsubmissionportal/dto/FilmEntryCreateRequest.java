package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 * Body of {@code POST /api/listings}. {@code ownerId} must name an existing profile (404 otherwise).
 * {@code synopsis} and {@code tags} are optional.
 */
public record FilmEntryCreateRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 4000) String synopsis,
        @Size(max = 20) Set<@NotBlank @Size(max = 50) String> tags,
        @NotNull @Positive Long ownerId
) {
}
