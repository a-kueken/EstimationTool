import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

// ── DTOs ─────────────────────────────────────────────────────────────

export interface SchaetzanforderungUebersicht {
  id: string;
  bezeichnung: string;
  status: string;
  erstelltAm: string;
}

export interface AnforderungDetail {
  id: string;
  bezeichnung: string;
  beschreibung: string;
  reihenfolge: number;
  finalerWert: number | null;
}

export interface GruppeDetail {
  id: string;
  bezeichnung: string;
  beschreibung: string;
  reihenfolge: number;
  anforderungen: AnforderungDetail[];
}

export interface SchaetzanforderungDetail {
  id: string;
  bezeichnung: string;
  status: string;
  erstelltAm: string;
  gruppen: GruppeDetail[];
  schaetzerEmails: string[];
}

export interface GruppeFormData {
  bezeichnung: string;
  beschreibung: string;
  reihenfolge: number;
}

export interface AnforderungFormData {
  bezeichnung: string;
  beschreibung: string;
  reihenfolge: number;
}

export interface SchaetzerStatusInfo {
  email: string;
  status: string;
  geschaetzteAnforderungen: number;
  gesamtAnforderungen: number;
}

export interface SchaetzerWert {
  email: string;
  wert: number;
  kommentar: string | null;
}

export interface AnforderungKonsolidierung {
  bezeichnung: string;
  schaetzerWerte: SchaetzerWert[];
  minimum: number;
  maximum: number;
  mittelwert: number;
}

export interface KonsolidierungErgebnis {
  anforderungen: Record<string, AnforderungKonsolidierung>;
}

// ── Service ──────────────────────────────────────────────────────────

@Injectable({ providedIn: 'root' })
export class SchaetzanforderungService {
  private readonly http = inject(HttpClient);

  // Schätzanforderung CRUD
  auflisten(projektId: string): Observable<SchaetzanforderungUebersicht[]> {
    return this.http.get<SchaetzanforderungUebersicht[]>(
      `/api/projekte/${projektId}/schaetzanforderungen`,
    );
  }

  detail(id: string): Observable<SchaetzanforderungDetail> {
    return this.http.get<SchaetzanforderungDetail>(`/api/schaetzanforderungen/${id}`);
  }

  erstellen(projektId: string, bezeichnung: string): Observable<{ id: string }> {
    return this.http.post<{ id: string }>(
      `/api/projekte/${projektId}/schaetzanforderungen`,
      { bezeichnung },
    );
  }

  bearbeiten(id: string, bezeichnung: string): Observable<void> {
    return this.http.put<void>(`/api/schaetzanforderungen/${id}`, { bezeichnung });
  }

  loeschen(id: string): Observable<void> {
    return this.http.delete<void>(`/api/schaetzanforderungen/${id}`);
  }

  // Gruppen
  gruppeErstellen(saId: string, data: GruppeFormData): Observable<{ id: string }> {
    return this.http.post<{ id: string }>(
      `/api/schaetzanforderungen/${saId}/gruppen`,
      data,
    );
  }

  gruppeBearbeiten(saId: string, gid: string, data: GruppeFormData): Observable<void> {
    return this.http.put<void>(
      `/api/schaetzanforderungen/${saId}/gruppen/${gid}`,
      data,
    );
  }

  gruppeLoeschen(saId: string, gid: string): Observable<void> {
    return this.http.delete<void>(`/api/schaetzanforderungen/${saId}/gruppen/${gid}`);
  }

  // Anforderungen
  anforderungErstellen(
    saId: string,
    gid: string,
    data: AnforderungFormData,
  ): Observable<{ id: string }> {
    return this.http.post<{ id: string }>(
      `/api/schaetzanforderungen/${saId}/gruppen/${gid}/anforderungen`,
      data,
    );
  }

  anforderungBearbeiten(
    saId: string,
    gid: string,
    aid: string,
    data: AnforderungFormData,
  ): Observable<void> {
    return this.http.put<void>(
      `/api/schaetzanforderungen/${saId}/gruppen/${gid}/anforderungen/${aid}`,
      data,
    );
  }

  anforderungLoeschen(saId: string, aid: string): Observable<void> {
    return this.http.delete<void>(`/api/schaetzanforderungen/${saId}/anforderungen/${aid}`);
  }

  // Schätzer
  schaetzerHinzufuegen(saId: string, emails: string[]): Observable<void> {
    return this.http.post<void>(`/api/schaetzanforderungen/${saId}/schaetzer`, { emails });
  }

  // Starten
  starten(saId: string): Observable<void> {
    return this.http.post<void>(`/api/schaetzanforderungen/${saId}/starten`, {});
  }

  // Schätzer-Status
  schaetzerStatus(saId: string): Observable<SchaetzerStatusInfo[]> {
    return this.http.get<SchaetzerStatusInfo[]>(
      `/api/schaetzanforderungen/${saId}/schaetzer-status`,
    );
  }

  // Konsolidierung
  konsolidierung(saId: string): Observable<KonsolidierungErgebnis> {
    return this.http.get<KonsolidierungErgebnis>(
      `/api/schaetzanforderungen/${saId}/konsolidierung`,
    );
  }

  // Manuell abschließen
  manuellAbschliessen(saId: string): Observable<void> {
    return this.http.post<void>(`/api/schaetzanforderungen/${saId}/manuell-abschliessen`, {});
  }

  // Finalisieren
  finalisieren(saId: string, finaleWerte: Record<string, number>): Observable<void> {
    return this.http.post<void>(`/api/schaetzanforderungen/${saId}/finalisieren`, { finaleWerte });
  }

  // Abschließen
  abschliessen(saId: string): Observable<void> {
    return this.http.post<void>(`/api/schaetzanforderungen/${saId}/abschliessen`, {});
  }

  // Excel-Export
  exportieren(saId: string): Observable<{ blob: Blob; dateiname: string }> {
    return new Observable(observer => {
      this.http.get(`/api/schaetzanforderungen/${saId}/export`, {
        responseType: 'blob',
        observe: 'response',
      }).subscribe({
        next: (response) => {
          const blob = response.body!;
          const contentDisposition = response.headers.get('Content-Disposition');
          let dateiname = 'export.xlsx';
          if (contentDisposition) {
            const match = contentDisposition.match(/filename[^;=\n]*=["']?([^"';\n]+)/);
            if (match?.[1]) {
              dateiname = decodeURIComponent(match[1]);
            }
          }
          observer.next({ blob, dateiname });
          observer.complete();
        },
        error: (err) => observer.error(err),
      });
    });
  }
}
