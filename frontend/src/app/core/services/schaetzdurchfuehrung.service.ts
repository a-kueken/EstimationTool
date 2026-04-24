import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

// ── DTOs ─────────────────────────────────────────────────────────────

export interface AnforderungDto {
  id: string;
  bezeichnung: string;
  beschreibung: string | null;
  reihenfolge: number;
}

export interface GruppeDto {
  id: string;
  bezeichnung: string;
  beschreibung: string | null;
  reihenfolge: number;
  anforderungen: AnforderungDto[];
}

export interface SchaetzpositionDto {
  wert: number;
  kommentar: string | null;
}

export interface SchaetzdurchfuehrungDetailsResponse {
  id: string;
  schaetzerEmail: string;
  status: string;
  schaetzanforderungBezeichnung: string;
  schaetzanforderungStatus: string;
  gruppen: GruppeDto[];
  schaetzpositionen: Record<string, SchaetzpositionDto>;
}

// ── Service ──────────────────────────────────────────────────────────

@Injectable({ providedIn: 'root' })
export class SchaetzdurchfuehrungService {
  private readonly http = inject(HttpClient);

  fuerInviteToken(token: string): Observable<SchaetzdurchfuehrungDetailsResponse> {
    return this.http.get<SchaetzdurchfuehrungDetailsResponse>(`/api/invite/${token}`);
  }

  schaetzwertEintragen(
    id: string,
    anforderungId: string,
    wert: number,
    kommentar: string | null,
  ): Observable<void> {
    return this.http.put<void>(`/api/schaetzdurchfuehrungen/${id}/schaetzwerte`, {
      anforderungId,
      wert,
      kommentar,
    });
  }

  abschliessen(id: string): Observable<void> {
    return this.http.post<void>(`/api/schaetzdurchfuehrungen/${id}/abschliessen`, {});
  }

  wiedereroeffnen(id: string): Observable<void> {
    return this.http.post<void>(`/api/schaetzdurchfuehrungen/${id}/wiedereroeffnen`, {});
  }
}
