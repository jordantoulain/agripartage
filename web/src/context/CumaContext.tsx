"use client";

import React, {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useState,
} from "react";
import {
  adherentsApi,
  ApiClientError,
  atelierApi,
  authApi,
  bonsApi,
  clearStoredAuth,
  facturationApi,
  getStoredAuthMeta,
  getStoredToken,
  mapBon,
  mapCategoriesAndTarifs,
  mapExploitations,
  mapFacture,
  mapIntervention,
  mapMateriel,
  mapPiece,
  mapReservation,
  mapSalarie,
  materielApi,
  reservationsApi,
  setStoredAuth,
  setUnauthorizedHandler,
} from "@/lib/api";
import type {
  Agriculteur,
  BonDeTravail,
  Categorie,
  DemoSession,
  EtatMateriel,
  Exploitation,
  Facture,
  FormeJuridique,
  Intervention,
  Materiel,
  Piece,
  Reservation,
  Role,
  Salarie,
  Tarif,
  TypeIntervention,
  UniteFacturation,
} from "@/types/domain";

export interface ActionResult {
  ok: boolean;
  message: string;
}

interface CumaContextValue {
  exploitations: Exploitation[];
  agriculteurs: Agriculteur[];
  categories: Categorie[];
  tarifs: Tarif[];
  materiels: Materiel[];
  reservations: Reservation[];
  bons: BonDeTravail[];
  salaries: Salarie[];
  pieces: Piece[];
  interventions: Intervention[];
  factures: Facture[];
  session: DemoSession | null;
  authReady: boolean;
  loading: boolean;
  error: string | null;
  login: (email: string, motDePasse: string) => Promise<ActionResult>;
  register: (
    email: string,
    motDePasse: string,
    role: Role
  ) => Promise<ActionResult>;
  logout: () => void;
  refreshData: () => Promise<void>;
  updateMaterielEtat: (
    materielId: number,
    nouvelEtat: EtatMateriel
  ) => Promise<ActionResult>;
  createMateriel: (
    input:
      | {
          typeMateriel: "AUTOMOTEUR";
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
        }
      | {
          typeMateriel: "OUTIL_ATTELE";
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
        }
  ) => Promise<ActionResult>;
  createReservation: (input: {
    materielId: number;
    demandeurId: number;
    dateDebut: string;
    dateFin: string;
  }) => Promise<ActionResult>;
  confirmerReservation: (id: number) => Promise<ActionResult>;
  annulerReservation: (id: number) => Promise<ActionResult>;
  createBon: (input: {
    materielId: number;
    utilisateurId: number;
    reservationId?: number;
    dateUtilisation: string;
    quantiteRealisee: number;
    commune: string;
    observations?: string;
    compteurDepart?: number;
    compteurRetour?: number;
    chauffeurId?: number;
    heuresChauffeur?: number;
  }) => Promise<ActionResult>;
  createIntervention: (input: {
    materielId: number;
    mecanicienId: number;
    dateIntervention: string;
    type: TypeIntervention;
    dureeHeures: number;
    description: string;
    bonOrigineId?: number;
    montantFranchise?: number;
    piecesUtilisees: Array<{ pieceId: number; quantiteUtilisee: number }>;
  }) => Promise<ActionResult>;
  marquerFacturePayee: (
    factureId: number,
    datePaiement?: string
  ) => Promise<ActionResult>;
  genererFactureMois: (
    exploitationId: number,
    annee: number,
    mois: number
  ) => Promise<ActionResult>;
  verifierRetardsFactures: () => Promise<ActionResult>;
  updateTarif: (
    categorieId: number,
    annee: number,
    tarifHT: number
  ) => Promise<ActionResult>;
  createCategorie: (input: {
    libelle: string;
    uniteFacturation: UniteFacturation;
    avecChauffeurPossible: boolean;
    anneeTarif?: number;
    tarifHT?: number;
  }) => Promise<ActionResult>;
  createExploitation: (input: {
    siret: string;
    raisonSociale: string;
    formeJuridique: FormeJuridique;
    adresse: string;
    dateAdhesion: string;
    nbPartsSociales: number;
    representant: {
      nom: string;
      prenom: string;
      telephone: string;
      email: string;
    };
  }) => Promise<ActionResult>;
}

const CumaContext = createContext<CumaContextValue | null>(null);

function extractRoleFromRoles(
  roles: Array<string | { authority?: string }>,
  fallback: Role
): Role {
  const names = roles
    .map((r) => (typeof r === "string" ? r : (r?.authority ?? "")))
    .filter(Boolean);
  if (names.some((r) => r.includes("ADMIN"))) return "ADMIN";
  if (names.some((r) => r.includes("SALARIE"))) return "SALARIE";
  if (names.some((r) => r.includes("AGRICULTEUR"))) return "AGRICULTEUR";
  return fallback;
}

function buildSession(
  email: string,
  role: Role,
  agriculteurs: Agriculteur[],
  exploitations: Exploitation[]
): DemoSession {
  const ag = agriculteurs.find(
    (a) => a.email.toLowerCase() === email.toLowerCase()
  );
  const exp = ag
    ? exploitations.find((e) => e.id === ag.exploitationId)
    : undefined;

  const fallbackLabel =
    role === "ADMIN"
      ? "Administrateur CUMA"
      : role === "SALARIE"
        ? "Salarié CUMA"
        : email.split("@")[0];

  return {
    email,
    role,
    nomComplet: ag ? `${ag.prenom} ${ag.nom}` : fallbackLabel,
    exploitation: exp?.raisonSociale,
  };
}

function toErrorMessage(err: unknown, fallback: string): string {
  if (err instanceof ApiClientError) return err.message;
  if (err instanceof Error && err.message) return err.message;
  return fallback;
}

function nextSequentialCode(
  existing: string[],
  prefix: string,
  digits: number,
  startAt = 1
): string {
  let maxNum = startAt - 1;
  const escapedPrefix = prefix.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
  const re = new RegExp(`^${escapedPrefix}(\\d+)$`);
  for (const val of existing) {
    const match = val.trim().match(re);
    if (match) {
      const parsed = Number.parseInt(match[1], 10);
      if (!Number.isNaN(parsed) && parsed > maxNum) {
        maxNum = parsed;
      }
    }
  }
  let candidate = maxNum + 1;
  let formatted = `${prefix}${String(candidate).padStart(digits, "0")}`;
  while (existing.includes(formatted)) {
    candidate += 1;
    formatted = `${prefix}${String(candidate).padStart(digits, "0")}`;
  }
  return formatted;
}

function toLocalDateTimeSecond(value: string): string {
  return value.length === 16 ? `${value}:00` : value;
}

export function CumaProvider({ children }: { children: React.ReactNode }) {
  const [exploitations, setExploitations] = useState<Exploitation[]>([]);
  const [agriculteurs, setAgriculteurs] = useState<Agriculteur[]>([]);
  const [categories, setCategories] = useState<Categorie[]>([]);
  const [tarifs, setTarifs] = useState<Tarif[]>([]);
  const [materiels, setMateriels] = useState<Materiel[]>([]);
  const [reservations, setReservations] = useState<Reservation[]>([]);
  const [bons, setBons] = useState<BonDeTravail[]>([]);
  const [salaries, setSalaries] = useState<Salarie[]>([]);
  const [pieces, setPieces] = useState<Piece[]>([]);
  const [interventions, setInterventions] = useState<Intervention[]>([]);
  const [factures, setFactures] = useState<Facture[]>([]);

  const [session, setSession] = useState<DemoSession | null>(null);
  const [authReady, setAuthReady] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const resetAllState = useCallback(() => {
    setExploitations([]);
    setAgriculteurs([]);
    setCategories([]);
    setTarifs([]);
    setMateriels([]);
    setReservations([]);
    setBons([]);
    setSalaries([]);
    setPieces([]);
    setInterventions([]);
    setFactures([]);
    setSession(null);
    setError(null);
  }, []);

  const logout = useCallback(() => {
    clearStoredAuth();
    resetAllState();
  }, [resetAllState]);

  useEffect(() => {
    setUnauthorizedHandler(() => {
      clearStoredAuth();
      resetAllState();
    });
    return () => setUnauthorizedHandler(null);
  }, [resetAllState]);

  const loadDomainData = useCallback(
    async (authEmail: string, authRole: Role) => {
      setLoading(true);
      setError(null);
      try {
        const [
          expDtos,
          catDtos,
          matDtos,
          resDtos,
          bonDtos,
          salDtos,
          pieceDtos,
          interDtos,
          facDtos,
        ] = await Promise.all([
          adherentsApi.listerExploitations(),
          materielApi.listerCategories(),
          materielApi.listerMateriels(),
          reservationsApi.lister(),
          bonsApi.lister(),
          atelierApi.listerSalaries(),
          atelierApi.listerPieces(),
          atelierApi.listerInterventions(),
          facturationApi.lister(),
        ]);

        const mappedExp = mapExploitations(expDtos);
        const mappedCat = mapCategoriesAndTarifs(catDtos);

        setExploitations(mappedExp.exploitations);
        setAgriculteurs(mappedExp.agriculteurs);
        setCategories(mappedCat.categories);
        setTarifs(mappedCat.tarifs);
        setMateriels(matDtos.map(mapMateriel));
        setReservations(resDtos.map(mapReservation));
        setBons(bonDtos.map(mapBon));
        setSalaries(salDtos.map(mapSalarie));
        setPieces(pieceDtos.map(mapPiece));
        setInterventions(interDtos.map(mapIntervention));
        setFactures(facDtos.map(mapFacture));
        setSession(
          buildSession(
            authEmail,
            authRole,
            mappedExp.agriculteurs,
            mappedExp.exploitations
          )
        );
      } catch (err) {
        setError(
          toErrorMessage(err, "Erreur lors du chargement des données CUMA.")
        );
      } finally {
        setLoading(false);
      }
    },
    []
  );

  const refreshData = useCallback(async () => {
    const meta = getStoredAuthMeta();
    if (!meta && !session) return;
    const email = session?.email ?? meta?.email ?? "";
    const role = session?.role ?? meta?.role ?? "AGRICULTEUR";
    if (!email) return;
    await loadDomainData(email, role);
  }, [loadDomainData, session]);

  // Initialisation de session depuis le JWT stocké
  useEffect(() => {
    let cancelled = false;
    async function initAuth() {
      const token = getStoredToken();
      const storedMeta = getStoredAuthMeta();
      if (!token) {
        if (!cancelled) setAuthReady(true);
        return;
      }

      try {
        const me = await authApi.me();
        if (cancelled) return;
        const role = extractRoleFromRoles(
          me.roles ?? [],
          storedMeta?.role ?? "AGRICULTEUR"
        );
        setStoredAuth(token, me.email, role);
        setSession(buildSession(me.email, role, [], []));
        await loadDomainData(me.email, role);
      } catch (err) {
        if (!cancelled) {
          if (
            err instanceof ApiClientError &&
            (err.status === 401 || err.status === 403)
          ) {
            clearStoredAuth();
            resetAllState();
          } else {
            const fallbackEmail = storedMeta?.email ?? "";
            const fallbackRole = storedMeta?.role ?? "AGRICULTEUR";
            if (fallbackEmail) {
              setSession(buildSession(fallbackEmail, fallbackRole, [], []));
              setError(
                toErrorMessage(
                  err,
                  "Impossible de vérifier la session auprès de l'API."
                )
              );
            } else {
              clearStoredAuth();
              resetAllState();
            }
          }
        }
      } finally {
        if (!cancelled) setAuthReady(true);
      }
    }

    initAuth();
    return () => {
      cancelled = true;
    };
  }, [loadDomainData, resetAllState]);

  const login = useCallback(
    async (email: string, motDePasse: string): Promise<ActionResult> => {
      try {
        const res = await authApi.login(email.trim(), motDePasse);
        setStoredAuth(res.token, res.email, res.role);
        await loadDomainData(res.email, res.role);
        setAuthReady(true);
        return { ok: true, message: "Connexion réussie." };
      } catch (err) {
        return {
          ok: false,
          message: toErrorMessage(err, "Identifiants invalides."),
        };
      }
    },
    [loadDomainData]
  );

  const register = useCallback(
    async (
      email: string,
      motDePasse: string,
      role: Role
    ): Promise<ActionResult> => {
      try {
        const res = await authApi.register(email.trim(), motDePasse, role);
        setStoredAuth(res.token, res.email, res.role);
        await loadDomainData(res.email, res.role);
        setAuthReady(true);
        return { ok: true, message: "Compte créé et connecté." };
      } catch (err) {
        return {
          ok: false,
          message: toErrorMessage(err, "Impossible de créer le compte."),
        };
      }
    },
    [loadDomainData]
  );

  const updateMaterielEtat = useCallback(
    async (
      materielId: number,
      nouvelEtat: EtatMateriel
    ): Promise<ActionResult> => {
      try {
        const updated = await materielApi.changerEtat(materielId, nouvelEtat);
        await refreshData();
        return {
          ok: true,
          message: `État de ${updated.numeroInventaire} mis à jour.`,
        };
      } catch (err) {
        return {
          ok: false,
          message: toErrorMessage(err, "Impossible de modifier l'état."),
        };
      }
    },
    [refreshData]
  );

  const createMateriel = useCallback(
    async (
      input:
        | {
            typeMateriel: "AUTOMOTEUR";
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
          }
        | {
            typeMateriel: "OUTIL_ATTELE";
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
          }
    ): Promise<ActionResult> => {
      try {
        const created =
          input.typeMateriel === "AUTOMOTEUR"
            ? await materielApi.creerAutomoteur({
                numeroInventaire: input.numeroInventaire.trim(),
                designation: input.designation.trim(),
                marque: input.marque.trim(),
                modele: input.modele.trim(),
                dateAchat: input.dateAchat,
                prixAchat: input.prixAchat,
                categorieId: input.categorieId,
                responsableId: input.responsableId,
                puissanceCh: input.puissanceCh,
                compteurHoraire: input.compteurHoraire,
                immatriculation: input.immatriculation?.trim() || undefined,
              })
            : await materielApi.creerOutilAttele({
                numeroInventaire: input.numeroInventaire.trim(),
                designation: input.designation.trim(),
                marque: input.marque.trim(),
                modele: input.modele.trim(),
                dateAchat: input.dateAchat,
                prixAchat: input.prixAchat,
                categorieId: input.categorieId,
                responsableId: input.responsableId,
                largeurTravail: input.largeurTravail,
                puissanceMinTracteur: input.puissanceMinTracteur,
              });
        await refreshData();
        return {
          ok: true,
          message: `Matériel ${created.numeroInventaire} enregistré.`,
        };
      } catch (err) {
        return {
          ok: false,
          message: toErrorMessage(
            err,
            "Impossible d'enregistrer le matériel."
          ),
        };
      }
    },
    [refreshData]
  );

  const createReservation = useCallback(
    async (input: {
      materielId: number;
      demandeurId: number;
      dateDebut: string;
      dateFin: string;
    }): Promise<ActionResult> => {
      try {
        const numero = nextSequentialCode(
          reservations.map((r) => r.numero),
          "R-",
          4,
          395
        );
        const created = await reservationsApi.creer({
          numero,
          dateDebut: toLocalDateTimeSecond(input.dateDebut),
          dateFin: toLocalDateTimeSecond(input.dateFin),
          materielId: input.materielId,
          demandeurId: input.demandeurId,
        });
        await refreshData();
        return {
          ok: true,
          message: `Demande de réservation ${created.numero} enregistrée.`,
        };
      } catch (err) {
        return {
          ok: false,
          message: toErrorMessage(
            err,
            "Impossible d'enregistrer la réservation."
          ),
        };
      }
    },
    [refreshData, reservations]
  );

  const confirmerReservation = useCallback(
    async (id: number): Promise<ActionResult> => {
      try {
        const updated = await reservationsApi.confirmer(id);
        await refreshData();
        return {
          ok: true,
          message: `Réservation ${updated.numero} confirmée.`,
        };
      } catch (err) {
        return {
          ok: false,
          message: toErrorMessage(err, "Impossible de confirmer la réservation."),
        };
      }
    },
    [refreshData]
  );

  const annulerReservation = useCallback(
    async (id: number): Promise<ActionResult> => {
      try {
        const updated = await reservationsApi.annuler(id);
        await refreshData();
        return {
          ok: true,
          message: `Réservation ${updated.numero} annulée.`,
        };
      } catch (err) {
        return {
          ok: false,
          message: toErrorMessage(err, "Impossible d'annuler la réservation."),
        };
      }
    },
    [refreshData]
  );

  const createBon = useCallback(
    async (input: {
      materielId: number;
      utilisateurId: number;
      reservationId?: number;
      dateUtilisation: string;
      quantiteRealisee: number;
      commune: string;
      observations?: string;
      compteurDepart?: number;
      compteurRetour?: number;
      chauffeurId?: number;
      heuresChauffeur?: number;
    }): Promise<ActionResult> => {
      try {
        const numero = nextSequentialCode(
          bons.map((b) => b.numero),
          "",
          4,
          419
        );
        const created = await bonsApi.creer({
          numero,
          dateUtilisation: input.dateUtilisation,
          quantiteRealisee: input.quantiteRealisee,
          commune: input.commune,
          observations: input.observations?.trim() || undefined,
          compteurDepart: input.compteurDepart,
          compteurRetour: input.compteurRetour,
          materielId: input.materielId,
          utilisateurId: input.utilisateurId,
          reservationId: input.reservationId,
          chauffeurId: input.chauffeurId,
          heuresChauffeur: input.heuresChauffeur,
        });
        await refreshData();
        return {
          ok: true,
          message: `Bon de travail n° ${created.numero} enregistré.`,
        };
      } catch (err) {
        return {
          ok: false,
          message: toErrorMessage(
            err,
            "Impossible d'enregistrer le bon de travail."
          ),
        };
      }
    },
    [bons, refreshData]
  );

  const createIntervention = useCallback(
    async (input: {
      materielId: number;
      mecanicienId: number;
      dateIntervention: string;
      type: TypeIntervention;
      dureeHeures: number;
      description: string;
      bonOrigineId?: number;
      montantFranchise?: number;
      piecesUtilisees: Array<{ pieceId: number; quantiteUtilisee: number }>;
    }): Promise<ActionResult> => {
      try {
        const annee = new Date(input.dateIntervention).getFullYear() || 2026;
        const numero = nextSequentialCode(
          interventions.map((i) => i.numero),
          `A-${annee}-`,
          3,
          99
        );
        const created = await atelierApi.creerIntervention({
          numero,
          dateIntervention: input.dateIntervention,
          type: input.type,
          dureeHeures: input.dureeHeures,
          description: input.description,
          materielId: input.materielId,
          mecanicienId: input.mecanicienId,
          bonOrigineId: input.bonOrigineId,
          montantFranchise: input.montantFranchise,
        });

        for (const p of input.piecesUtilisees) {
          if (p.quantiteUtilisee > 0) {
            await atelierApi.consommerPiece(created.id, {
              pieceId: p.pieceId,
              quantite: p.quantiteUtilisee,
            });
          }
        }

        await refreshData();
        return {
          ok: true,
          message: `Fiche d'atelier ${created.numero} enregistrée.`,
        };
      } catch (err) {
        await refreshData();
        return {
          ok: false,
          message: toErrorMessage(
            err,
            "Impossible d'enregistrer la fiche d'atelier."
          ),
        };
      }
    },
    [interventions, refreshData]
  );

  const marquerFacturePayee = useCallback(
    async (
      factureId: number,
      datePaiement: string = new Date().toISOString().slice(0, 10)
    ): Promise<ActionResult> => {
      try {
        const updated = await facturationApi.enregistrerPaiement(
          factureId,
          datePaiement
        );
        await refreshData();
        return {
          ok: true,
          message: `Facture ${updated.numero} marquée comme payée.`,
        };
      } catch (err) {
        return {
          ok: false,
          message: toErrorMessage(err, "Impossible d'enregistrer le paiement."),
        };
      }
    },
    [refreshData]
  );

  const genererFactureMois = useCallback(
    async (
      exploitationId: number,
      annee: number,
      mois: number
    ): Promise<ActionResult> => {
      try {
        const bonsEligibles = bons.filter((b) => {
          if (b.factureId !== undefined) return false;
          const ag = agriculteurs.find((a) => a.id === b.utilisateurId);
          if (!ag || ag.exploitationId !== exploitationId) return false;
          const d = new Date(b.dateUtilisation);
          return d.getFullYear() === annee && d.getMonth() + 1 === mois;
        });

        const bonIdsSet = new Set(bonsEligibles.map((b) => b.id));
        const franchisesEligibles = interventions.filter((i) => {
          if (i.factureId !== undefined || i.type !== "REPARATION_CASSE") {
            return false;
          }
          if (!i.montantFranchise || i.montantFranchise <= 0) return false;
          if (!i.bonOrigineId) return false;
          if (bonIdsSet.has(i.bonOrigineId)) return true;
          const bonOrigine = bons.find((b) => b.id === i.bonOrigineId);
          if (!bonOrigine) return false;
          const ag = agriculteurs.find((a) => a.id === bonOrigine.utilisateurId);
          return ag?.exploitationId === exploitationId;
        });

        if (bonsEligibles.length === 0 && franchisesEligibles.length === 0) {
          return {
            ok: false,
            message:
              "Aucun bon non facturé ni franchise pour cette exploitation sur cette période.",
          };
        }

        const numero = nextSequentialCode(
          factures.map((f) => f.numero),
          `${annee}-`,
          4,
          1
        );

        const created = await facturationApi.creer({
          numero,
          annee,
          mois,
          dateEmission: new Date().toISOString().slice(0, 10),
          exploitationId,
          bonIds: bonsEligibles.map((b) => b.id),
          franchiseInterventionIds: franchisesEligibles.map((i) => i.id),
        });
        await refreshData();
        return {
          ok: true,
          message: `Facture ${created.numero} émise (${created.nombreBons} bon(s), ${created.nombreFranchises} franchise(s)).`,
        };
      } catch (err) {
        return {
          ok: false,
          message: toErrorMessage(err, "Impossible d'émettre la facture."),
        };
      }
    },
    [agriculteurs, bons, factures, interventions, refreshData]
  );

  const verifierRetardsFactures = useCallback(async (): Promise<ActionResult> => {
    try {
      const retards = await facturationApi.verifierRetards();
      await refreshData();
      return {
        ok: true,
        message: `${retards.length} facture(s) en retard détectée(s).`,
      };
    } catch (err) {
      return {
        ok: false,
        message: toErrorMessage(
          err,
          "Impossible de vérifier les retards de paiement."
        ),
      };
    }
  }, [refreshData]);

  const updateTarif = useCallback(
    async (
      categorieId: number,
      annee: number,
      tarifHT: number
    ): Promise<ActionResult> => {
      try {
        await materielApi.definirTarif(categorieId, annee, tarifHT);
        await refreshData();
        return { ok: true, message: `Tarif ${annee} mis à jour.` };
      } catch (err) {
        return {
          ok: false,
          message: toErrorMessage(err, "Impossible de modifier le tarif."),
        };
      }
    },
    [refreshData]
  );

  const createCategorie = useCallback(
    async (input: {
      libelle: string;
      uniteFacturation: UniteFacturation;
      avecChauffeurPossible: boolean;
      anneeTarif?: number;
      tarifHT?: number;
    }): Promise<ActionResult> => {
      try {
        const created = await materielApi.creerCategorie({
          libelle: input.libelle.trim(),
          uniteFacturation: input.uniteFacturation,
          avecChauffeurPossible: input.avecChauffeurPossible,
        });
        if (input.tarifHT && input.tarifHT > 0) {
          await materielApi.definirTarif(
            created.id,
            input.anneeTarif ?? 2026,
            input.tarifHT
          );
        }
        await refreshData();
        return {
          ok: true,
          message: `Catégorie "${created.libelle}" créée.`,
        };
      } catch (err) {
        await refreshData();
        return {
          ok: false,
          message: toErrorMessage(err, "Impossible de créer la catégorie."),
        };
      }
    },
    [refreshData]
  );

  const createExploitation = useCallback(
    async (input: {
      siret: string;
      raisonSociale: string;
      formeJuridique: FormeJuridique;
      adresse: string;
      dateAdhesion: string;
      nbPartsSociales: number;
      representant: {
        nom: string;
        prenom: string;
        telephone: string;
        email: string;
      };
    }): Promise<ActionResult> => {
      try {
        const created = await adherentsApi.creerExploitation({
          siret: input.siret.trim(),
          raisonSociale: input.raisonSociale.trim(),
          formeJuridique: input.formeJuridique,
          adresse: input.adresse.trim(),
          dateAdhesion: input.dateAdhesion,
          nbPartsSociales: input.nbPartsSociales,
          representantInitial: {
            nom: input.representant.nom.trim(),
            prenom: input.representant.prenom.trim(),
            telephone: input.representant.telephone.trim(),
            email: input.representant.email.trim(),
          },
        });
        await refreshData();
        return {
          ok: true,
          message: `Exploitation ${created.raisonSociale} créée.`,
        };
      } catch (err) {
        return {
          ok: false,
          message: toErrorMessage(
            err,
            "Impossible de créer l'exploitation."
          ),
        };
      }
    },
    [refreshData]
  );

  return (
    <CumaContext.Provider
      value={{
        exploitations,
        agriculteurs,
        categories,
        tarifs,
        materiels,
        reservations,
        bons,
        salaries,
        pieces,
        interventions,
        factures,
        session,
        authReady,
        loading,
        error,
        login,
        register,
        logout,
        refreshData,
        updateMaterielEtat,
        createMateriel,
        createReservation,
        confirmerReservation,
        annulerReservation,
        createBon,
        createIntervention,
        marquerFacturePayee,
        genererFactureMois,
        verifierRetardsFactures,
        updateTarif,
        createCategorie,
        createExploitation,
      }}
    >
      {children}
    </CumaContext.Provider>
  );
}

export function useCuma() {
  const ctx = useContext(CumaContext);
  if (!ctx) {
    throw new Error("useCuma must be used inside CumaProvider");
  }
  return ctx;
}
