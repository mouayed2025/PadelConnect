import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface Reservation {
  terrainId: number;
  date: string;
  heureDebut: string;
  heureFin: string;
}

// Appels vers le microservice Réservations (adresses à confirmer avec son responsable)
@Injectable({ providedIn: 'root' })
export class ReservationService {
  private http = inject(HttpClient);
  private url = '/api/reservations';

  // Heures déjà prises, par exemple ["15:00", "19:00"]
  heuresOccupees(terrainId: number, date: string): Observable<string[]> {
    return this.http.get<string[]>(`${this.url}/occupees`, { params: { terrainId, date } });
  }

  reserver(reservation: Reservation): Observable<unknown> {
    return this.http.post(this.url, reservation);
  }
}
