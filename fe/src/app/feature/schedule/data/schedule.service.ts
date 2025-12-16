import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@environments/environment';
import { Schedule } from '@feature/schedule/model/Schedule';
import { Page } from '@shared/model/Pagination';

export interface ScheduleCreateRequest {
  title: string;
  reminderTime: string;
}

export interface ScheduleUpdateRequest {
  title: string;
  reminderTime: string;
}

@Injectable({ providedIn: 'root' })
export class ScheduleService {
  private apiUrl = `${environment.apiBaseUrl}/schedules`;
  private http = inject(HttpClient);

  getAll(page = 0, size = 10): Observable<Page<Schedule>> {
    return this.http.get<Page<Schedule>>(`${this.apiUrl}?page=${page}&size=${size}`);
  }

  create(req: ScheduleCreateRequest): Observable<Schedule> {
    return this.http.post<Schedule>(this.apiUrl, req);
  }

  getById(id: string): Observable<Schedule> {
    return this.http.get<Schedule>(`${this.apiUrl}/${id}`);
  }

  update(id: string, req: ScheduleUpdateRequest): Observable<Schedule> {
    return this.http.put<Schedule>(`${this.apiUrl}/${id}`, req);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
