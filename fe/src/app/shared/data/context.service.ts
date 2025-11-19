import { Injectable, signal } from '@angular/core';
import { ControlContext } from '@app/feature/agent/model/ControlContext';

@Injectable({ providedIn: 'root' })
export class ContextService {
  private _context = signal<ControlContext>({
    noteId: null,
    noteContent: '',
    scheduleId: null,
    scheduleTitle: '',
    scheduleTime: '',
  });
  currentContext = this._context.asReadonly();

  setNoteContent(value: string) {
    this._context.update((current) => ({ ...current, noteContent: value }));
  }

  setNoteId(value: string | null) {
    this._context.update((current) => ({ ...current, noteId: value }));
  }

  setScheduleId(value: string | null) {
    this._context.update((current) => ({ ...current, scheduleId: value }));
  }

  setScheduleTitle(value: string) {
    this._context.update((current) => ({ ...current, scheduleTitle: value }));
  }

  setScheduleTime(value: string) {
    this._context.update((current) => ({ ...current, scheduleTime: value }));
  }

  clear(): void {
    this._context.set({noteId: null, noteContent: '', scheduleId: null, scheduleTitle: '', scheduleTime: ''});
  }
}
