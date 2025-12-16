import {
  Component,
  ViewChild,
  TemplateRef,
  inject,
  effect,
  signal,
} from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule, MatMenuTrigger } from '@angular/material/menu';
import { MatToolbarModule } from '@angular/material/toolbar';
import {
  MatDialog,
  MatDialogModule,
  MatDialogRef,
} from '@angular/material/dialog';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';

import { TranscriptionService } from '@feature/transcription/data/transcription.service';
import { ContextService } from '@app/shared/data/context.service';
import { VoiceNoteEvent } from '@app/feature/transcription/event/voice-note.event';
import { NotificationService } from '@app/core/notification/notification.service';
import { ControlService } from '@app/feature/agent/data/control.service';
import { Observable } from 'rxjs';
@Component({
  selector: 'app-default-layout',
  imports: [
    RouterOutlet,
    MatButtonModule,
    MatIconModule,
    MatMenuModule,
    MatToolbarModule,
    MatInputModule,
    MatFormFieldModule,
    MatDialogModule,
  ],
  templateUrl: './default-layout.component.html',
  styleUrls: ['./default-layout.component.sass'],
})
export class DefaultLayoutComponent {
  private transcription = inject(TranscriptionService);
  private voiceNoteEvent = inject(VoiceNoteEvent);
  private context = inject(ContextService);
  private notification = inject(NotificationService);
  private control = inject(ControlService);
  private dialog = inject(MatDialog);
  @ViewChild('confirmDialog') confirmDialog!: TemplateRef<any>;
  @ViewChild('chatDialog') chatDialog!: TemplateRef<any>;
  @ViewChild('recordingDialog') recordingDialog!: TemplateRef<any>;
  private currentDialogRef?: MatDialogRef<any>;
  recordingDialogRef?: MatDialogRef<any>;
  isRecording = () => this.transcription.isRecording();
  isVoiceControl = false;

  constructor() {
    effect(() => {
      const chunks = this.transcription.transcripts();

      if (!chunks.length) return;

      const last = chunks[chunks.length - 1];
      if (this.isVoiceControl) {
        this.openConfirmDialog(`Did you say: "${last}" ?`).subscribe(
          (result) => {
            this.isVoiceControl = false;
            if (!result) return;

            this.processIntrsuction(last);
          }
        );
      } else {
        this.voiceNoteEvent.emit(last);
      }
    });
  }
  onVoiceNote() {
    if (!this.transcription.isRecording()) {
      this.transcription.start();
      this.openRecordingDialog();
    }
  }

  stopRecording() {
    this.transcription.stop();
    if (this.recordingDialogRef) {
      this.recordingDialogRef.close();
    }
  }

  onVoiceControl() {
    this.isVoiceControl = true;
    if (!this.transcription.isRecording()) {
      this.transcription.start();
      this.openRecordingDialog();
    }
  }

  onChat() {
    (async () => {
      const instruction = await this.openChatDialog();
      if (!instruction) return;
      this.processIntrsuction(instruction);
    })();
  }
  private openConfirmDialog(message: string): Observable<any> {
    this.currentDialogRef = this.dialog.open(this.confirmDialog, {
      data: { message },
    });

    return this.currentDialogRef!.afterClosed();
  }

  private openChatDialog(initial = ''): Promise<string | null> {
    this.currentDialogRef = this.dialog.open(this.chatDialog, {
      data: { message: initial },
    });

    return new Promise((resolve) => {
      this.currentDialogRef!.afterClosed().subscribe((result) => {
        if (result === null || result === undefined || result === '')
          resolve(null);
        else resolve(String(result));
      });
    });
  }

  closeDialog(result: any) {
    if (this.currentDialogRef) {
      this.currentDialogRef.close(result);
    }
  }

  private openRecordingDialog() {
    this.recordingDialogRef = this.dialog.open(this.recordingDialog, {
      disableClose: true,
      backdropClass: 'recording-backdrop',
    });
  }

  private async processIntrsuction(instruction: string) {
    this.notification.showInfo('Message sent: ' + instruction);
    this.control.process(instruction, this.context.currentContext()).subscribe({
      next: (response) => {
        this.notification.showInfo('Response: ' + response.message);
      },
      error: (err) => {
        this.notification.showError('Error: ' + err.message);
      },
    });
  }
}
