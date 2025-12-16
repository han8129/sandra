export interface ApiError {
    timestamp: Date;
    fields: Record<string, any>;
    error: string
}