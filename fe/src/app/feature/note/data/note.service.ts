// src/app/core/services/note.service.ts
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable, throwError} from 'rxjs';
import { environment } from '@environments/environment';
import { Note } from '@feature/note/model/Note';

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

@Injectable({ providedIn: 'root' })
export class NoteService {
    private apiUrl = `${environment.apiBaseUrl}/notes`;
    private http = inject(HttpClient)

  

  // Create (keeps previous name for compatibility)
  saveNote(transcript: string): Observable<any> {
      // Validate input to prevent empty requests
    if (!transcript || transcript.trim() === '') {
        console.error('Cannot send empty note');
        return throwError(() => new Error('Note text cannot be empty'));
    }

    const body = { content: transcript };
    const headers = new HttpHeaders({
      'Content-Type': 'application/json',
      'Accept': 'application/json'
    });

    return this.http.post(this.apiUrl, body, { headers });
  }

  // Map: GET /api/notes?page=0&size=10
  getAll(page = 0, size = 10): Observable<Page<Note>> {
    const params = new HttpParams()
      .set('page', String(page))
      .set('size', String(size));

    return this.http.get<Page<Note>>(this.apiUrl, { params });
  }

  // Map: POST /api/notes
  create(content: string): Observable<Note> {
    return this.http.post<Note>(this.apiUrl, { content });
  }

  // Map: GET /api/notes/{id}
  get(id: string): Observable<Note> {
    return this.http.get<Note>(`${this.apiUrl}/${id}`);
  }

  // Map: PUT /api/notes/{id}
  update(id: string, content: string): Observable<Note> {
    return this.http.put<Note>(`${this.apiUrl}/${id}`, { content });
  }

  // Map: DELETE /api/notes/{id}
  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
