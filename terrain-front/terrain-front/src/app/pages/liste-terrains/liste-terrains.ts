import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { LIBELLE_STATUT, LIBELLE_TYPE, Terrain } from '../../modeles/terrain';
import { TerrainService } from '../../services/terrain.service';

@Component({
  selector: 'app-liste-terrains',
  imports: [FormsModule, RouterLink],
  templateUrl: './liste-terrains.html',
})
export class ListeTerrains implements OnInit {
  private service = inject(TerrainService);

  terrains: Terrain[] = [];
  recherche = '';
  type = '';
  chargement = true;
  erreur = '';
  libelleType = LIBELLE_TYPE;
  libelleStatut = LIBELLE_STATUT;

  ngOnInit() {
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

  get resultats(): Terrain[] {
    const mot = this.recherche.trim().toLowerCase();
    return this.terrains.filter(
      (t) => (!this.type || t.type === this.type) && `${t.club} ${t.nom} ${t.ville}`.toLowerCase().includes(mot),
    );
  }
}
