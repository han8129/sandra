// src/app/services/speech.service.ts
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { BehaviorSubject, Observable, throwError } from 'rxjs';
import { environment } from '@environments/environment';

@Injectable({ providedIn: 'root' })
export class TranscriptionService {
    private apiUrl = `${environment.apiBaseUrl}/transcription`;
    private http = inject(HttpClient);

  private recognition: any;
  private isListening = new BehaviorSubject<boolean>(false);
  isListening$ = this.isListening.asObservable();

  constructor() {
    const SpeechRecognition = (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition;
    if (!SpeechRecognition) {
      console.error('Web Speech API not supported');
      return;
    }

    this.recognition = new SpeechRecognition();
    this.recognition.lang = 'vi-VN';
    this.recognition.continuous = true;
    this.recognition.interimResults = true;

    this.recognition.onresult = (event: any) => {
      let final = '';
      let interim = '';

      for (let i = event.resultIndex; i < event.results.length; i++) {
        const transcript = event.results[i][0].transcript;
        if (event.results[i].isFinal) {
          final += transcript + ' ';
        } else {
          interim += transcript;
        }
      }

      if (final) {
        this.sendToServer(final.trim()); // Optional: send to backend
      }
    };

    this.recognition.onerror = (event: any) => {
      console.error('Speech error:', event.error);
      this.stop();
    };
  }

  start() {
    if (this.recognition) {
      this.recognition.start();
      this.isListening.next(true);
    }
  }

  stop() {
    if (this.recognition) {
      this.recognition.stop();
      this.isListening.next(false);
    }
  }

  private async sendToServer(text: string) {
    try {
      const res = await fetch('/api/transcribe', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ text, lang: 'vi-VN' }),
      });
      const data = await res.json();
      if (data.corrected) {
      }
    } catch (err) {
      console.warn('Server transcription failed, using client result');
    }
  }
}}
