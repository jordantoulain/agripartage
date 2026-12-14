import type {
  Agriculteur,
  BonDeTravail,
  Categorie,
  EtatMateriel,
  Exploitation,
  Facture,
  FormeJuridique,
  Intervention,
  Materiel,
  PosteSalarie,
  Reservation,
  StatutFacture,
  StatutReservation,
  Tarif,
  TypeIntervention,
  UniteFacturation,
} from "@/types/domain";

export const ETAT_MATERIEL_LABELS: Record<EtatMateriel, string> = {
  DISPONIBLE: "Disponible",
  EN_PANNE: "En panne",
  EN_REVISION: "En révision",
  REFORME: "Réformé",
};

export const FORME_JURIDIQUE_LABELS: Record<FormeJuridique, string> = {
  INDIVIDUELLE: "Individuelle",
  GAEC: "GAEC",
  EARL: "EARL",
  SCEA: "SCEA",
};

export const UNITE_FACTURATION_LABELS: Record<UniteFacturation, string> = {
  HEURE: "h",
  HECTARE: "ha",
  JOUR: "j",
};

export const UNITE_FACTURATION_FULL: Record<UniteFacturation, string> = {
  HEURE: "Heure",
  HECTARE: "Hectare",
  JOUR: "Jour",
};

export const STATUT_RESERVATION_LABELS: Record<StatutReservation, string> = {
  DEMANDEE: "Demandée",
  CONFIRMEE: "Confirmée",
  ANNULEE: "Annulée",
};

export const POSTE_SALARIE_LABELS: Record<PosteSalarie, string> = {
  CHAUFFEUR_MECANICIEN: "Chauffeur-mécanicien",
  MECANICIEN_ATELIER: "Mécanicien d'atelier",
};

export const TYPE_INTERVENTION_LABELS: Record<TypeIntervention, string> = {
  ENTRETIEN_PREVENTIF: "Entretien préventif",
  REPARATION_PANNE: "Réparation panne",
  REPARATION_CASSE: "Réparation casse",
};

export const STATUT_FACTURE_LABELS: Record<StatutFacture, string> = {
  EMISE: "Émise",
  PAYEE: "Payée",
  EN_RETARD: "En retard",
};

export const MOIS_FR = [
  "Janvier",
  "Février",
  "Mars",
  "Avril",
  "Mai",
  "Juin",
  "Juillet",
  "Août",
  "Septembre",
  "Octobre",
  "Novembre",
  "Décembre",
];

export function formatEuros(value: number): string {
  return new Intl.NumberFormat("fr-FR", {
    style: "currency",
    currency: "EUR",
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }).format(value);
}

export function formatDate(isoDate: string): string {
  const date = new Date(isoDate);
  return new Intl.DateTimeFormat("fr-FR", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
  }).format(date);
}

export function formatDateTime(isoDateTime: string): string {
  const date = new Date(isoDateTime);
  return new Intl.DateTimeFormat("fr-FR", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  }).format(date);
}

export function addDays(isoDate: string, days: number): string {
  const d = new Date(isoDate);
  d.setDate(d.getDate() + days);
  return d.toISOString().slice(0, 10);
}

export function getTarifPourAnnee(
  categorieId: number,
  annee: number,
  tarifs: Tarif[]
): number {
  const exact = tarifs.find(
    (t) => t.categorieId === categorieId && t.annee === annee
  );
  if (exact) return exact.tarifHT;
  const fallback = tarifs
    .filter((t) => t.categorieId === categorieId)
    .sort((a, b) => b.annee - a.annee)[0];
  return fallback ? fallback.tarifHT : 0;
}

export function getBonMontantHT(
  bon: BonDeTravail,
  materiels: Materiel[],
  tarifs: Tarif[]
): { materielHT: number; chauffeurHT: number; totalHT: number; tarifUnitaire: number } {
  const materiel = materiels.find((m) => m.id === bon.materielId);
  const annee = new Date(bon.dateUtilisation).getFullYear();
  const tarifUnitaire = materiel
    ? getTarifPourAnnee(materiel.categorieId, annee, tarifs)
    : 0;
  const materielHT = roundCentime(bon.quantiteRealisee * tarifUnitaire);
  const chauffeurHT =
    bon.heuresChauffeur && bon.tauxHoraireChauffeur
      ? roundCentime(bon.heuresChauffeur * bon.tauxHoraireChauffeur)
      : 0;
  return {
    materielHT,
    chauffeurHT,
    totalHT: roundCentime(materielHT + chauffeurHT),
    tarifUnitaire,
  };
}

export function getInterventionCoutPieces(intervention: Intervention): number {
  return roundCentime(
    intervention.consommations.reduce(
      (sum, c) => sum + c.quantiteUtilisee * c.prixUnitaireApplique,
      0
    )
  );
}

export function getMaterielCoutEntretien(
  materielId: number,
  annee: number,
  interventions: Intervention[]
): number {
  return roundCentime(
    interventions
      .filter(
        (i) =>
          i.materielId === materielId &&
          new Date(i.dateIntervention).getFullYear() === annee
      )
      .reduce((sum, i) => sum + getInterventionCoutPieces(i), 0)
  );
}

export function getFactureTotaux(
  facture: Facture,
  bons: BonDeTravail[],
  interventions: Intervention[],
  materiels: Materiel[],
  tarifs: Tarif[]
): {
  bonsLies: BonDeTravail[];
  franchisesLiees: Intervention[];
  totalHT: number;
  montantTVA: number;
  totalTTC: number;
  dateEcheance: string;
} {
  const bonsLies = bons.filter((b) => b.factureId === facture.id);
  const franchisesLiees = interventions.filter(
    (i) => i.factureId === facture.id && (i.montantFranchise ?? 0) > 0
  );

  const bonsHT = bonsLies.reduce(
    (sum, bon) => sum + getBonMontantHT(bon, materiels, tarifs).totalHT,
    0
  );
  const franchisesHT = franchisesLiees.reduce(
    (sum, i) => sum + (i.montantFranchise ?? 0),
    0
  );

  const totalHT = roundCentime(bonsHT + franchisesHT);
  const montantTVA = roundCentime(totalHT * 0.2);
  const totalTTC = roundCentime(totalHT + montantTVA);

  return {
    bonsLies,
    franchisesLiees,
    totalHT,
    montantTVA,
    totalTTC,
    dateEcheance: addDays(facture.dateEmission, 30),
  };
}

export function reservationsChevauchent(a: Reservation, b: Reservation): boolean {
  const aStart = new Date(a.dateDebut).getTime();
  const aEnd = new Date(a.dateFin).getTime();
  const bStart = new Date(b.dateDebut).getTime();
  const bEnd = new Date(b.dateFin).getTime();
  return aStart < bEnd && bStart < aEnd;
}

export function getExploitationOfAgriculteur(
  agriculteurId: number,
  agriculteurs: Agriculteur[],
  exploitations: Exploitation[]
): Exploitation | undefined {
  const ag = agriculteurs.find((a) => a.id === agriculteurId);
  if (!ag) return undefined;
  return exploitations.find((e) => e.id === ag.exploitationId);
}

export function getCategorieOfMateriel(
  materiel: Materiel,
  categories: Categorie[]
): Categorie | undefined {
  return categories.find((c) => c.id === materiel.categorieId);
}

export function roundCentime(value: number): number {
  return Math.round(value * 100) / 100;
}
