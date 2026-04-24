import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';

export interface AnmeldenResponse {
  benutzerId: string;
  email: string;
  rolle: string;
}

interface BenutzerInfo {
  benutzerId: string;
  email: string;
  rolle: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  private readonly benutzerSignal = signal<BenutzerInfo | null>(null);

  readonly istAngemeldet = computed(() => this.benutzerSignal() !== null);
  readonly aktuellerBenutzer = computed(() => this.benutzerSignal());

  anmelden(email: string, passwort: string): Observable<AnmeldenResponse> {
    return this.http
      .post<AnmeldenResponse>('/api/auth/anmelden', { email, passwort })
      .pipe(
        tap((response) => {
          this.benutzerSignal.set({
            benutzerId: response.benutzerId,
            email: response.email,
            rolle: response.rolle,
          });
        }),
      );
  }

  abmelden(): Observable<void> {
    return this.http.post<void>('/api/auth/abmelden', {}).pipe(
      tap({
        next: () => this.benutzerSignal.set(null),
        error: () => this.benutzerSignal.set(null),
      }),
    );
  }

  zuruecksetzen(): void {
    this.benutzerSignal.set(null);
  }
}
