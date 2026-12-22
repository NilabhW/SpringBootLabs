package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class FilmmakerProfileService {

    private final FilmmakerProfileRepository repository;

    public FilmmakerProfileService(FilmmakerProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request) {
        String email = Normalize.email(request.email());
        ensureEmailAvailable(email, null);
        FilmmakerProfile profile = new FilmmakerProfile(
                Normalize.text(request.name()),
                email,
                Normalize.optionalText(request.bio()),
                Normalize.tags(request.tags()));
        return toResponse(saveAndFlush(profile));
    }

    public List<FilmmakerProfileResponse> findAll() {
        return repository.findAll().stream().map(FilmmakerProfileService::toResponse).toList();
    }

    public FilmmakerProfileResponse findById(Long id) {
        return toResponse(getProfile(id));
    }

    /** PUT: every editable field is overwritten; the generated ID is kept. */
    @Transactional
    public FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request) {
        FilmmakerProfile profile = getProfile(id);
        String email = Normalize.email(request.email());
        ensureEmailAvailable(email, id);
        profile.setName(Normalize.text(request.name()));
        profile.setEmail(email);
        profile.setBio(Normalize.optionalText(request.bio()));
        profile.setTags(Normalize.tags(request.tags()));
        return toResponse(saveAndFlush(profile));
    }

    /** PATCH: only non-null fields are applied; missing and explicit-null fields are left as they are. */
    @Transactional
    public FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request) {
        FilmmakerProfile profile = getProfile(id);
        if (request.name() != null) {
            profile.setName(Normalize.text(request.name()));
        }
        if (request.email() != null) {
            String email = Normalize.email(request.email());
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.bio() != null) {
            profile.setBio(Normalize.optionalText(request.bio()));
        }
        if (request.tags() != null) {
            profile.setTags(Normalize.tags(request.tags()));
        }
        return toResponse(saveAndFlush(profile));
    }

    public List<FilmmakerProfileResponse> searchByTag(String tag) {
        return repository.findDistinctByTag(tag.trim()).stream()
                .map(FilmmakerProfileService::toResponse)
                .toList();
    }

    /** Loads a profile or fails with 404. Also used by {@link FilmEntryService} to check owners. */
    FilmmakerProfile getProfile(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Filmmaker profile " + id + " not found"));
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "Contact email " + email + " is already used by another profile");
                });
    }

    /** Flushes now so a unique-constraint race surfaces here as 409 instead of at commit as 500. */
    private FilmmakerProfile saveAndFlush(FilmmakerProfile profile) {
        try {
            return repository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Contact email " + profile.getEmail() + " is already used by another profile", e);
        }
    }

    static FilmmakerProfileResponse toResponse(FilmmakerProfile profile) {
        return new FilmmakerProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                Normalize.sortedTags(profile.getTags()));
    }
}
