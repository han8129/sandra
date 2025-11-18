import { Injectable, signal, effect, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { toSignal } from '@angular/core/rxjs-interop';
import { environment } from '@environments/environment';

interface TranscribeResponse {
  transcription: string;
  error: string | null;
}

@Injectable({ providedIn: 'root' })
export class ControlService {
  private http = inject(HttpClient);
  private apiUrl = `${environment.apiBaseUrl}/agent/text-control`;

  process(command: string, context: string): Promise<any> {
    const body = { instruction: command, context };
    return firstValueFrom(this.http.post<any>(this.apiUrl, body));
  }
}
