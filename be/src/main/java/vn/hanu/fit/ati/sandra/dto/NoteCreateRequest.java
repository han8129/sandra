// src/main/java/vn/hanu/fit/ati/sandra/dto/NoteCreateRequest.java
package vn.hanu.fit.ati.sandra.dto;

import jakarta.validation.constraints.NotBlank;

public record NoteCreateRequest(
        @NotBlank(message = "Note content cannot be blank") String content
) {}
