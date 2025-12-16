import { Injectable, signal, effect, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { firstValueFrom, Observable } from 'rxjs';
import { toSignal } from '@angular/core/rxjs-interop';
import { environment } from '@environments/environment';
import { ControlContext } from '../model/ControlContext';
import { ControlResponse } from '../dto/ControlResponse';

@Injectable({ providedIn: 'root' })
export class ControlService {
  private http = inject(HttpClient);
  private apiUrl = `${environment.apiBaseUrl}/agent/text-control`;

  process(command: string, context: ControlContext): Observable<ControlResponse> {
    const body = { instruction: command, context };
    return this.http.post<any>(this.apiUrl, body);
  }
}
