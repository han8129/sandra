// src/app/feature/note/voice-note/voice-note.component.ts
import { Component, output } from '@angular/core';
import { NoteService } from '@feature/note/note.service';
import {MatButton} from '@angular/material/button';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';

@Component({
  selector: 'app-voice-note',
    imports: [
        MatSlideToggleModule,
    ],
  templateUrl: './voice-note.component.html',
  styleUrls: ['./voice-note.component.sass']
})
export class VoiceNoteComponent {
  isRecording = false;
  transcript = '';
  event = output<string>();
  private recognition: any;

  constructor(private noteService: NoteService) {
    this.recognition = new (window as any).webkitSpeechRecognition();
    this.recognition.continuous = true;
    this.recognition.interimResults = true;
    this.recognition.onresult = (event: any) => {
      this.transcript = event.results[0][0].transcript;
      this.event.emit(event.results[0][0].transcript)
    };
  }

  startRecording() {
    this.isRecording = true;
    this.recognition.start();
  }

  stopRecording() {
    this.isRecording = false;
    this.recognition.stop();
    this.noteService.saveNote(this.transcript).subscribe({
      next: (response) => {
        console.log('Note saved:', response);
        this.transcript = '';
      },
      error: (err) => console.error('Error saving note:', err)
    });
  }
}
