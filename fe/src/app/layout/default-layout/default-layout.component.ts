import { Component, ElementRef, ViewChild, contentChild, inject, effect, viewChild } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule, MatMenuTrigger } from '@angular/material/menu';
import { MatTabLink, MatTabNav } from '@angular/material/tabs';
import { MatToolbarModule } from '@angular/material/toolbar';

import { TranscriptionService } from '@feature/transcription/data/transcription.service';
@Component({
    selector: 'app-default-layout',
    imports: [
        RouterOutlet,
        MatButtonModule,
        MatIconModule,
        MatMenuModule,
        MatTabLink,
        MatTabNav,
        MatToolbarModule,],
    templateUrl: './default-layout.component.html',
    styleUrl: './default-layout.component.sass'
})
export class DefaultLayoutComponent {
    private menuTrigger = viewChild.required(MatMenuTrigger);
    private transcription = inject(TranscriptionService);
    // Reactive signals
    isRecording = this.transcription.isRecording;
    // content = this.context.currentContext;

    // ------------------------------------------------------------------
    // Menu actions – extend as needed
    // ------------------------------------------------------------------
    // Auto-fill input when transcription arrives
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
        this.menuTrigger().closeMenu();
    }

    private getContextInput(): HTMLTextAreaElement | null {
        return document.querySelector('#context') as HTMLTextAreaElement;
    }
}
