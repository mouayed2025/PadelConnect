import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { LIBELLE_TYPE, StatutTerrain, Terrain } from '../../modeles/terrain';
import { TerrainService } from '../../services/terrain.service';

@Component({
  selector: 'app-gestion-terrains',
  imports: [FormsModule, RouterLink],
  templateUrl: './gestion-terrains.html',
})
export class GestionTerrains implements OnInit {
  private service = inject(TerrainService);

  terrains: Terrain[] = [];
  aSupprimer?: number;
  chargement = true;
  erreur = '';
  libelleType = LIBELLE_TYPE;

  ngOnInit() {
    this.charger();
  }

  charger() {
    this.service.lister().subscribe({
      next: (liste) => {
        this.terrains = liste;
        this.chargement = false;
      },
      error: (e) => {
        this.erreur = this.service.message(e);
        this.chargement = false;
      },
    });
  }

  changerStatut(t: Terrain, statut: StatutTerrain) {
    this.erreur = '';
    this.service.changerStatut(t.id!, statut).subscribe({
      next: (maj) => (t.statut = maj.statut),
      error: (e) => {
        this.erreur = this.service.message(e);
        this.charger();
      },
    });
  }

  supprimer(id: number) {
    this.erreur = '';
    this.service.supprimer(id).subscribe({
      next: () => (this.terrains = this.terrains.filter((t) => t.id !== id)),
      error: (e) => (this.erreur = this.service.message(e)),
    });
    this.aSupprimer = undefined;
  }
}
