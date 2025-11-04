package vn.hanu.fit.ati.sandra.controller;

import vn.hanu.fit.ati.sandra.dto.AgentNoteEditResponse;
import vn.hanu.fit.ati.sandra.dto.AgentScheduleBriefResponse;
import vn.hanu.fit.ati.sandra.dto.VoiceControlResponse;
import vn.hanu.fit.ati.sandra.dto.VoiceControlRequest;
import vn.hanu.fit.ati.sandra.dto.TextControlRequest;
import vn.hanu.fit.ati.sandra.service.AgentService;
import vn.hanu.fit.ati.sandra.service.ControlService;
import vn.hanu.fit.ati.sandra.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.time.LocalDateTime;
import java.util.UUID;
import java.io.IOException;

@RestController
@RequestMapping("/api/agent")
public class AgentController {
    @GetMapping("/note-edit/{id}")
    public AgentNoteEditResponse editNote(
                                          @PathVariable UUID id,
                                          @RequestParam String instruction) {
        var note = noteService.getById(id);
        var edit = agentService.editNote(note, instruction);
        var response = new AgentNoteEditResponse(note.getContent(), edit, instruction);
        return response;
    }

    @GetMapping("/schedule/brief")
    public AgentScheduleBriefResponse briefSchedules(
                                                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
                                                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return agentService.briefSchedules(startDate, endDate);
    }

    @PostMapping(value = "/voice-control", consumes = "multipart/form-data")
    public VoiceControlResponse voiceControl(
                                             @Valid @ModelAttribute VoiceControlRequest request) throws IOException {

        return controlService.process(request.audio(), request.context());
    }

    @PostMapping("/text-control")
    public VoiceControlResponse textControl(
                                             @Valid @RequestBody TextControlRequest request) throws IOException {

        return controlService.process(request.instruction(), request.context());
    }

    @Autowired
    private AgentService agentService;

    @Autowired
    private NoteService noteService;

    @Autowired
    private ControlService controlService;
}
