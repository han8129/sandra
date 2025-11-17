import { Component, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

import { FileMenuComponent } from '@feature/note/component/file-menu/file-menu.component';
import { NoteService } from '@feature/note/data/note.service';
import { Note } from '@feature/note/model/Note';
import { Context } from '@app/shared/model/Context';
import type { Page } from '@shared/model/Pagination';
import { ContextService } from '@app/shared/data/context.service';

@Component({
  selector: 'app-note-index',
  templateUrl: './note-index.component.html',
  imports: [
    FormsModule,
    MatInputModule,
    MatFormFieldModule,
    FileMenuComponent,
    MatSidenavModule,
    MatButtonModule,
    MatIconModule,
  ],
  styleUrls: ['./note-index.component.sass'],
})
export class NoteIndexComponent {
  private noteService = inject(NoteService);
  private contextService = inject(ContextService);
  notes: Note[] = [];
  context = signal<Context>({ id: null, content: '', summary: '' });
  transcription = signal<string>('');

  constructor() {
    this.reloadNotes();
    effect(() => {
      const current = this.context();
      let content = "";

      content += (current.id ) ? `Note ID: ${current.id}` : "";
      content += `Content: ${current.content}`;

      this.contextService.setContent(content);
    });
  }

  onOpen(id: string) {
    this.noteService.get(id).subscribe((n) => {
      if (n)
        this.context.update((oldVal) => ({
          id: n.id,
          content: n.content,
          summary: oldVal.summary,
        }));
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

  onSave() {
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
  }
}
