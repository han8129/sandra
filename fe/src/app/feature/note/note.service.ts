// src/app/core/services/note.service.ts
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, throwError} from 'rxjs';
import { environment } from '@environments/environment';

@Injectable({ providedIn: 'root' })
export class NoteService {
    private apiUrl = `${environment.apiBaseUrl}/notes`;
    private http = inject(HttpClient)

  saveNote(transcript: string): Observable<any> {
      // Validate input to prevent empty requests
    if (!transcript || transcript.trim() === '') {
        console.error('Cannot send empty note');
        return throwError(() => new Error('Note text cannot be empty'));
    }
      const headers = new HttpHeaders({
      'Content-Type': 'text/plain',
      'Accept': 'application/json'
    });
      return this.http.post(this.apiUrl, transcript, {
          headers
      });
  }

  summarizeNote(noteId: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/${noteId}/summarize`);
  }
}
