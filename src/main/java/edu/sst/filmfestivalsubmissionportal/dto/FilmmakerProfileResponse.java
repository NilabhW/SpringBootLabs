package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;

/** What the API returns for a profile. Tags are lower-case and sorted alphabetically. */
public record FilmmakerProfileResponse(
        Long id,
        String name,
        String email,
        String bio,
        List<String> tags
) {
}
