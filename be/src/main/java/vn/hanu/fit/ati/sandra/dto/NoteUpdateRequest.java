package vn.hanu.fit.ati.sandra.dto;

import jakarta.validation.constraints.NotBlank;

public record NoteUpdateRequest(
        @NotBlank(message = "Note content cannot be blank") String content
) {}
