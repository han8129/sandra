import { Injectable, inject } from '@angular/core';
import {
  HttpInterceptor,
  HttpRequest,
  HttpHandler,
  HttpEvent,
  HttpErrorResponse,
} from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { NotificationService } from '@core/notification/notification.service';

/**
 * Global HTTP error interceptor that catches all HTTP errors.
 * Logs and notifies user of failed requests.
 */
@Injectable()
export class HttpErrorInterceptor implements HttpInterceptor {
  private notificationService = inject(NotificationService);

  intercept(
    req: HttpRequest<any>,
    next: HttpHandler
  ): Observable<HttpEvent<any>> {
    return next.handle(req).pipe(
      catchError((error: HttpErrorResponse) => {
        const errorMessage = this.getErrorMessage(error);
        
        console.error('HTTP Error Interceptor:', {
          status: error.status,
          statusText: error.statusText,
          message: errorMessage,
          url: error.url,
        });

        // Show user notification
        this.notificationService.showError(errorMessage);

        // Re-throw the error so other handlers/services can catch it if needed
        return throwError(
          () => new Error(errorMessage || 'An HTTP error occurred')
        );
      })
    );
  }

  private getErrorMessage(error: HttpErrorResponse): string {
    // Check for fields (validation errors)
    if (error.error?.fields && typeof error.error.fields === 'object') {
      const fieldErrors = Object.entries(error.error.fields)
        .map(([field, message]) => `${field}: ${message}`)
        .join(', ');
      if (fieldErrors) {
        return fieldErrors;
      }
    }

    if (error.error?.error) {
      return error.error.error;
    }
    if (error.error?.message) {
      return error.error.message;
    }
    if (error.statusText) {
      return `${error.status}: ${error.statusText}`;
    }
    return 'An HTTP error occurred';
  }
}
