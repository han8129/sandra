import { Routes } from '@angular/router';
import { ClearContextGuard } from '@app/guard/clear-context.guard';

export const routes: Routes = [
    { path: '', redirectTo: 'notes', pathMatch: 'full' },
    { path: 'notes', canActivate: [ClearContextGuard], loadChildren: () => import('./note/note.module').then(m => m.NoteModule) },
    { path: 'schedules', canActivate: [ClearContextGuard], loadChildren: () => import('./schedule/schedule.module').then(m => m.ScheduleModule) }
];
