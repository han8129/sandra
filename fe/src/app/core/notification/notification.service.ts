import { Injectable, inject } from '@angular/core';
import { MatSnackBar, MatSnackBarConfig } from '@angular/material/snack-bar';

/**
 * Service for managing snackbar notifications using Material Design.
 * Provides centralized notification management across the app.
 */
@Injectable({ providedIn: 'root' })
export class NotificationService {
  private snackBar = inject(MatSnackBar);

  private readonly defaultErrorConfig: MatSnackBarConfig = {
    duration: 5000,
    horizontalPosition: 'end',
    verticalPosition: 'bottom',
    panelClass: ['snackbar-error'],
  };

  private readonly defaultSuccessConfig: MatSnackBarConfig = {
    duration: 3000,
    horizontalPosition: 'end',
    verticalPosition: 'bottom',
    panelClass: ['snackbar-success'],
  };

  private readonly defaultWarningConfig: MatSnackBarConfig = {
    duration: 4000,
    horizontalPosition: 'end',
    verticalPosition: 'bottom',
    panelClass: ['snackbar-warning'],
  };

  private readonly defaultInfoConfig: MatSnackBarConfig = {
    duration: 3000,
    horizontalPosition: 'end',
    verticalPosition: 'bottom',
    panelClass: ['snackbar-info'],
  };

  /**
   * Show an error notification (red)
   */
  showError(message: string, duration?: number): void {
    this.show(message, { ...this.defaultErrorConfig, duration: duration ?? this.defaultErrorConfig.duration });
  }

  /**
   * Show a success notification (green)
   */
  showSuccess(message: string, duration?: number): void {
    this.show(message, { ...this.defaultSuccessConfig, duration: duration ?? this.defaultSuccessConfig.duration });
  }

  /**
   * Show a warning notification (yellow)
   */
  showWarning(message: string, duration?: number): void {
    this.show(message, { ...this.defaultWarningConfig, duration: duration ?? this.defaultWarningConfig.duration });
  }

  /**
   * Show an info notification (blue)
   */
  showInfo(message: string, duration?: number): void {
    this.show(message, { ...this.defaultInfoConfig, duration: duration ?? this.defaultInfoConfig.duration });
  }

  /**
   * Generic show method
   */
  show(message: string, config?: MatSnackBarConfig): void {
    this.snackBar.open(message, 'Close', {
      ...this.defaultInfoConfig,
      ...config,
    });
  }
}
