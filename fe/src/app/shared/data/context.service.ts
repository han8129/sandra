import { Injectable, signal } from '@angular/core';
import type { Context } from '@shared/model/Context';

@Injectable({ providedIn: 'root' })
export class ContextService {
    private _context = signal<Context>({id: null, content: "", summary: ""});
    currentContext = this._context.asReadonly();

    // Set or update the current note
    setContent(value: string) {
        const current = this._context();
        const newValue = ({
            id: current.id,
            content: value,
            summary: current.summary
        })

        this._context.set(newValue);
    }

    setId(value: string | null) {
        const current = this._context();
        const newValue = ({
            id: value,
            content: current.content,
            summary: current.summary
        })

        this._context.set(newValue);
    }

    setSummary(value: string) {
        const current = this._context();
        const newValue = ({
            id: current.id,
            content: current.content,
            summary: value
        })

        this._context.set(newValue);
    }

    // Append to current note
    append(text: string) {
        const current = this._context();
        const newValue = ({
            id: current.id,
            content: `${current.content} ${text}`,
            summary: current.summary
        })
        this._context.set(newValue);
    }

    clear(): void {
        this._context.set({id: null, content: "", summary: ""});
    }
}
