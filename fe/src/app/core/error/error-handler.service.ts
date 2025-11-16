import { ErrorHandler, Injectable, inject } from '@angular/core';
import { NotificationService } from '@core/notification/notification.service';

/**
 * Global error handler that catches all Angular errors.
 * Logs to console and shows user notifications.
 */
@Injectable()
export class GlobalErrorHandler implements ErrorHandler {
  private notificationService = inject(NotificationService);

  handleError(error: Error | any): void {
    console.error('Global Error Handler:', error);

    // Extract error message
    const errorMessage = this.getErrorMessage(error);
    
    // Log details
    console.error('Error Details:', {
      message: errorMessage,
      stack: error?.stack,
      context: error?.context,
    });

    // Show user notification
    this.notificationService.showError(errorMessage);

    // TODO: Send to error logging service (Sentry, LogRocket, etc.)
    // const loggingService = inject(LoggingService);
    // loggingService.captureException(error);
  }

  private getErrorMessage(error: any): string {
    // Check for fields (validation errors)
    if (error?.error?.fields && typeof error.error.fields === 'object') {
      const fieldErrors = Object.entries(error.error.fields)
        .map(([field, message]) => `${field}: ${message}`)
        .join(', ');
      if (fieldErrors) {
        return fieldErrors;
      }
    }

    if (error instanceof Error) {
      return error.message;
    }
    if (typeof error === 'string') {
      return error;
    }
    if (error?.error?.error) {
      return error.error.error;
    }
    if (error?.error?.message) {
      return error.error.message;
    }
    if (error?.message) {
      return error.message;
    }
    return 'An unexpected error occurred';
  }
}

