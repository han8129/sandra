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
import { ApiError } from '@core/model/ApiError';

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
        // Convert timestamp string to Date if present
        const body = error.error;
        if (body && body.timestamp && body.fields && body.error) {
          error.error.timestamp = new Date(error.error.timestamp);

          const errorMessage = this.getErrorMessage(error.error as ApiError);

          console.error('HTTP Error Interceptor:', {
            status: error.status,
            statusText: error.statusText,
            message: errorMessage,
            url: error.url,
          });

          this.notificationService.showError(errorMessage);
        }

        return throwError(() => error);
      })
    );
  }

  private getErrorMessage(error: ApiError): string {
    // get validation field errors
    const fieldErrors = Object.entries(error.fields)
      .map(([field, messages]) => `${field}: ${messages}`)
      .join('; ');
    return `Request failed due to validation errors: ${fieldErrors}`;
  }
}
