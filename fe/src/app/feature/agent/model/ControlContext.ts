export interface ControlContext {
  noteId: string | null;           // undefined = new note
  noteContent: string;
  scheduleId?: string | null;       // undefined = new schedule
  scheduleTitle: string;
  scheduleTime: string | null;     // ISO string
}