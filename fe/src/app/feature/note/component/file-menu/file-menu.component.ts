// src/app/components/file-menu.component.ts
import { Component, input, signal, output } from '@angular/core';
// import { NoteStoreService } from '../services/note-store.service';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule, MatMenuTrigger } from '@angular/material/menu';
import { MatListModule } from '@angular/material/list';
import type { Note } from '@app/feature/note/model/Note';
import { SlicePipe } from '@angular/common';

@Component({
  selector: 'app-file-menu',
  standalone: true,
  imports: [
    MatButtonModule,
    MatIconModule,
    MatMenuModule,
    MatListModule,
    SlicePipe
],
  templateUrl: './file-menu.component.html',
  styleUrls: ['./file-menu.component.sass'],
})
export class FileMenuComponent {
  notes = input<Note[]>([]);

  openNote = output<string>();
  deleteNote = output<string>();
  createNote = output<void>();

  // For long-press
  longPressTimer = signal<number | null>(null);
  currentNote = signal<any>(null);

  onCreateNote() {
    this.createNote.emit();
  }

  // Emitters
  emitOpenNote(id: string) {
    this.openNote.emit(id);
  }

  emitDeleteNote(id: string) {
    if (confirm('Delete note?')) {
      this.deleteNote.emit(id);
    }
  }

  // Touch events
  onTouchStart(event: Event, note: any, trigger: MatMenuTrigger) {}

  onTouchEnd(event: TouchEvent, trigger: MatMenuTrigger) {
    event.preventDefault();
    const timer = this.longPressTimer();
    if (timer) {
      clearTimeout(timer);
      this.longPressTimer.set(null);
    }
  }

  onTap(event: Event, note: Note, trigger: MatMenuTrigger) {
    this.currentNote.set(note);

    trigger.openMenu();
  }
}
