package vn.hanu.fit.ati.sandra.service;

//import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import vn.hanu.fit.ati.sandra.entity.Note;
import vn.hanu.fit.ati.sandra.repository.NoteRepository;
import org.springframework.stereotype.Service;

@Service
public class NoteService {
//    @Autowired
//    private ChatModel model;
    @Autowired
    private NoteRepository noteRepository;

    public Note saveAndSummarizeNote(String text) {
        String prompt = "Summarize the following voice note in 50 words or less, focusing on key action items: " + text;
//        String summary = model.call(prompt);
        Note note = new Note();
        note.setOriginalText(text);
        note.setSummary(text + prompt);
        return noteRepository.save(note);
    }

    public String queryNotes(String query) {
        StringBuilder context = new StringBuilder();
        noteRepository.findAll().forEach(note ->
                context.append(note.getOriginalText()).append("\n"));
        String prompt = "Based on personal notes: " + context + "\nAnswer: " + query;
        return prompt;
    }
}
