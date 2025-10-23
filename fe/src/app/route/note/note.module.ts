import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Routes } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { VoiceNoteComponent } from '@feature/note/voice-note/voice-note.component';

const routes: Routes = [
  { path: '', component: VoiceNoteComponent }
];

@NgModule({
  declarations: [],
  imports: [
      VoiceNoteComponent,
    CommonModule,
    MatButtonModule,
    RouterModule.forChild(routes)
  ]
})
export class NoteModule {}
