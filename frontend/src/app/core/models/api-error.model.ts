import { HttpErrorResponse } from '@angular/common/http';

/** Error body returned by every failing backend call. */
export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors?: { field: string; message: string }[];
}

/** Extracts the backend's error message, falling back when unavailable. */
export function apiErrorMessage(error: unknown, fallback: string): string {
  if (error instanceof HttpErrorResponse) {
    const body = error.error as Partial<ApiError> | null;
    if (body?.fieldErrors?.length) {
      return body.fieldErrors.map((fieldError) => fieldError.message).join(' ');
    }
    if (body?.message) {
      return body.message;
    }
  }
  return fallback;
}
