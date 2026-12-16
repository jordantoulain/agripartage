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
  Piece,
  PosteSalarie,
  Reservation,
  Role,
  Salarie,
  StatutFacture,
  StatutReservation,
  Tarif,
  TypeIntervention,
  UniteFacturation,
} from "@/types/domain";

const API_BASE_URL = (
  process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080"
).replace(/\/+$/, "");

const TOKEN_STORAGE_KEY = "agripartage_jwt_token";
const ROLE_STORAGE_KEY = "agripartage_user_role";
const EMAIL_STORAGE_KEY = "agripartage_user_email";

export interface ApiErrorPayload {
  status?: number;
  error?: string;
  message?: string;
  timestamp?: string;
  details?: Record<string, string>;
}

export class ApiClientError extends Error {
  status: number;
  details?: Record<string, string>;

  constructor(message: string, status: number, details?: Record<string, string>) {
    super(message);
    this.name = "ApiClientError";
    this.status = status;
    this.details = details;
  }
}

let unauthorizedHandler: (() => void) | null = null;

export function setUnauthorizedHandler(handler: (() => void) | null) {
  unauthorizedHandler = handler;
}

export function getStoredToken(): string | null {
  if (typeof window === "undefined") return null;
  return window.localStorage.getItem(TOKEN_STORAGE_KEY);
}

export function setStoredAuth(token: string, email: string, role: Role) {
  if (typeof window === "undefined") return;
  window.localStorage.setItem(TOKEN_STORAGE_KEY, token);
  window.localStorage.setItem(EMAIL_STORAGE_KEY, email);
  window.localStorage.setItem(ROLE_STORAGE_KEY, role);
}

export function getStoredAuthMeta(): { email: string; role: Role } | null {
  if (typeof window === "undefined") return null;
  const token = window.localStorage.getItem(TOKEN_STORAGE_KEY);
  const email = window.localStorage.getItem(EMAIL_STORAGE_KEY);
  const role = window.localStorage.getItem(ROLE_STORAGE_KEY) as Role | null;
  if (!token || !email || !role) return null;
  return { email, role };
}

export function clearStoredAuth() {
  if (typeof window === "undefined") return;
  window.localStorage.removeItem(TOKEN_STORAGE_KEY);
  window.localStorage.removeItem(EMAIL_STORAGE_KEY);
  window.localStorage.removeItem(ROLE_STORAGE_KEY);
}

interface RequestOptions {
  method?: "GET" | "POST" | "PUT" | "PATCH" | "DELETE";
  body?: unknown;
  skipAuth?: boolean;
}

async function apiRequest<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const { method = "GET", body, skipAuth = false } = options;
  const headers: Record<string, string> = {};

  if (body !== undefined) {
    headers["Content-Type"] = "application/json";
  }

  if (!skipAuth) {
    const token = getStoredToken();
    if (token) {
      headers["Authorization"] = `Bearer ${token}`;
    }
  }

  let response: Response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
      cache: "no-store",
    });
  } catch {
    throw new ApiClientError(
      "Impossible de joindre l'API AgriPartage (serveur arrêté ou origine CORS non autorisée).",
      0
    );
  }

  if (response.status === 204) {
    return undefined as T;
  }

  const text = await response.text();
  let parsed: unknown = null;
  if (text) {
    try {
      parsed = JSON.parse(text);
    } catch {
      parsed = null;
    }
  }

  if (!response.ok) {
    const err = (parsed ?? {}) as ApiErrorPayload;
    const detailsMsg = err.details
      ? Object.entries(err.details)
          .map(([field, msg]) => `${field} : ${msg}`)
          .join(" ; ")
      : "";

    const message =
      detailsMsg ||
      err.message ||
      (response.status === 401
        ? "Session expirée ou identifiants invalides."
        : response.status === 403
          ? "Action refusée : droits insuffisants pour votre rôle."
          : `Erreur API (${response.status}).`);

    if (response.status === 401 && !skipAuth && unauthorizedHandler) {
      unauthorizedHandler();
    }

    throw new ApiClientError(message, response.status, err.details);
  }

  return parsed as T;
}

// --- DTOs Backend & Mappers ---

export interface AuthResponseDto {
  token: string;
  email: string;
  role: Role;
}

export interface AuthMeDto {
  email: string;
  roles: Array<string | { authority?: string }>;
}

export interface AgriculteurApiDto {
  id: number;
  nom: string;
  prenom: string;
  telephone: string;
  email: string;
  exploitationId: number;
  representant: boolean;
}

export interface ExploitationApiDto {
  id: number;
  siret: string;
  raisonSociale: string;
  formeJuridique: FormeJuridique;
  adresse: string;
  dateAdhesion: string;
  nbPartsSociales: number;
  representantId: number | null;
  membres: AgriculteurApiDto[];
}

export interface CategorieApiDto {
  id: number;
  libelle: string;
  uniteFacturation: UniteFacturation;
  avecChauffeurPossible: boolean;
  tarifs: Array<{
    annee: number;
    tarifHT: number;
  }>;
}

export interface MaterielApiDto {
  id: number;
  type: "AUTOMOTEUR" | "OUTIL_ATTELE";
  numeroInventaire: string;
  designation: string;
  marque: string;
  modele: string;
  dateAchat: string;
  prixAchat: number;
  etat: EtatMateriel;
  categorieId: number;
  categorie: string;
  responsableId: number;
  puissanceCh: number | null;
  compteurHoraire: number | null;
  immatriculation: string | null;
  largeurTravail: number | null;
  puissanceMinTracteur: number | null;
}

export interface ReservationApiDto {
  id: number;
  numero: string;
  dateDebut: string;
  dateFin: string;
  dateDemande: string;
  statut: StatutReservation;
  materielId: number;
  materielNumeroInventaire: string;
  materielEtat: EtatMateriel;
  demandeurId: number;
  exploitationRaisonSociale: string;
}

export interface BonDeTravailApiDto {
  id: number;
  numero: string;
  dateUtilisation: string;
  quantiteRealisee: number;
  commune: string;
  observations: string | null;
  compteurDepart: number | null;
  compteurRetour: number | null;
  heuresChauffeur: number | null;
  tauxHoraireChauffeur: number | null;
  montantHT: number;
  materielId: number;
  materielNumeroInventaire: string;
  utilisateurId: number;
  exploitationId: number;
  exploitationRaisonSociale: string;
  reservationId: number | null;
  chauffeurId: number | null;
  chauffeurNomComplet: string | null;
  factureId: number | null;
}

export interface SalarieApiDto {
  id: number;
  matricule: string;
  nom: string;
  prenom: string;
  dateEmbauche: string;
  poste: PosteSalarie;
  tauxHoraireFacturation: number;
}

export interface PieceApiDto {
  id: number;
  referenceFournisseur: string;
  libelle: string;
  prixUnitaire: number;
  quantiteStock: number;
}

export interface InterventionApiDto {
  id: number;
  numero: string;
  dateIntervention: string;
  type: TypeIntervention;
  dureeHeures: number;
  description: string;
  materielId: number;
  materielNumeroInventaire: string;
  mecanicienId: number;
  mecanicienNomComplet: string;
  bonOrigineId: number | null;
  montantFranchise: number | null;
  coutPieces: number;
  consommations: Array<{
    id: number;
    pieceId: number;
    referenceFournisseur: string;
    libelle: string;
    quantiteUtilisee: number;
    prixUnitaireApplique: number;
    cout: number;
  }>;
  factureId: number | null;
}

export interface FactureApiDto {
  id: number;
  numero: string;
  annee: number;
  mois: number;
  dateEmission: string;
  dateEcheance: string;
  statut: StatutFacture;
  datePaiement: string | null;
  exploitationId: number;
  exploitationRaisonSociale: string;
  destinataireNomComplet: string | null;
  totalHT: number;
  montantTVA: number;
  totalTTC: number;
  nombreBons: number;
  nombreFranchises: number;
  bonIds: number[];
  franchiseInterventionIds: number[];
}

export function mapExploitations(dtos: ExploitationApiDto[]): {
  exploitations: Exploitation[];
  agriculteurs: Agriculteur[];
} {
  const exploitations: Exploitation[] = dtos.map((e) => ({
    id: e.id,
    siret: e.siret,
    raisonSociale: e.raisonSociale,
    formeJuridique: e.formeJuridique,
    adresse: e.adresse,
    dateAdhesion: e.dateAdhesion,
    nbPartsSociales: e.nbPartsSociales,
    representantId: e.representantId ?? e.membres[0]?.id ?? 0,
  }));

  const agriculteurs: Agriculteur[] = dtos.flatMap((e) =>
    (e.membres ?? []).map((m) => ({
      id: m.id,
      nom: m.nom,
      prenom: m.prenom,
      telephone: m.telephone,
      email: m.email,
      exploitationId: m.exploitationId ?? e.id,
    }))
  );

  return { exploitations, agriculteurs };
}

export function mapCategoriesAndTarifs(dtos: CategorieApiDto[]): {
  categories: Categorie[];
  tarifs: Tarif[];
} {
  const categories: Categorie[] = dtos.map((c) => ({
    id: c.id,
    libelle: c.libelle,
    uniteFacturation: c.uniteFacturation,
    avecChauffeurPossible: c.avecChauffeurPossible,
  }));

  const tarifs: Tarif[] = dtos.flatMap((c) =>
    (c.tarifs ?? []).map((t) => ({
      id: c.id * 10000 + t.annee,
      annee: t.annee,
      tarifHT: Number(t.tarifHT),
      categorieId: c.id,
    }))
  );

  return { categories, tarifs };
}

export function mapMateriel(dto: MaterielApiDto): Materiel {
  if (dto.type === "AUTOMOTEUR") {
    return {
      id: dto.id,
      typeMateriel: "AUTOMOTEUR",
      numeroInventaire: dto.numeroInventaire,
      designation: dto.designation,
      marque: dto.marque,
      modele: dto.modele,
      dateAchat: dto.dateAchat,
      prixAchat: Number(dto.prixAchat),
      etat: dto.etat,
      categorieId: dto.categorieId,
      responsableId: dto.responsableId,
      puissanceCh: dto.puissanceCh ?? 0,
      compteurHoraire: Number(dto.compteurHoraire ?? 0),
      immatriculation: dto.immatriculation ?? "",
    };
  }
  return {
    id: dto.id,
    typeMateriel: "OUTIL_ATTELE",
    numeroInventaire: dto.numeroInventaire,
    designation: dto.designation,
    marque: dto.marque,
    modele: dto.modele,
    dateAchat: dto.dateAchat,
    prixAchat: Number(dto.prixAchat),
    etat: dto.etat,
    categorieId: dto.categorieId,
    responsableId: dto.responsableId,
    largeurTravail: Number(dto.largeurTravail ?? 0),
    puissanceMinTracteur: dto.puissanceMinTracteur ?? 0,
  };
}

export function mapReservation(dto: ReservationApiDto): Reservation {
  return {
    id: dto.id,
    numero: dto.numero,
    dateDebut: dto.dateDebut,
    dateFin: dto.dateFin,
    dateDemande: dto.dateDemande,
    statut: dto.statut,
    materielId: dto.materielId,
    demandeurId: dto.demandeurId,
  };
}

export function mapBon(dto: BonDeTravailApiDto): BonDeTravail {
  return {
    id: dto.id,
    numero: dto.numero,
    dateUtilisation: dto.dateUtilisation,
    quantiteRealisee: Number(dto.quantiteRealisee),
    commune: dto.commune,
    observations: dto.observations ?? undefined,
    compteurDepart:
      dto.compteurDepart !== null ? Number(dto.compteurDepart) : undefined,
    compteurRetour:
      dto.compteurRetour !== null ? Number(dto.compteurRetour) : undefined,
    heuresChauffeur:
      dto.heuresChauffeur !== null ? Number(dto.heuresChauffeur) : undefined,
    tauxHoraireChauffeur:
      dto.tauxHoraireChauffeur !== null
        ? Number(dto.tauxHoraireChauffeur)
        : undefined,
    materielId: dto.materielId,
    utilisateurId: dto.utilisateurId,
    reservationId: dto.reservationId ?? undefined,
    chauffeurId: dto.chauffeurId ?? undefined,
    factureId: dto.factureId ?? undefined,
  };
}

export function mapSalarie(dto: SalarieApiDto): Salarie {
  return {
    id: dto.id,
    matricule: dto.matricule,
    nom: dto.nom,
    prenom: dto.prenom,
    dateEmbauche: dto.dateEmbauche,
    poste: dto.poste,
    tauxHoraireFacturation: Number(dto.tauxHoraireFacturation),
  };
}

export function mapPiece(dto: PieceApiDto): Piece {
  return {
    id: dto.id,
    referenceFournisseur: dto.referenceFournisseur,
    libelle: dto.libelle,
    prixUnitaire: Number(dto.prixUnitaire),
    quantiteStock: dto.quantiteStock,
  };
}

export function mapIntervention(dto: InterventionApiDto): Intervention {
  return {
    id: dto.id,
    numero: dto.numero,
    dateIntervention: dto.dateIntervention,
    type: dto.type,
    dureeHeures: Number(dto.dureeHeures),
    description: dto.description,
    montantFranchise:
      dto.montantFranchise !== null ? Number(dto.montantFranchise) : undefined,
    materielId: dto.materielId,
    mecanicienId: dto.mecanicienId,
    bonOrigineId: dto.bonOrigineId ?? undefined,
    factureId: dto.factureId ?? undefined,
    consommations: (dto.consommations ?? []).map((c) => ({
      id: c.id,
      pieceId: c.pieceId,
      quantiteUtilisee: c.quantiteUtilisee,
      prixUnitaireApplique: Number(c.prixUnitaireApplique),
    })),
  };
}

export function mapFacture(dto: FactureApiDto): Facture {
  return {
    id: dto.id,
    numero: dto.numero,
    annee: dto.annee,
    mois: dto.mois,
    dateEmission: dto.dateEmission,
    statut: dto.statut,
    datePaiement: dto.datePaiement ?? undefined,
    exploitationId: dto.exploitationId,
  };
}

// --- Modules API ---

export const authApi = {
  login: (email: string, motDePasse: string) =>
    apiRequest<AuthResponseDto>("/api/auth/login", {
      method: "POST",
      body: { email, motDePasse },
      skipAuth: true,
    }),
  register: (email: string, motDePasse: string, role: Role) =>
    apiRequest<AuthResponseDto>("/api/auth/register", {
      method: "POST",
      body: { email, motDePasse, role },
      skipAuth: true,
    }),
  me: () => apiRequest<AuthMeDto>("/api/auth/me"),
};

export const adherentsApi = {
  listerExploitations: () =>
    apiRequest<ExploitationApiDto[]>("/api/exploitations"),
  creerExploitation: (payload: {
    siret: string;
    raisonSociale: string;
    formeJuridique: FormeJuridique;
    adresse: string;
    dateAdhesion: string;
    nbPartsSociales: number;
    representantInitial: {
      nom: string;
      prenom: string;
      telephone: string;
      email: string;
    };
  }) =>
    apiRequest<ExploitationApiDto>("/api/exploitations", {
      method: "POST",
      body: payload,
    }),
};

export const materielApi = {
  listerCategories: () => apiRequest<CategorieApiDto[]>("/api/categories"),
  creerCategorie: (payload: {
    libelle: string;
    uniteFacturation: UniteFacturation;
    avecChauffeurPossible: boolean;
  }) =>
    apiRequest<CategorieApiDto>("/api/categories", {
      method: "POST",
      body: payload,
    }),
  definirTarif: (categorieId: number, annee: number, tarifHT: number) =>
    apiRequest<CategorieApiDto>(`/api/categories/${categorieId}/tarifs/${annee}`, {
      method: "PUT",
      body: { tarifHT },
    }),
  listerMateriels: () => apiRequest<MaterielApiDto[]>("/api/materiels"),
  creerAutomoteur: (payload: {
    numeroInventaire: string;
    designation: string;
    marque: string;
    modele: string;
    dateAchat: string;
    prixAchat: number;
    categorieId: number;
    responsableId: number;
    puissanceCh: number;
    compteurHoraire: number;
    immatriculation?: string;
  }) =>
    apiRequest<MaterielApiDto>("/api/materiels/automoteurs", {
      method: "POST",
      body: payload,
    }),
  creerOutilAttele: (payload: {
    numeroInventaire: string;
    designation: string;
    marque: string;
    modele: string;
    dateAchat: string;
    prixAchat: number;
    categorieId: number;
    responsableId: number;
    largeurTravail: number;
    puissanceMinTracteur: number;
  }) =>
    apiRequest<MaterielApiDto>("/api/materiels/outils-atteles", {
      method: "POST",
      body: payload,
    }),
  changerEtat: (id: number, etat: EtatMateriel) =>
    apiRequest<MaterielApiDto>(`/api/materiels/${id}/etat?etat=${encodeURIComponent(etat)}`, {
      method: "PATCH",
    }),
};

export const reservationsApi = {
  lister: () => apiRequest<ReservationApiDto[]>("/api/reservations"),
  creer: (payload: {
    numero: string;
    dateDebut: string;
    dateFin: string;
    materielId: number;
    demandeurId: number;
  }) =>
    apiRequest<ReservationApiDto>("/api/reservations", {
      method: "POST",
      body: payload,
    }),
  confirmer: (id: number) =>
    apiRequest<ReservationApiDto>(`/api/reservations/${id}/confirmer`, {
      method: "PATCH",
    }),
  annuler: (id: number) =>
    apiRequest<ReservationApiDto>(`/api/reservations/${id}/annuler`, {
      method: "PATCH",
    }),
};

export const bonsApi = {
  lister: () => apiRequest<BonDeTravailApiDto[]>("/api/bons"),
  creer: (payload: {
    numero: string;
    dateUtilisation: string;
    quantiteRealisee: number;
    commune: string;
    observations?: string;
    compteurDepart?: number;
    compteurRetour?: number;
    materielId: number;
    utilisateurId: number;
    reservationId?: number;
    chauffeurId?: number;
    heuresChauffeur?: number;
  }) =>
    apiRequest<BonDeTravailApiDto>("/api/bons", {
      method: "POST",
      body: payload,
    }),
};

export const atelierApi = {
  listerSalaries: () => apiRequest<SalarieApiDto[]>("/api/salaries"),
  listerPieces: () => apiRequest<PieceApiDto[]>("/api/pieces"),
  listerInterventions: () =>
    apiRequest<InterventionApiDto[]>("/api/interventions"),
  creerIntervention: (payload: {
    numero: string;
    dateIntervention: string;
    type: TypeIntervention;
    dureeHeures: number;
    description: string;
    materielId: number;
    mecanicienId: number;
    bonOrigineId?: number;
    montantFranchise?: number;
  }) =>
    apiRequest<InterventionApiDto>("/api/interventions", {
      method: "POST",
      body: payload,
    }),
  consommerPiece: (
    interventionId: number,
    payload: { pieceId: number; quantite: number }
  ) =>
    apiRequest<InterventionApiDto>(
      `/api/interventions/${interventionId}/pieces`,
      {
        method: "POST",
        body: payload,
      }
    ),
};

export const facturationApi = {
  lister: () => apiRequest<FactureApiDto[]>("/api/factures"),
  creer: (payload: {
    numero: string;
    annee: number;
    mois: number;
    dateEmission: string;
    exploitationId: number;
    bonIds: number[];
    franchiseInterventionIds: number[];
  }) =>
    apiRequest<FactureApiDto>("/api/factures", {
      method: "POST",
      body: payload,
    }),
  enregistrerPaiement: (id: number, datePaiement: string) =>
    apiRequest<FactureApiDto>(`/api/factures/${id}/paiement`, {
      method: "PATCH",
      body: { datePaiement },
    }),
  verifierRetards: () =>
    apiRequest<FactureApiDto[]>("/api/factures/verifier-retards", {
      method: "POST",
    }),
};
