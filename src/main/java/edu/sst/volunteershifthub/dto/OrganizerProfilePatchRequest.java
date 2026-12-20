package edu.sst.volunteershifthub.dto;

import java.util.Set;

public record OrganizerProfilePatchRequest(
        String organizationName,
        String email,
        String mission,
        Set<String> tags
) {}