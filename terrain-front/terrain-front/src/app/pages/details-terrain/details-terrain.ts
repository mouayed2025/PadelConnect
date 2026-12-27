import { Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { LIBELLE_STATUT, LIBELLE_TYPE, Terrain } from '../../modeles/terrain';
import { TerrainService } from '../../services/terrain.service';

@Component({
  selector: 'app-details-terrain',
  imports: [RouterLink],
  templateUrl: './details-terrain.html',
})
export class DetailsTerrain implements OnInit {
  private route = inject(ActivatedRoute);
  private service = inject(TerrainService);

  terrain?: Terrain;
  erreur = '';
  libelleType = LIBELLE_TYPE;
  libelleStatut = LIBELLE_STATUT;

  ngOnInit() {
    this.service.trouver(Number(this.route.snapshot.paramMap.get('id'))).subscribe({
      next: (t) => (this.terrain = t),
      error: (e) => (this.erreur = this.service.message(e)),
    });
  }
}
