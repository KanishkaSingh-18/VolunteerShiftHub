package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.Set;

public record OrganizerProfileReplaceRequest(
        @NotBlank String organizationName,
        @NotBlank @Email String email,
        @NotBlank String mission,
        @NotEmpty Set<String> tags
) {}