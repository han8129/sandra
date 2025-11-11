import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class ContextService {
  private contextSubject = new BehaviorSubject<Context>({id: null, content: "", summary: ""});
  currentContext$ = this.contextSubject.asObservable();

  // Set or update the current note
  setContent(value: string) {
    const current = this.contextSubject.value;
    const newValue = ({
        id: current.id,
        content: value,
        summary: current.summary
    })

    this.contextSubject.next(newValue);
  }

  setId(value?: string) {
    const current = this.contextSubject.value;
    const newValue = ({
        id: value,
        content: current.content,
        summary: current.summary
    })

    this.contextSubject.next(newValue);
  }

    setSummary(value: string) {
        const current = this.contextSubject.value;
        const newValue = ({
            id: current.id,
            content: current.content,
            summary: value
        })

        this.contextSubject.next(newValue);
    }

  // Append to current note
  append(text: string) {
    const current = this.contextSubject.value;
    const newValue = ({
        id: current.id,
        content: `${current.content} ${text}`,
        summary: current.summary
    })
    this.contextSubject.next(newValue);
  }

  clear(): void {
    this.contextSubject.next({id: null, content: "", summary: ""});
  }

  getCurrent() {
    return this.contextSubject.value;
  }
}
