import { Component } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';

import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatButtonModule } from '@angular/material/button';
import {MatIconModule} from '@angular/material/icon';


import { FileMenuComponent } from '@feature/note/component/file-menu/file-menu.component';

@Component({
  selector: 'app-note-index',
  templateUrl: './note-index.component.html',
  imports: [
    FormsModule,
    MatInputModule,
    MatFormFieldModule,
    FileMenuComponent,
    MatSidenavModule,
    MatButtonModule,
    MatIconModule
  ],
  styleUrls: ['./note-index.component.sass'],
})
export class NoteIndexComponent {
  context = '';
  isRecording = false;
  mediaRecorder: MediaRecorder | null = null;
  audioChunks: Blob[] = [];

  constructor(private http: HttpClient) {}

  async startRecording() {
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      this.mediaRecorder = new MediaRecorder(stream);
      this.audioChunks = [];

      this.mediaRecorder.ondataavailable = (event) => {
        this.audioChunks.push(event.data);
      };

      this.mediaRecorder.onstop = () => {
        const audioBlob = new Blob(this.audioChunks, { type: 'audio/webm' });
        this.sendAudio(audioBlob);
      };

      this.mediaRecorder.start();
      this.isRecording = true;
    } catch (err) {
      alert('Microphone access denied or unavailable.');
      console.error(err);
    }
  }

  stopRecording() {
    if (this.mediaRecorder && this.isRecording) {
      this.mediaRecorder.stop();
      this.mediaRecorder.stream.getTracks().forEach((track) => track.stop());
      this.isRecording = false;
    }
  }

  sendAudio(audioBlob: Blob) {
    const formData = new FormData();
    formData.append('audio', audioBlob, 'recording.webm');
    formData.append('context', this.context);

    this.http
      .post('http://localhost:8080/api/agent/voice-control', formData)
      .subscribe({
        next: (response) => {
          console.log('Upload successful', response);
          alert('Voice note sent successfully!');
        },
        error: (err) => {
          console.error('Upload failed', err);
          alert('Failed to send voice note.');
        },
      });
  }
}
