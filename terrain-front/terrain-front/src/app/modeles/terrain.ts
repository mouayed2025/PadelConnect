export type TypeTerrain = 'COUVERT' | 'EXTERIEUR';
export type StatutTerrain = 'DISPONIBLE' | 'MAINTENANCE' | 'FERME';

export interface Terrain {
  id?: number;
  nom: string;
  type: TypeTerrain;
  statut?: StatutTerrain;
  prixHeure: number;
  heureOuverture: string;
  heureFermeture: string;
  club: string;
  ville: string;
  surface: string;
  nbJoueurs: number;
  eclaire: boolean;
  parking: boolean;
  description: string;
  imageUrl: string;
}

export const LIBELLE_TYPE: Record<TypeTerrain, string> = {
  COUVERT: 'Couvert',
  EXTERIEUR: 'Extérieur',
};

export const LIBELLE_STATUT: Record<StatutTerrain, string> = {
  DISPONIBLE: 'Disponible',
  MAINTENANCE: 'En maintenance',
  FERME: 'Fermé',
};
