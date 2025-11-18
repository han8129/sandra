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
import { TranscriptionEvent } from '@app/feature/transcription/event/transcription.event';
import { NotificationService } from '@app/core/notification/notification.service';
import { ControlService } from '@app/feature/control/data/control.service';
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
  private transcriptionEvent = inject(TranscriptionEvent);
  private context = inject(ContextService);
  private notification = inject(NotificationService);
  private control = inject(ControlService);

  constructor() {
    effect(() => {
      const chunks = this.transcription.transcripts();

      if (!chunks.length) return;

      const last = chunks[chunks.length - 1];
      this.transcriptionEvent.emit(last);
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

  onVoiceControl() {
    // change button icon
    // disable other option
    alert('Opening schedule dialog…');
  }

  onChat() {
    const intstruction = prompt('Enter your message:') ?? "";

    this.notification.showInfo('Message sent: ' + intstruction);
    this.control.process(intstruction, this.context.currentContext().content);
  }
}
