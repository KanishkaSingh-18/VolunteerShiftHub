package edu.sst.volunteershifthub.dto;

import java.util.Set;
import jakarta.validation.constraints.Email;

public record OrganizerProfilePatchRequest(
        String organizationName,
        @Email String email,
        String mission,
        Set<String> tags
) {}