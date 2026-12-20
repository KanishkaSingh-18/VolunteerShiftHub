package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.*;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;

@Service
@Transactional
public class VolunteerShiftService {

    private final VolunteerShiftRepository shiftRepository;
    private final OrganizerProfileRepository profileRepository;

    public VolunteerShiftService(
            VolunteerShiftRepository shiftRepository,
            OrganizerProfileRepository profileRepository) {
        this.shiftRepository = shiftRepository;
        this.profileRepository = profileRepository;
    }

    public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {
        validateText(request.title(), "Title");
        validateText(request.description(), "Description");
        validateTags(request.tags());

        OrganizerProfile owner = getOwner(request.ownerId());

        VolunteerShift shift = new VolunteerShift();
        shift.setTitle(request.title());
        shift.setDescription(request.description());
        shift.setTags(new HashSet<>(request.tags()));
        shift.setOwner(owner);

        return toResponse(shiftRepository.save(shift));
    }

    public List<VolunteerShiftResponse> findAll() {
        return shiftRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public VolunteerShiftResponse findById(Long id) {
        return toResponse(getShift(id));
    }

    public VolunteerShiftResponse replace(
            Long id, VolunteerShiftReplaceRequest request) {

        VolunteerShift shift = getShift(id);

        validateText(request.title(), "Title");
        validateText(request.description(), "Description");
        validateTags(request.tags());

        OrganizerProfile owner = getOwner(request.ownerId());

        shift.setTitle(request.title());
        shift.setDescription(request.description());
        shift.setTags(new HashSet<>(request.tags()));
        shift.setOwner(owner);

        return toResponse(shiftRepository.save(shift));
    }

    public VolunteerShiftResponse patch(
            Long id, VolunteerShiftPatchRequest request) {

        VolunteerShift shift = getShift(id);

        if (request.title() != null) {
            validateText(request.title(), "Title");
            shift.setTitle(request.title());
        }

        if (request.description() != null) {
            validateText(request.description(), "Description");
            shift.setDescription(request.description());
        }

        if (request.tags() != null) {
            validateTags(request.tags());
            shift.setTags(new HashSet<>(request.tags()));
        }

        if (request.ownerId() != null) {
            OrganizerProfile owner = getOwner(request.ownerId());
            shift.setOwner(owner);
        }

        return toResponse(shiftRepository.save(shift));
    }

    public List<VolunteerShiftResponse> searchByTag(String tag) {
        validateText(tag, "Tag");

        return shiftRepository.findDistinctByTag(tag).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<VolunteerShiftResponse> findByOwnerId(Long ownerId) {
        getOwner(ownerId);

        return shiftRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private VolunteerShift getShift(Long id) {
        return shiftRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Volunteer shift not found"));
    }

    private OrganizerProfile getOwner(Long ownerId) {
        if (ownerId == null || ownerId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Valid owner ID is required");
        }

        return profileRepository.findById(ownerId)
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

    private VolunteerShiftResponse toResponse(VolunteerShift shift) {
        return new VolunteerShiftResponse(
                shift.getId(),
                shift.getTitle(),
                shift.getDescription(),
                new HashSet<>(shift.getTags()),
                shift.getOwner().getId()
        );
    }
}
