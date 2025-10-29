import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Routes } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
    import { NoteIndexComponent } from '@page/note/note-index/note-index.component';

const routes: Routes = [
  { path: '', component: NoteIndexComponent }
];

@NgModule({
  declarations: [],
  imports: [
      NoteIndexComponent,
    CommonModule,
    MatButtonModule,
    RouterModule.forChild(routes)
  ]
})
export class NoteModule {}
