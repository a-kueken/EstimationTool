import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface Projekt {
  id: string;
  name: string;
  beschreibung: string;
  kunde: string;
  erstelltAm: string;
}

export interface ProjektFormData {
  name: string;
  beschreibung: string;
  kunde: string;
}

@Injectable({ providedIn: 'root' })
export class ProjektService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/projekte';

  alleAbfragen(): Observable<Projekt[]> {
    return this.http.get<Projekt[]>(this.baseUrl);
  }

  erstellen(projekt: ProjektFormData): Observable<{ id: string }> {
    return this.http.post<{ id: string }>(this.baseUrl, projekt);
  }

  bearbeiten(id: string, projekt: ProjektFormData): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/${id}`, projekt);
  }

  loeschen(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
