export type FormeJuridique = "INDIVIDUELLE" | "GAEC" | "EARL" | "SCEA";

export type EtatMateriel =
  | "DISPONIBLE"
  | "EN_PANNE"
  | "EN_REVISION"
  | "REFORME";

export type UniteFacturation = "HEURE" | "HECTARE" | "JOUR";

export type StatutReservation = "DEMANDEE" | "CONFIRMEE" | "ANNULEE";

export type PosteSalarie = "CHAUFFEUR_MECANICIEN" | "MECANICIEN_ATELIER";

export type TypeIntervention =
  | "ENTRETIEN_PREVENTIF"
  | "REPARATION_PANNE"
  | "REPARATION_CASSE";

export type StatutFacture = "EMISE" | "PAYEE" | "EN_RETARD";

export type Role = "ADMIN" | "SALARIE" | "AGRICULTEUR";

export interface Exploitation {
  id: number;
  siret: string;
  raisonSociale: string;
  formeJuridique: FormeJuridique;
  adresse: string;
  dateAdhesion: string;
  nbPartsSociales: number;
  representantId: number;
}

export interface Agriculteur {
  id: number;
  nom: string;
  prenom: string;
  telephone: string;
  email: string;
  exploitationId: number;
}

export interface Categorie {
  id: number;
  libelle: string;
  uniteFacturation: UniteFacturation;
  avecChauffeurPossible: boolean;
}

export interface Tarif {
  id: number;
  categorieId: number;
  annee: number;
  tarifHT: number;
}

interface MaterielBase {
  id: number;
  numeroInventaire: string;
  designation: string;
  marque: string;
  modele: string;
  dateAchat: string;
  prixAchat: number;
  etat: EtatMateriel;
  categorieId: number;
  responsableId: number;
}

export interface Automoteur extends MaterielBase {
  typeMateriel: "AUTOMOTEUR";
  puissanceCh: number;
  compteurHoraire: number;
  immatriculation?: string;
}

export interface OutilAttele extends MaterielBase {
  typeMateriel: "OUTIL_ATTELE";
  largeurTravail: number;
  puissanceMinTracteur: number;
}

export type Materiel = Automoteur | OutilAttele;

export interface Reservation {
  id: number;
  numero: string;
  dateDebut: string;
  dateFin: string;
  dateDemande: string;
  statut: StatutReservation;
  materielId: number;
  demandeurId: number;
}

export interface BonDeTravail {
  id: number;
  numero: string;
  dateUtilisation: string;
  quantiteRealisee: number;
  commune: string;
  observations?: string;
  compteurDepart?: number;
  compteurRetour?: number;
  heuresChauffeur?: number;
  tauxHoraireChauffeur?: number;
  materielId: number;
  utilisateurId: number;
  reservationId?: number;
  chauffeurId?: number;
  factureId?: number;
}

export interface Salarie {
  id: number;
  matricule: string;
  nom: string;
  prenom: string;
  dateEmbauche: string;
  poste: PosteSalarie;
  tauxHoraireFacturation: number;
}

export interface Piece {
  id: number;
  referenceFournisseur: string;
  libelle: string;
  prixUnitaire: number;
  quantiteStock: number;
}

export interface UtilisationPiece {
  id: number;
  pieceId: number;
  quantiteUtilisee: number;
  prixUnitaireApplique: number;
}

export interface Intervention {
  id: number;
  numero: string;
  dateIntervention: string;
  type: TypeIntervention;
  dureeHeures: number;
  description: string;
  montantFranchise?: number;
  materielId: number;
  mecanicienId: number;
  bonOrigineId?: number;
  factureId?: number;
  consommations: UtilisationPiece[];
}

export interface Facture {
  id: number;
  numero: string;
  annee: number;
  mois: number;
  dateEmission: string;
  statut: StatutFacture;
  datePaiement?: string;
  exploitationId: number;
}

export interface DemoSession {
  email: string;
  nomComplet: string;
  role: Role;
  exploitation?: string;
}
