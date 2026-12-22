package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.List;

/** What the API returns for a listing. Tags are lower-case and sorted alphabetically. */
public record FilmEntryResponse(
        Long id,
        String title,
        String synopsis,
        List<String> tags,
        Long ownerId
) {
}
