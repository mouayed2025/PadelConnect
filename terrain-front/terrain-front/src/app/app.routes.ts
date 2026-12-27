import { Routes } from '@angular/router';
import { ListeTerrains } from './pages/liste-terrains/liste-terrains';
import { DetailsTerrain } from './pages/details-terrain/details-terrain';
import { GestionTerrains } from './pages/gestion-terrains/gestion-terrains';
import { FormulaireTerrain } from './pages/formulaire-terrain/formulaire-terrain';

export const routes: Routes = [
  { path: '', redirectTo: 'terrains', pathMatch: 'full' },
  { path: 'terrains', component: ListeTerrains },
  { path: 'terrains/:id', component: DetailsTerrain },
  { path: 'gestion', component: GestionTerrains },
  { path: 'gestion/nouveau', component: FormulaireTerrain },
  { path: 'gestion/:id', component: FormulaireTerrain },
  { path: '**', redirectTo: 'terrains' },
];
