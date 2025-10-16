// src/app/feature/note/note.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Routes } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { VoiceNoteComponent } from './voice-note/voice-note.component';

const routes: Routes = [
  { path: '', component: VoiceNoteComponent }
];

@NgModule({
  declarations: [VoiceNoteComponent],
  imports: [
    CommonModule,
    MatButtonModule,
    RouterModule.forChild(routes)
  ]
})
export class NoteModule {}
