import { Observable, throwError } from 'rxjs';

/**
 * Builds a catchError handler turning a failed HttpClient response into an Observable
 * error carrying a readable message.
 */
export function handleHttpError(context: string = 'An error occurred'): (error: any) => Observable<never> {
  return (error: any) => {
    console.error(context, error);
    const errMsg = (error && error.message) ? error.message :
      (error && error.status) ? `${error.status} - ${error.statusText}` : 'Server error';
    return throwError(() => new Error(errMsg));
  };
}
