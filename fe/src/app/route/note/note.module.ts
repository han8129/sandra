import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Routes } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { NoteIndexComponent } from '@page/note/note-index/note-index.component';
import { FormsModule } from '@angular/forms';

const routes: Routes = [{ path: '', component: NoteIndexComponent }];

@NgModule({
  declarations: [],
  imports: [
    NoteIndexComponent,
    FormsModule,
    CommonModule,
    MatButtonModule,
    RouterModule.forChild(routes),
  ],
})
export class NoteModule {}
