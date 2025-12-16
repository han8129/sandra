import { ErrorHandler, Injectable, inject } from '@angular/core';
import { NotificationService } from '@core/notification/notification.service';

/**
 * Global error handler that catches all Angular errors.
 * Logs to console and shows user notifications.
 */
@Injectable()
export class GlobalErrorHandler implements ErrorHandler {
  private notificationService = inject(NotificationService);

  handleError(error: Error): void {
    console.error('Global Error Handler:', error);

    const message = `An unexpected error occurred: ${error.message}`;
    // Show user notification
    this.notificationService.showError(message);
  }
}

