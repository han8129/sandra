import { Routes } from '@angular/router';

export const routes: Routes = [
    { path: '', redirectTo: '/notes', pathMatch: 'full' },
    { path: 'notes', loadComponent: () => import('@feature/note/voice-note/voice-note.component').then(m => m.VoiceNoteComponent) }
];
