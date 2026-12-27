import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { StatutTerrain, Terrain } from '../modeles/terrain';

@Injectable({ providedIn: 'root' })
export class TerrainService {
  private http = inject(HttpClient);
  private url = '/api/terrains';

  lister(): Observable<Terrain[]> {
    return this.http.get<Terrain[]>(this.url);
  }

  trouver(id: number): Observable<Terrain> {
    return this.http.get<Terrain>(`${this.url}/${id}`);
  }

  ajouter(terrain: Terrain): Observable<Terrain> {
    return this.http.post<Terrain>(this.url, terrain);
  }

  modifier(id: number, terrain: Terrain): Observable<Terrain> {
    return this.http.put<Terrain>(`${this.url}/${id}`, terrain);
  }

  changerStatut(id: number, statut: StatutTerrain): Observable<Terrain> {
    return this.http.patch<Terrain>(`${this.url}/${id}/statut`, null, { params: { valeur: statut } });
  }

  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  // Transforme une erreur du serveur en message lisible
  message(e: HttpErrorResponse): string {
    if ([400, 404, 409].includes(e.status) && e.error && typeof e.error === 'object') {
      if (e.error.erreur) {
        return e.error.erreur;
      }
      if (!e.error.status) {
        return Object.values(e.error).join('. ');
      }
    }
    return 'Le service Terrain ne répond pas. Vérifiez qu\'il est lancé sur le port 8082.';
  }
}
