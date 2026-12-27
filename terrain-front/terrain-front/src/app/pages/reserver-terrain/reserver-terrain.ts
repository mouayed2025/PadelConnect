import { DatePipe, registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { LIBELLE_STATUT, LIBELLE_TYPE, Terrain } from '../../modeles/terrain';
import { ReservationService } from '../../services/reservation.service';
import { TerrainService } from '../../services/terrain.service';

registerLocaleData(localeFr);

@Component({
  selector: 'app-reserver-terrain',
  imports: [DatePipe, RouterLink],
  templateUrl: './reserver-terrain.html',
})
export class ReserverTerrain implements OnInit {
  private route = inject(ActivatedRoute);
  private service = inject(TerrainService);
  private reservations = inject(ReservationService);

  terrain?: Terrain;
  erreur = '';
  info = '';
  confirme = false;
  envoi = false;
  occupationInconnue = false;
  libelleType = LIBELLE_TYPE;
  libelleStatut = LIBELLE_STATUT;

  jours = ['Lun', 'Mar', 'Mer', 'Jeu', 'Ven', 'Sam', 'Dim'];
  aujourdhui = this.debutJour(new Date());
  mois = new Date(this.aujourdhui.getFullYear(), this.aujourdhui.getMonth(), 1);
  cases: (Date | null)[] = [];
  date = this.aujourdhui;
  creneaux: string[] = [];
  occupees: string[] = [];
  heure = '';

  ngOnInit() {
    this.construireMois();
    this.service.trouver(Number(this.route.snapshot.paramMap.get('id'))).subscribe({
      next: (t) => {
        this.terrain = t;
        this.creneaux = this.construireCreneaux(t);
        this.chargerOccupation();
      },
      error: (e) => (this.erreur = this.service.message(e)),
    });
  }

  changerMois(pas: number) {
    this.mois = new Date(this.mois.getFullYear(), this.mois.getMonth() + pas, 1);
    this.construireMois();
  }

  get moisCourant(): boolean {
    return this.mois <= this.aujourdhui;
  }

  choisirDate(jour: Date) {
    this.date = jour;
    this.heure = '';
    this.info = '';
    this.confirme = false;
    this.chargerOccupation();
  }

  choisirHeure(h: string) {
    this.heure = h;
    this.info = '';
    this.confirme = false;
  }

  estPasse(h: string): boolean {
    return this.date.getTime() === this.aujourdhui.getTime() && Number(h.slice(0, 2)) <= new Date().getHours();
  }

  heureFin(h: string): string {
    return String(Number(h.slice(0, 2)) + 1).padStart(2, '0') + h.slice(2);
  }

  confirmer() {
    this.envoi = true;
    this.info = '';
    this.reservations
      .reserver({
        terrainId: this.terrain!.id!,
        date: this.texteDate(this.date),
        heureDebut: this.heure,
        heureFin: this.heureFin(this.heure),
      })
      .subscribe({
        next: () => {
          this.envoi = false;
          this.confirme = true;
          this.info = 'Votre réservation est enregistrée.';
          this.occupees = [...this.occupees, this.heure];
          this.heure = '';
        },
        error: (e) => {
          this.envoi = false;
          this.info =
            e.status === 409
              ? 'Ce créneau vient d\'être réservé. Choisissez une autre heure.'
              : 'Réservation non enregistrée : le service Réservations ne répond pas.';
        },
      });
  }

  private chargerOccupation() {
    const jour = this.date;
    this.occupees = [];
    this.reservations.heuresOccupees(this.terrain!.id!, this.texteDate(jour)).subscribe({
      next: (heures) => {
        if (jour === this.date) {
          this.occupees = heures.map((h) => h.slice(0, 5));
          this.occupationInconnue = false;
        }
      },
      error: () => (this.occupationInconnue = true),
    });
  }

  // Créneaux d'une heure entre l'ouverture et la fermeture
  private construireCreneaux(t: Terrain): string[] {
    const minutes = (h: string) => Number(h.slice(0, 2)) * 60 + Number(h.slice(3, 5));
    const liste: string[] = [];
    for (let m = minutes(t.heureOuverture); m + 60 <= minutes(t.heureFermeture); m += 60) {
      liste.push(`${String(Math.floor(m / 60)).padStart(2, '0')}:${String(m % 60).padStart(2, '0')}`);
    }
    return liste;
  }

  private construireMois() {
    const annee = this.mois.getFullYear();
    const m = this.mois.getMonth();
    const vides = (this.mois.getDay() + 6) % 7;
    const total = new Date(annee, m + 1, 0).getDate();
    this.cases = [
      ...Array(vides).fill(null),
      ...Array.from({ length: total }, (_, i) => new Date(annee, m, i + 1)),
    ];
  }

  private debutJour(d: Date): Date {
    return new Date(d.getFullYear(), d.getMonth(), d.getDate());
  }

  private texteDate(d: Date): string {
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  }
}
