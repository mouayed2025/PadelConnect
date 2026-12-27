import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Terrain } from '../../modeles/terrain';
import { TerrainService } from '../../services/terrain.service';

@Component({
  selector: 'app-formulaire-terrain',
  imports: [FormsModule, RouterLink],
  templateUrl: './formulaire-terrain.html',
})
export class FormulaireTerrain implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private service = inject(TerrainService);

  id = Number(this.route.snapshot.paramMap.get('id')) || undefined;
  pret = !this.id;
  erreur = '';
  envoi = false;
  terrain: Terrain = {
    nom: '',
    type: 'EXTERIEUR',
    prixHeure: 80,
    heureOuverture: '08:00',
    heureFermeture: '22:00',
    club: '',
    ville: '',
    surface: 'Gazon synthétique',
    nbJoueurs: 4,
    eclaire: true,
    parking: true,
    description: '',
    imageUrl: '',
  };

  ngOnInit() {
    if (this.id) {
      this.service.trouver(this.id).subscribe({
        next: (t) => {
          this.terrain = {
            ...t,
            heureOuverture: t.heureOuverture.slice(0, 5),
            heureFermeture: t.heureFermeture.slice(0, 5),
          };
          this.pret = true;
        },
        error: (e) => (this.erreur = this.service.message(e)),
      });
    }
  }

  enregistrer() {
    this.erreur = '';
    this.envoi = true;
    const appel = this.id ? this.service.modifier(this.id, this.terrain) : this.service.ajouter(this.terrain);
    appel.subscribe({
      next: () => this.router.navigate(['/gestion']),
      error: (e) => {
        this.erreur = this.service.message(e);
        this.envoi = false;
      },
    });
  }
}
