import { Routes } from '@angular/router';

export const routes: Routes = [
    { path: '', redirectTo: 'notes', pathMatch: 'full' },
    { path: 'notes', loadChildren: () => import('./note/note.module').then(m => m.NoteModule) },
    { path: 'schedules', loadChildren: () => import('./schedule/schedule.module').then(m => m.ScheduleModule) }
];
