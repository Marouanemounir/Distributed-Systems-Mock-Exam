import { HttpErrorResponse } from '@angular/common/http';

/** Extrait le message metier renvoye par les services ({ "message": "..." }). */
export function errorMessage(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 403) return "Action reservee a l'administrateur";
    const body = err.error;
    if (typeof body === 'string') {
      try { return JSON.parse(body).message ?? body; } catch { return body || err.message; }
    }
    return body?.message ?? err.message;
  }
  return String(err);
}
