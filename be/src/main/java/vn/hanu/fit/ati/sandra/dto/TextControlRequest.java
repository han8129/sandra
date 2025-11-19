package vn.hanu.fit.ati.sandra.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;

public record TextControlRequest(
        @NotNull(message = "Instruction is required")
        String instruction,

        @NotNull(message = "Context is required for action routing")
        @Valid
        ControlContext context
) {}
