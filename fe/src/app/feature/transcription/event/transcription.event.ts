// angular service class that provoide a singnal to notify when a transcription event occurs
import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class TranscriptionEvent {
  private state = signal<string | null>(null);

  emit(value: string | null): void {
    this.state.set(value);
  }

  consume(): string | null {
    const value = this.state();
    this.state.set(null);
    return value;
  }
}
