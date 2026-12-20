package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.*;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
@Transactional
public class OrganizerProfileService {

    private final OrganizerProfileRepository repository;

    public OrganizerProfileService(OrganizerProfileRepository repository) {
        this.repository = repository;
    }

    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
        validateText(request.organizationName(), "Organization name");
        validateText(request.email(), "Email");
        validateText(request.mission(), "Mission");
        validateTags(request.tags());

        if (repository.findByEmailIgnoreCase(request.email()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already exists");
        }

        OrganizerProfile profile = new OrganizerProfile();
        profile.setOrganizationName(request.organizationName());
        profile.setEmail(request.email());
        profile.setMission(request.mission());
        profile.setTags(new HashSet<>(request.tags()));

        return toResponse(repository.save(profile));
    }

    public List<OrganizerProfileResponse> findAll() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public OrganizerProfileResponse findById(Long id) {
        return toResponse(getProfile(id));
    }

    public OrganizerProfileResponse replace(
            Long id, OrganizerProfileReplaceRequest request) {

        OrganizerProfile profile = getProfile(id);

        validateText(request.organizationName(), "Organization name");
        validateText(request.email(), "Email");
        validateText(request.mission(), "Mission");
        validateTags(request.tags());

        repository.findByEmailIgnoreCase(request.email())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Email already exists");
                });

        profile.setOrganizationName(request.organizationName());
        profile.setEmail(request.email());
        profile.setMission(request.mission());
        profile.setTags(new HashSet<>(request.tags()));

        return toResponse(repository.save(profile));
    }

    public OrganizerProfileResponse patch(
            Long id, OrganizerProfilePatchRequest request) {

        OrganizerProfile profile = getProfile(id);

        if (request.organizationName() != null) {
            validateText(request.organizationName(), "Organization name");
            profile.setOrganizationName(request.organizationName());
        }

        if (request.email() != null) {
            validateText(request.email(), "Email");

            repository.findByEmailIgnoreCase(request.email())
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT, "Email already exists");
                    });

            profile.setEmail(request.email());
        }

        if (request.mission() != null) {
            validateText(request.mission(), "Mission");
            profile.setMission(request.mission());
        }

        if (request.tags() != null) {
            validateTags(request.tags());
            profile.setTags(new HashSet<>(request.tags()));
        }

        return toResponse(repository.save(profile));
    }

    public List<OrganizerProfileResponse> searchByTag(String tag) {
        validateText(tag, "Tag");

        return repository.findDistinctByTag(tag).stream()
                .map(this::toResponse)
                .toList();
    }

    private OrganizerProfile getProfile(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Organizer profile not found"));
    }

    private void validateText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, field + " cannot be blank");
        }
    }

    private void validateTags(java.util.Set<String> tags) {
        if (tags == null || tags.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "At least one tag is required");
        }

        if (tags.stream().anyMatch(tag -> tag == null || tag.isBlank())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Tags cannot be blank");
        }
    }

    private OrganizerProfileResponse toResponse(OrganizerProfile profile) {
        return new OrganizerProfileResponse(
                profile.getId(),
                profile.getOrganizationName(),
                profile.getEmail(),
                profile.getMission(),
                new HashSet<>(profile.getTags())
        );
    }
}
