// src/app/components/file-menu.component.ts
import { Component, inject, signal } from '@angular/core';
// import { NoteStoreService } from '../services/note-store.service';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule, MatMenuTrigger } from '@angular/material/menu';
import { MatListModule } from '@angular/material/list';
import type { Note } from '@app/feature/note/model/Note';

@Component({
  selector: 'app-file-menu',
  standalone: true,
  imports: [MatButtonModule, MatIconModule, MatMenuModule, MatListModule],
  templateUrl: './file-menu.component.html',
  styleUrl: './file-menu.component.sass',
})
export class FileMenuComponent {
  // private store = inject(NoteStoreService);
  notes(): Note[] {
    return [];
  };

  // For long-press
  longPressTimer = signal<number | null>(null);
  currentNote = signal<any>(null);

  createNote() {
    const title = prompt('Note title:') || 'Untitled';
    // this.store.add(title);
  }

  openNote(id: string) {
    // const note = this.store.get(id);
    // if (note) {
    //   const input = document.querySelector('#noteInput') as HTMLTextAreaElement;
    //   if (input) input.value = note.content;
    // }
  }

  deleteNote(id: string) {
    if (confirm('Delete note?')) {
      // this.store.delete(id);
    }
  }

  // Touch events
  onTouchStart(event: TouchEvent, note: any, trigger: MatMenuTrigger) {
    event.preventDefault();
    this.currentNote.set(note);

    const timer = window.setTimeout(() => {
      trigger.openMenu();
    }, 500); // 500ms long-press

    this.longPressTimer.set(timer);
  }

  onTouchEnd(event: TouchEvent, trigger: MatMenuTrigger) {
    event.preventDefault();
    const timer = this.longPressTimer();
    if (timer) {
      clearTimeout(timer);
      this.longPressTimer.set(null);
    }
  }

  onTap(note: any) {
    this.openNote(note.id);
  }
}