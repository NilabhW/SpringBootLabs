package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.service.FilmEntryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class FilmEntryController {

    private final FilmEntryService service;

    public FilmEntryController(FilmEntryService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FilmEntryResponse create(@Valid @RequestBody FilmEntryCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<FilmEntryResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public FilmEntryResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public FilmEntryResponse replace(@PathVariable Long id,
                                     @Valid @RequestBody FilmEntryReplaceRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public FilmEntryResponse patch(@PathVariable Long id,
                                   @Valid @RequestBody FilmEntryPatchRequest request) {
        return service.patch(id, request);
    }

    /** {@code GET /api/listings/search?tag=short-film}: complete-tag match, case-insensitive. */
    @GetMapping("/search")
    public List<FilmEntryResponse> searchByTag(@RequestParam @NotBlank String tag) {
        return service.searchByTag(tag);
    }

    /** All listings of one profile; 404 if the profile does not exist. */
    @GetMapping("/by-owner/{ownerId}")
    public List<FilmEntryResponse> findByOwnerId(@PathVariable Long ownerId) {
        return service.findByOwnerId(ownerId);
    }
}
