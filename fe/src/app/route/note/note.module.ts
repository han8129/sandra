import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Routes } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
    import { NoteIndexComponent } from '@page/note/note-index/note-index.component';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule } from '@angular/common/http';
import { FormsModule } from '@angular/forms';

const routes: Routes = [
  { path: '', component: NoteIndexComponent }
];

@NgModule({
  declarations: [],
  imports: [
      NoteIndexComponent,
      FormsModule,
      HttpClientModule,
      CommonModule,
      MatButtonModule,
      RouterModule.forChild(routes)
  ]
})
export class NoteModule {}
