import { ApplicationConfig, provideZoneChangeDetection, ErrorHandler } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, HTTP_INTERCEPTORS } from '@angular/common/http';
import { provideAnimations } from '@angular/platform-browser/animations';

import { routes } from '@route/app.routes';
import { GlobalErrorHandler } from '@core/error/error-handler.service';
import { HttpErrorInterceptor } from '@core/interceptor/http-error.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes),
    provideHttpClient(),
    provideAnimations(), // Required for Material components like snackbar
    // Global error handler for all Angular errors
    { provide: ErrorHandler, useClass: GlobalErrorHandler },
    // Global HTTP interceptor for all HTTP errors
    { provide: HTTP_INTERCEPTORS, useClass: HttpErrorInterceptor, multi: true },
  ]
};
