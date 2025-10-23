import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '@environments/environment';

@Injectable({ providedIn: 'root' })
export class ScheduleService {
  private apiUrl = `${environment.apiBaseUrl}/schedules`;
  private http = inject(HttpClient)

  getSchedules(): Observable<any[]> {
    return this.http.get<any[]>(this.apiUrl);
  }

  addSchedule(event: any): Observable<any> {
    return this.http.post(this.apiUrl, event);
  }
}
