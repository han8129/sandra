// src/app/services/transcription.service.ts
import { Injectable, signal, effect, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { toSignal } from '@angular/core/rxjs-interop';
import { environment } from '@environments/environment';

interface TranscribeResponse {
    transcription: string;
    error: string | null;
}

@Injectable({ providedIn: 'root' })
export class TranscriptionService {
    private http = inject(HttpClient);
    private apiUrl = `${environment.apiBaseUrl}/transcribe`;


    // Reactive state
    private _isRecording = signal(false);
    isRecording = this._isRecording.asReadonly();

    private _transcripts = signal<string[]>([]);
    transcripts = this._transcripts.asReadonly();

    private mediaRecorder?: MediaRecorder;
    private audioChunks: Blob[] = [];
    private recognition?: any;

    // ------------------------------------------------------------------
    // Public API
    // ------------------------------------------------------------------
    async start(): Promise<void> {
        if (this._isRecording()) return;

        if (this.supportsSpeechRecognition()) {
            this.startWebSpeech();
        } else {
            await this.startAudioRecording();
        }
    }

    stop(): void {
        if (this.recognition) this.recognition.stop();
        if (this.mediaRecorder) this.mediaRecorder.stop();
        this._isRecording.set(false);
    }

    // ------------------------------------------------------------------
    // 1. Web Speech API
    // ------------------------------------------------------------------
    private supportsSpeechRecognition(): boolean {
        return !!(window as any).SpeechRecognition || !!(window as any).webkitSpeechRecognition;
    }

    private startWebSpeech(): void {
        const SpeechRecognition = (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition;
        this.recognition = new SpeechRecognition();
        this.recognition.continuous = true;
        this.recognition.interimResults = false;

        this.recognition.onresult = (event: any) => {
            for (let i = event.resultIndex; i < event.results.length; i++) {
                if (event.results[i].isFinal) {
                    const text = event.results[i][0].transcript.trim();
                    this._transcripts.update(arr => [...arr, text]);
                }
            }
        };

        this.recognition.onerror = () => this.stop();
        this.recognition.onend = () => this._isRecording.set(false);

        this.recognition.start();
        this._isRecording.set(true);
    }

    // ------------------------------------------------------------------
    // 2. Fallback: .wav → /api/transcribe
    // ------------------------------------------------------------------
    private async startAudioRecording(): Promise<void> {
        try {
            if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
                alert('Trình duyệt không hỗ trợ microphone.');
                return;
            }

            const stream = await navigator.mediaDevices.getUserMedia({ audio: true });

            // Pick a MIME type supported by the browser. Many browsers do not support
            // 'audio/wav' for MediaRecorder and the constructor will throw — that is
            // why we were always falling into the catch block.
            let mimeType: string | undefined;
            try {
                if (typeof (MediaRecorder as any).isTypeSupported === 'function') {
                    const candidates = [
                        'audio/webm;codecs=opus',
                        'audio/webm',
                        'audio/ogg;codecs=opus',
                        'audio/ogg',
                        'audio/wav'
                    ];
                    for (const t of candidates) {
                        if ((MediaRecorder as any).isTypeSupported(t)) {
                            mimeType = t;
                            break;
                        }
                    }
                }
            } catch (e) {
                // ignore and let mimeType be undefined
            }

            // Construct MediaRecorder without an unsupported mimeType to avoid throwing
            this.audioChunks = [];
            try {
                this.mediaRecorder = mimeType ? new MediaRecorder(stream, { mimeType }) : new MediaRecorder(stream);
            } catch (err) {
                // If constructor still throws, log and inform user
                console.error('MediaRecorder construction failed:', err);
                alert('Trình duyệt không hỗ trợ ghi âm qua MediaRecorder.');
                stream.getTracks().forEach(t => t.stop());
                return;
            }

            this.mediaRecorder.ondataavailable = (e: BlobEvent) => {
                if (e.data && e.data.size > 0) this.audioChunks.push(e.data);
            };
            this.mediaRecorder.onstop = async () => {
                const blob = new Blob(this.audioChunks, { type: mimeType || 'application/octet-stream' });
                this.audioChunks = [];
                await this.sendToServer(blob);
                stream.getTracks().forEach(t => t.stop());
            };

            this.mediaRecorder.start();
            this._isRecording.set(true);
        } catch (err) {
            console.error('startAudioRecording error:', err);
            alert('Không thể truy cập micro');
        }
    }

    private async sendToServer(blob: Blob): Promise<void> {
        const form = new FormData();
        form.append('audio', blob, 'recording.wav');

        const res = await firstValueFrom(this.http.post<TranscribeResponse>(this.apiUrl, form));
        if (res?.transcription) {
            this._transcripts.set([res.transcription]);
        }
    }
}
