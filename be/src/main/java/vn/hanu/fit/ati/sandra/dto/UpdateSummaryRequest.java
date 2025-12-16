package vn.hanu.fit.ati.sandra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateSummaryRequest(
        @NotBlank(message = "Summary text cannot be blank")
        @Size(max = 2000, message = "Summary must not exceed 2000 characters")
        String summary
) {}
