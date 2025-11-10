package vn.hanu.fit.ati.sandra.controller;

import vn.hanu.fit.ati.sandra.dto.AgentNoteEditResponse;
import vn.hanu.fit.ati.sandra.dto.AgentScheduleBriefResponse;
import vn.hanu.fit.ati.sandra.dto.VoiceControlResponse;
import vn.hanu.fit.ati.sandra.dto.VoiceControlRequest;
import vn.hanu.fit.ati.sandra.dto.TextControlRequest;
// import vn.hanu.fit.ati.sandra.dto.ControlResponse;
import vn.hanu.fit.ati.sandra.service.AgentService;
import vn.hanu.fit.ati.sandra.service.ControlService;
import vn.hanu.fit.ati.sandra.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.Generation;
import jakarta.validation.Valid;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;
import java.util.Map;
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
    public ControlResponse voiceControl(@Valid @ModelAttribute VoiceControlRequest request) throws IOException {
        var chatResponse = controlService.process(request.audio(), request.context());
        Generation result = chatResponse.getResult();
        String aiMessage = result.getOutput().getText();

        var toolCalls = result.getOutput().getToolCalls();
        var actions = toolCalls.stream()
            .map(call -> {
                    String name = call.name();
                    String args = call.arguments(); // Tool input args

                    return new ToolAction(name, args);
                })
            .toList();

        return new ControlResponse(aiMessage, actions);
    }

    @PostMapping("/text-control")
    public ControlResponse textControl(@Valid @RequestBody TextControlRequest request) throws IOException {
        var chatResponse = controlService.process(request.instruction(), request.context());
        Generation result = chatResponse.getResult();
        String aiMessage = result.getOutput().getText();

        var toolCalls = result.getOutput().getToolCalls();
        var actions = toolCalls.stream()
            .map(call -> {
                    String name = call.name();
                    String args = call.arguments(); // Tool input args

                    return new ToolAction(name, args);
                })
            .toList();

        return new ControlResponse(aiMessage, actions);

    }

    @Autowired
    private AgentService agentService;

    @Autowired
    private NoteService noteService;

    @Autowired
    private ControlService controlService;

    record ControlResponse(String message,
                           List<ToolAction> actions) {}

    record ToolAction(String name,
                      String result) {}
}

