import { Component, effect, inject, model, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';

import { ScheduleService } from '@feature/schedule/data/schedule.service';
import { Schedule } from '@feature/schedule/model/Schedule';
import { Page } from '@shared/model/Pagination';
import { ContextService } from '@app/shared/data/context.service';
import { VoiceNoteEvent } from '@app/feature/transcription/event/voice-note.event';

interface ScheduleContext {
  id: string | null;
  title: string;
  reminderTime: string;
}

@Component({
  selector: 'app-schedule-index',
  templateUrl: './schedule-index.component.html',
  imports: [
    CommonModule,
    FormsModule,
    MatInputModule,
    MatFormFieldModule,
    MatSidenavModule,
    MatButtonModule,
    MatIconModule,
    MatListModule,
    MatDatepickerModule,
    MatNativeDateModule,
  ],
  styleUrl: './schedule-index.component.sass',
})
export class ScheduleIndexComponent {
  private scheduleService = inject(ScheduleService);
  schedules: Schedule[] = [];
  context = model<ScheduleContext>({ id: null, title: '', reminderTime: '' });
  private contextService = inject(ContextService);
  private voiceNoteEvent = inject(VoiceNoteEvent);

  constructor() {
    this.reloadSchedules();

    effect(() => {
      const transcription = this.voiceNoteEvent.consume();
      if (!transcription) return;

      const currentContext = this.context();
      const title = currentContext.title
        ? `${currentContext.title} ${transcription}`
        : transcription;

      this.updateTitle(title);
    });
  }

  onOpen(id: string) {
    this.scheduleService.getById(id).subscribe((s: Schedule) => {
      if (s) {
        const reminderTime =
          s.reminderTime instanceof Date
            ? s.reminderTime.toISOString().slice(0, 16)
            : String(s.reminderTime).slice(0, 16);
        this.context.set({
          id: s.id,
          title: s.title,
          reminderTime,
        });
      }
    });
  }

  onDelete(id: string) {
    this.scheduleService.delete(id).subscribe(() => {
      this.clearContext();
      this.reloadSchedules();
    });
  }

  onCreate() {
    this.clearContext();
  }

  onSave() {
    const { id, title, reminderTime } = this.context();
    if (!title || !reminderTime) return;

    if (id) {
      this.scheduleService
        .update(id, {
          title,
          reminderTime,
        })
        .subscribe((schedule) => {
          this.clearContext();
          this.onOpen(schedule.id);
          this.reloadSchedules();
        });
    } else {
      this.scheduleService
        .create({
          title,
          reminderTime,
        })
        .subscribe(() => {
          this.clearContext();
          this.reloadSchedules();
        });
    }
  }

  onTitleChange($event: Event) {
    const target = $event.target as HTMLInputElement;
    this.updateTitle(target.value);
  }

  onReminderTimeChange($event: Event) {
    const target = $event.target as HTMLInputElement;
    this.updateReminderTime(target.value);
  }

  private updateTitle(value: string) {
    this.context.update((current) => ({ ...current, title: value }));
    this.contextService.setScheduleTitle(value);
  }

  private updateReminderTime(value: string) {
    this.context.update((current) => ({ ...current, reminderTime: value }));
    this.contextService.setScheduleTime(value);
  }

  private reloadSchedules() {
    this.scheduleService.getAll().subscribe((p: Page<Schedule>) => {
      this.schedules = p.content || [];
    });
  }

  private clearContext() {
    this.context.set({ id: null, title: '', reminderTime: '' });
    this.contextService.clear();
  }
}
