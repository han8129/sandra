package vn.hanu.fit.ati.sandra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateSummaryRequest(
        @NotNull UUID noteId,
        @NotBlank String summary
) {}
