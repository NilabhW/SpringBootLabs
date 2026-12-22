package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class FilmEntryService {

    private final FilmEntryRepository repository;
    private final FilmmakerProfileService profileService;

    public FilmEntryService(FilmEntryRepository repository, FilmmakerProfileService profileService) {
        this.repository = repository;
        this.profileService = profileService;
    }

    @Transactional
    public FilmEntryResponse create(FilmEntryCreateRequest request) {
        FilmmakerProfile owner = profileService.getProfile(request.ownerId());
        FilmEntry entry = new FilmEntry(
                Normalize.text(request.title()),
                Normalize.optionalText(request.synopsis()),
                Normalize.tags(request.tags()),
                owner);
        return toResponse(repository.save(entry));
    }

    public List<FilmEntryResponse> findAll() {
        return repository.findAll().stream().map(FilmEntryService::toResponse).toList();
    }

    public FilmEntryResponse findById(Long id) {
        return toResponse(getEntry(id));
    }

    /** PUT: every editable field is overwritten (including the owner); the generated ID is kept. */
    @Transactional
    public FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request) {
        FilmEntry entry = getEntry(id);
        FilmmakerProfile owner = profileService.getProfile(request.ownerId());
        entry.setTitle(Normalize.text(request.title()));
        entry.setSynopsis(Normalize.optionalText(request.synopsis()));
        entry.setTags(Normalize.tags(request.tags()));
        entry.setOwner(owner);
        return toResponse(repository.save(entry));
    }

    /** PATCH: only non-null fields are applied; missing and explicit-null fields are left as they are. */
    @Transactional
    public FilmEntryResponse patch(Long id, FilmEntryPatchRequest request) {
        FilmEntry entry = getEntry(id);
        if (request.title() != null) {
            entry.setTitle(Normalize.text(request.title()));
        }
        if (request.synopsis() != null) {
            entry.setSynopsis(Normalize.optionalText(request.synopsis()));
        }
        if (request.tags() != null) {
            entry.setTags(Normalize.tags(request.tags()));
        }
        if (request.ownerId() != null) {
            entry.setOwner(profileService.getProfile(request.ownerId()));
        }
        return toResponse(repository.save(entry));
    }

    public List<FilmEntryResponse> searchByTag(String tag) {
        return repository.findDistinctByTag(tag.trim()).stream()
                .map(FilmEntryService::toResponse)
                .toList();
    }

    /** Listings of one owner. The owner must exist (404); an owner with no listings gives []. */
    public List<FilmEntryResponse> findByOwnerId(Long ownerId) {
        profileService.getProfile(ownerId);
        return repository.findByOwner_Id(ownerId).stream()
                .map(FilmEntryService::toResponse)
                .toList();
    }

    private FilmEntry getEntry(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Film entry " + id + " not found"));
    }

    private static FilmEntryResponse toResponse(FilmEntry entry) {
        return new FilmEntryResponse(
                entry.getId(),
                entry.getTitle(),
                entry.getSynopsis(),
                Normalize.sortedTags(entry.getTags()),
                entry.getOwner().getId());
    }
}
