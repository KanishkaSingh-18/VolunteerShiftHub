package edu.sst.volunteershifthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Set;

public record VolunteerShiftReplaceRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotEmpty Set<String> tags,
        @NotNull @Positive Long ownerId
) {}