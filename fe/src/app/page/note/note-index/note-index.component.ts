import { Component, effect, inject, model, signal } from '@angular/core';

import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatButton, MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

import { FileMenuComponent } from '@feature/note/component/file-menu/file-menu.component';
import { NoteService } from '@feature/note/data/note.service';
import { Note } from '@feature/note/model/Note';
import { Context } from '@app/shared/model/Context';
import type { Page } from '@shared/model/Pagination';
import { ContextService } from '@app/shared/data/context.service';
import { VoiceNoteEvent } from '@app/feature/transcription/event/voice-note.event';

@Component({
  selector: 'app-note-index',
  templateUrl: './note-index.component.html',
  imports: [
    MatInputModule,
    MatFormFieldModule,
    FileMenuComponent,
    MatSidenavModule,
    MatIconModule,
    MatButtonModule
  ],
  styleUrls: ['./note-index.component.sass'],
})
export class NoteIndexComponent {
  private noteService = inject(NoteService);
  private contextService = inject(ContextService);
  private transcriptionEvent = inject(VoiceNoteEvent);
  notes: Note[] = [];
  context = model<Context>({ id: null, content: '', summary: '' });

  constructor() {
    this.reloadNotes();

    effect(() => {
      const transcription = this.transcriptionEvent.consume();
      if (!transcription) return;

      const currentContext = this.context();
      const content = currentContext.content
        ? `${currentContext.content} ${transcription}`
        : transcription;

      this.updateContent(content);
    });
  }

  onOpen(id: string) {
    this.noteService.get(id).subscribe((n) => {
      if (n) {
        const current = this.context();
        this.context.set({
          id: n.id,
          content: n.content,
          summary: current.summary,
        });

        this.contextService.setNoteContent(n.content);
        this.contextService.setNoteId(n.id);
      }
    });
  }

  onDelete(id: string) {
    this.noteService.delete(id).subscribe(() => {
      // clear current context
      this.clearContext();
      this.reloadNotes();
    });
  }

  onCreate() {
    this.clearContext();
  }

  onContentChange($event: Event) {
    const target = $event.target as HTMLTextAreaElement;
    this.updateContent(target.value);
  }

  updateContent(value: string) {
    this.context.update((current) => ({ ...current, content: value }));
    this.contextService.setNoteContent(value);
  }

  onSave() {
    if (this.context().id) {
      this.noteService
        .update(this.context().id!, this.context().content)
        .subscribe((note) => {
          this.clearContext();
          this.onOpen(note.id)
        });
      return;
    }
    this.noteService.create(this.context().content).subscribe(() => {
      this.clearContext();
      this.reloadNotes();
    });
  }

  private reloadNotes() {
    this.noteService.getAll().subscribe((p: Page<Note>) => {
      this.notes = p.content || [];
    });
  }

  private clearContext() {
    this.context.set({ id: null, content: '', summary: '' });
    this.contextService.clear();
  }
}
