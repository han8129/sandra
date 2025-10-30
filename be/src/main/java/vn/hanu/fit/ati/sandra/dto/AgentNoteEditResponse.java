package vn.hanu.fit.ati.sandra.dto;

public record AgentNoteEditResponse(
        String originalContent,
        String editedContent,
        String instruction
) {}
