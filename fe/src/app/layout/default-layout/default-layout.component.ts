import {
  Component,
  ElementRef,
  viewChild,
  inject,
  effect,
} from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule, MatMenuTrigger } from '@angular/material/menu';
import { MatToolbarModule } from '@angular/material/toolbar';

import { TranscriptionService } from '@feature/transcription/data/transcription.service';
import { ContextService } from '@app/shared/data/context.service';
@Component({
  selector: 'app-default-layout',
  imports: [
    RouterOutlet,
    MatButtonModule,
    MatIconModule,
    MatMenuModule,
    MatToolbarModule,
  ],
  templateUrl: './default-layout.component.html',
  styleUrls: ['./default-layout.component.sass'],
})
export class DefaultLayoutComponent {
  private menuTrigger = viewChild(MatMenuTrigger);
  private transcription = inject(TranscriptionService);
  context = inject(ContextService);

  constructor() {
    effect(() => {
      const input = this.getContextInput();
      const chunks = this.transcription.transcripts();

      if (!input || !chunks.length) return;

      const last = chunks[chunks.length - 1];
      const current = input.value;
      input.value = current ? `${current} ${last}` : last;
    });
  }
  onVoiceNote() {
    if (this.transcription.isRecording()) {
      this.transcription.stop();
    } else {
      this.transcription.start();
    }

    // change button icon
    // disable other option
  }

  onNewSchedule() {
    // change button icon
    // disable other option
    alert('Opening schedule dialog…');
  }

  onResearch() {
    const mt = this.menuTrigger();
    mt?.closeMenu();
  }

  private getContextInput(): HTMLTextAreaElement | null {
    return document.querySelector('#voice-input') as HTMLTextAreaElement;
  }
}
