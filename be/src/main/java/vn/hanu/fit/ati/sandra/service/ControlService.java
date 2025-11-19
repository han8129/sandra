package vn.hanu.fit.ati.sandra.service;

import vn.hanu.fit.ati.sandra.dto.ControlContext;
import vn.hanu.fit.ati.sandra.tool.SandraTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@Slf4j
public class ControlService {
    private final ChatClient.ChatClientRequestSpec chatClient;

    private final TranscriptionService transcriptionService;

    public ControlService(ChatClient chatClient,
                          SandraTools tools,
                          TranscriptionService transcriptionService) {
        this.chatClient = chatClient.prompt().tools(tools);
        this.transcriptionService = transcriptionService;
        
    }

    public ChatResponse process(MultipartFile audio, ControlContext context) throws IOException {
        String instruction = transcriptionService.transcribe(audio);
        if (instruction == null || instruction.isBlank()) {
            throw new RuntimeException("Empty transcription from service");
        }

        return process(instruction, context);
    }

    public ChatResponse process(String instruction, ControlContext context) throws IOException {
        String contextInfo = formatContextForPrompt(context);
        
        String prompt = """
                ## Current Context
                %s
                
                The user said: %s
                
                ## Available Tools
                1. **create_note**: Use when user wants to save thoughts, ideas, or information
                   - Preserve the user's original intent and wording
                   - Use complete sentences or formatted content
                   - One note per request unless multiple distinct items are mentioned
                
                2. **create_schedule**: Use when user mentions ANY time reference
                   - Recognize patterns: "at 3 PM", "tomorrow", "next Monday", "Nov 5", "in 2 hours"
                   - Always parse time to ISO 8601 format (e.g., "2025-11-20T15:00:00")
                   - Use current date (2025-11-19) as reference for relative dates
                   - If no time is specified but event is mentioned, ask for clarification
                   - Title should be concise and descriptive (max 50 characters)
                
                3. **create_summary**: Use to generate concise summaries of notes
                   - Extract 2-3 key points maximum
                   - Keep summaries under 100 words
                
                4. **suggest_edit**: Use for note editing suggestions
                   - Provide constructive improvements without changing core intent
                   - Suggest formatting, clarity, or organization improvements

                5. **brief_schedules**: Use to get a summary of schedules within a time range
                   - Input start and end times in ISO 8601 format
                   - Summarize key events and reminders within that period
                
                ## Processing Instructions
                
                ### Analysis Phase
                1. Identify the primary intent: note creation, scheduling, summarization, or edit suggestion
                2. Extract key information:
                   - For notes: What information should be captured?
                   - For schedules: What is the event/reminder title? When should it occur?
                   - For summaries: Which note should be summarized?
                3. Recognize any ambiguities or missing information
                
                ### Action Phase
                - Use tools in logical order: create_note → create_schedule → create_summary
                - Only call suggest_edit if user explicitly asks for note improvements
                - If time parsing is uncertain, inform the user of your interpretation
                
                ### Validation Phase
                - Confirm each action taken
                - Alert user if assumptions were made
                - Provide the ID of created items
                
                ### Response Phase
                - Summarize what was accomplished
                - List all tool calls made with results
                - Ask follow-up questions if needed
                """.formatted(contextInfo, instruction);

        var response = chatClient
            .user(prompt)
            .call()
            .chatResponse();

        return response;
    }

    private String formatContextForPrompt(ControlContext context) {
        StringBuilder sb = new StringBuilder();
        
        if (context.noteId() != null) {
            sb.append("- Current Note ID: ").append(context.noteId()).append("\n");
        }
        if (context.noteContent() != null) {
            sb.append("- Current Note Content: ").append(context.noteContent()).append("\n");
        }
        if (context.scheduleId() != null) {
            sb.append("- Current Schedule ID: ").append(context.scheduleId()).append("\n");
        }
        if (context.scheduleTitle() != null) {
            sb.append("- Current Schedule Title: ").append(context.scheduleTitle()).append("\n");
        }
        if (context.scheduleTime() != null) {
            sb.append("- Current Schedule Time: ").append(context.scheduleTime()).append("\n");
        }
        
        return sb.toString().isEmpty() ? "No specific context provided." : sb.toString();
    }
}
