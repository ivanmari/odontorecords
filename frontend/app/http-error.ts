import { HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';

export interface ApiError extends Error {
  status: number;
  statusText: string;
  url: string | null;
  body: any;
}

function messageFor(error: HttpErrorResponse): string {
  if (error.status === 0) {
    return 'Cannot reach the server. Please check your connection.';
  }
  const body = error.error;
  if (body && typeof body === 'object' && typeof body.message === 'string' && body.message) {
    return body.message;
  }
  if (typeof body === 'string' && body) {
    return body;
  }
  return `${error.status} - ${error.statusText}`;
}

export function toApiError(error: any): ApiError {
  const isHttpError = error instanceof HttpErrorResponse;
  const message = isHttpError ? messageFor(error) : (error && error.message) || 'Unexpected error';

  const apiError = new Error(message) as ApiError;
  apiError.name = 'ApiError';
  apiError.status = isHttpError ? error.status : 0;
  apiError.statusText = isHttpError ? error.statusText : '';
  apiError.url = isHttpError ? error.url : null;
  apiError.body = isHttpError ? error.error : error;
  return apiError;
}

/**
 * catchError handler that keeps the HTTP status and response body available to
 * subscribers instead of collapsing every failure into a generic Error.
 */
export function handleHttpError(context: string): (error: any) => Observable<never> {
  return (error: any) => {
    const apiError = toApiError(error);
    console.error(`${context} failed: ${apiError.message}`, error);
    return throwError(() => apiError);
  };
}
