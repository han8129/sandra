// src/app/core/services/note.service.ts
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@environments/environment';

@Injectable({ providedIn: 'root' })
export class NoteService {
    private apiUrl = `${environment.apiBaseUrl}/notes`;
    private http = inject(HttpClient)

  saveNote(transcript: string): Observable<any> {
    return this.http.post(this.apiUrl, { content: transcript });
  }

  summarizeNote(noteId: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/${noteId}/summarize`);
  }
}
