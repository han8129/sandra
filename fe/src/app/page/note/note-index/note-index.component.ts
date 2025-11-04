import { Component } from '@angular/core';
import {VoiceNoteComponent } from '@feature/note/voice-note/voice-note.component';
import {MatSelectModule} from '@angular/material/select';
import {MatInputModule} from '@angular/material/input';
import {MatFormFieldModule} from '@angular/material/form-field';

@Component({
  selector: 'app-note-index',
  imports: [VoiceNoteComponent,
  MatFormFieldModule, MatInputModule, MatSelectModule
],
  templateUrl: './note-index.component.html',
  styleUrl: './note-index.component.sass'
})
export class NoteIndexComponent {

}
