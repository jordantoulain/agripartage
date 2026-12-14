"use client";

import React, { useMemo, useState } from "react";
import { Plus, Search } from "lucide-react";
import { AppShell } from "@/components/AppShell";
import {
  DrawerPanel,
  FlatButton,
  FlatInput,
  FlatSelect,
  NoticeBanner,
  PageHeader,
  StatusBadge,
  Surface,
  type Tone,
} from "@/components/ui";
import { useCuma } from "@/context/CumaContext";
import {
  ETAT_MATERIEL_LABELS,
  UNITE_FACTURATION_FULL,
  formatDate,
  formatEuros,
  getCategorieOfMateriel,
  getMaterielCoutEntretien,
  getTarifPourAnnee,
} from "@/lib/cuma";
import type { EtatMateriel, Materiel, UniteFacturation } from "@/types/domain";

function etatTone(etat: EtatMateriel): Tone {
  if (etat === "DISPONIBLE") return "success";
  if (etat === "EN_REVISION") return "warning";
  if (etat === "EN_PANNE") return "danger";
  return "neutral";
}

export default function MaterielPage() {
  const {
    materiels,
    categories,
    tarifs,
    agriculteurs,
    interventions,
    session,
    updateMaterielEtat,
    createMateriel,
    updateTarif,
    createCategorie,
  } = useCuma();

  const canEditEtat =
    session?.role === "ADMIN" || session?.role === "SALARIE";
  const canEditTarif = session?.role === "ADMIN";
  const canCreateMateriel = session?.role === "ADMIN";

  const [tab, setTab] = useState<"parc" | "tarifs">("parc");
  const [filterEtat, setFilterEtat] = useState<EtatMateriel | "TOUS">("TOUS");
  const [search, setSearch] = useState("");
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [feedback, setFeedback] = useState<{
    ok: boolean;
    message: string;
  } | null>(null);

  const [editTarifCatId, setEditTarifCatId] = useState<number | null>(null);
  const [editTarifVal, setEditTarifVal] = useState<string>("");

  const [createOpen, setCreateOpen] = useState(false);
  const [typeMateriel, setTypeMateriel] = useState<"AUTOMOTEUR" | "OUTIL_ATTELE">(
    "AUTOMOTEUR"
  );
  const [numeroInventaire, setNumeroInventaire] = useState("");
  const [designation, setDesignation] = useState("");
  const [marque, setMarque] = useState("");
  const [modele, setModele] = useState("");
  const [dateAchat, setDateAchat] = useState("2026-01-15");
  const [prixAchat, setPrixAchat] = useState("");
  const [categorieId, setCategorieId] = useState<number>(0);
  const [responsableId, setResponsableId] = useState<number>(0);
  const [puissanceCh, setPuissanceCh] = useState("150");
  const [compteurHoraire, setCompteurHoraire] = useState("0");
  const [immatriculation, setImmatriculation] = useState("");
  const [largeurTravail, setLargeurTravail] = useState("3.00");
  const [puissanceMinTracteur, setPuissanceMinTracteur] = useState("110");

  const [catDrawerOpen, setCatDrawerOpen] = useState(false);
  const [catLibelle, setCatLibelle] = useState("");
  const [catUnite, setCatUnite] = useState<UniteFacturation>("HEURE");
  const [catChauffeur, setCatChauffeur] = useState(true);
  const [catTarif2026, setCatTarif2026] = useState("");

  const activeCategorieId = categories.some((c) => c.id === categorieId)
    ? categorieId
    : (categories[0]?.id ?? 0);
  const activeResponsableId = agriculteurs.some((a) => a.id === responsableId)
    ? responsableId
    : (agriculteurs[0]?.id ?? 0);

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    return materiels.filter((m) => {
      if (filterEtat !== "TOUS" && m.etat !== filterEtat) return false;
      if (!q) return true;
      return (
        m.numeroInventaire.toLowerCase().includes(q) ||
        m.designation.toLowerCase().includes(q) ||
        m.marque.toLowerCase().includes(q) ||
        m.modele.toLowerCase().includes(q)
      );
    });
  }, [materiels, filterEtat, search]);

  const selectedMateriel: Materiel | undefined = materiels.find(
    (m) => m.id === selectedId
  );

  const handleChangeEtat = async (id: number, etat: EtatMateriel) => {
    const res = await updateMaterielEtat(id, etat);
    setFeedback(res);
  };

  const handleSaveTarif = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!editTarifCatId) return;
    const val = Number.parseFloat(editTarifVal);
    const res = await updateTarif(editTarifCatId, 2026, val);
    setFeedback(res);
    if (res.ok) setEditTarifCatId(null);
  };

  const handleCreateMateriel = async (e: React.FormEvent) => {
    e.preventDefault();
    const common = {
      numeroInventaire,
      designation,
      marque,
      modele,
      dateAchat,
      prixAchat: Number.parseFloat(prixAchat) || 0,
      categorieId: activeCategorieId,
      responsableId: activeResponsableId,
    };
    const res =
      typeMateriel === "AUTOMOTEUR"
        ? await createMateriel({
            ...common,
            typeMateriel: "AUTOMOTEUR",
            puissanceCh: Number.parseInt(puissanceCh, 10) || 1,
            compteurHoraire: Number.parseFloat(compteurHoraire) || 0,
            immatriculation: immatriculation.trim() || undefined,
          })
        : await createMateriel({
            ...common,
            typeMateriel: "OUTIL_ATTELE",
            largeurTravail: Number.parseFloat(largeurTravail) || 0.01,
            puissanceMinTracteur:
              Number.parseInt(puissanceMinTracteur, 10) || 1,
          });
    setFeedback(res);
    if (res.ok) {
      setCreateOpen(false);
      setNumeroInventaire("");
      setDesignation("");
      setMarque("");
      setModele("");
      setPrixAchat("");
      setImmatriculation("");
    }
  };

  const handleCreateCategorie = async (e: React.FormEvent) => {
    e.preventDefault();
    const tarif = catTarif2026 ? Number.parseFloat(catTarif2026) : undefined;
    const res = await createCategorie({
      libelle: catLibelle,
      uniteFacturation: catUnite,
      avecChauffeurPossible: catChauffeur,
      anneeTarif: 2026,
      tarifHT: tarif && !Number.isNaN(tarif) ? tarif : undefined,
    });
    setFeedback(res);
    if (res.ok) {
      setCatDrawerOpen(false);
      setCatLibelle("");
      setCatTarif2026("");
    }
  };

  return (
    <AppShell>
      <div className="space-y-6">
        <PageHeader
          title="Matériel & Tarifs"
          subtitle="Inventaire du parc (automoteurs et outils attelés) et grille tarifaire votée en AG."
          action={
            <div className="flex flex-wrap items-center gap-3">
              <div className="flex bg-[#eaeae4] p-1">
                <button
                  type="button"
                  onClick={() => setTab("parc")}
                  className={`cursor-pointer px-4 py-1.5 text-xs font-medium transition-colors ${
                    tab === "parc"
                      ? "bg-[#1e4d3b] text-white"
                      : "text-[#5c615b] hover:text-[#171a17]"
                  }`}
                >
                  Parc matériel ({materiels.length})
                </button>
                <button
                  type="button"
                  onClick={() => setTab("tarifs")}
                  className={`cursor-pointer px-4 py-1.5 text-xs font-medium transition-colors ${
                    tab === "tarifs"
                      ? "bg-[#1e4d3b] text-white"
                      : "text-[#5c615b] hover:text-[#171a17]"
                  }`}
                >
                  Tarifs annuels ({categories.length})
                </button>
              </div>
              {tab === "parc" && canCreateMateriel && (
                <FlatButton onClick={() => setCreateOpen(true)}>
                  <Plus className="h-4 w-4" strokeWidth={1.75} />
                  <span>Nouveau matériel</span>
                </FlatButton>
              )}
              {tab === "tarifs" && canEditTarif && (
                <FlatButton onClick={() => setCatDrawerOpen(true)}>
                  <Plus className="h-4 w-4" strokeWidth={1.75} />
                  <span>Nouvelle catégorie</span>
                </FlatButton>
              )}
            </div>
          }
        />

        {feedback && (
          <NoticeBanner
            tone={feedback.ok ? "success" : "danger"}
            message={feedback.message}
            onClose={() => setFeedback(null)}
          />
        )}

        {tab === "parc" ? (
          <Surface className="p-6">
            <div className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
              <div className="flex flex-wrap gap-1.5">
                {(
                  [
                    "TOUS",
                    "DISPONIBLE",
                    "EN_REVISION",
                    "EN_PANNE",
                    "REFORME",
                  ] as const
                ).map((etat) => (
                  <button
                    key={etat}
                    type="button"
                    onClick={() => setFilterEtat(etat)}
                    className={`cursor-pointer px-3 py-1.5 text-xs font-medium transition-colors ${
                      filterEtat === etat
                        ? "bg-[#1e4d3b] text-white"
                        : "bg-[#f4f4f0] text-[#5c615b] hover:bg-[#eaeae4] hover:text-[#171a17]"
                    }`}
                  >
                    {etat === "TOUS" ? "Tous" : ETAT_MATERIEL_LABELS[etat]}
                  </button>
                ))}
              </div>

              <div className="relative w-full md:w-72">
                <Search
                  className="pointer-events-none absolute top-2.5 left-3 h-4 w-4 text-[#848982]"
                  strokeWidth={1.75}
                />
                <input
                  type="text"
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                  placeholder="Code, marque, modèle..."
                  className="w-full bg-[#efefe9] py-2 pr-3 pl-9 text-sm text-[#171a17] placeholder:text-[#848982] focus:bg-[#e5e9e2] focus:outline-none"
                />
              </div>
            </div>

            <div className="mt-6 overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead>
                  <tr className="bg-[#f4f4f0] text-xs font-medium uppercase tracking-wider text-[#5c615b]">
                    <th className="px-3 py-2.5">Code</th>
                    <th className="px-3 py-2.5">Matériel</th>
                    <th className="px-3 py-2.5">Catégorie</th>
                    <th className="px-3 py-2.5">Spécification</th>
                    <th className="px-3 py-2.5">Responsable</th>
                    <th className="px-3 py-2.5">Tarif 2026</th>
                    <th className="px-3 py-2.5">État</th>
                    <th className="px-3 py-2.5 text-right">Détails</th>
                  </tr>
                </thead>
                <tbody>
                  {filtered.map((m, idx) => {
                    const cat = getCategorieOfMateriel(m, categories);
                    const resp = agriculteurs.find(
                      (a) => a.id === m.responsableId
                    );
                    const tarif2026 = cat
                      ? getTarifPourAnnee(cat.id, 2026, tarifs)
                      : 0;
                    return (
                      <tr
                        key={m.id}
                        className={idx % 2 === 1 ? "bg-[#fafaf7]" : "bg-white"}
                      >
                        <td className="px-3 py-3.5 font-mono text-xs font-semibold text-[#171a17]">
                          {m.numeroInventaire}
                        </td>
                        <td className="px-3 py-3.5">
                          <div className="font-medium text-[#171a17]">
                            {m.marque} {m.modele}
                          </div>
                          <div className="text-xs text-[#5c615b]">
                            {m.designation}
                          </div>
                        </td>
                        <td className="px-3 py-3.5 text-xs text-[#5c615b]">
                          {cat?.libelle}
                        </td>
                        <td className="px-3 py-3.5 text-xs text-[#5c615b] tabular-nums">
                          {m.typeMateriel === "AUTOMOTEUR" ? (
                            <div>
                              <span>{m.puissanceCh} ch</span>
                              <span className="mx-1.5 text-[#c8cbc3]">·</span>
                              <span>{m.compteurHoraire.toFixed(1)} h</span>
                            </div>
                          ) : (
                            <div>
                              <span>{m.largeurTravail.toFixed(2)} m</span>
                              <span className="mx-1.5 text-[#c8cbc3]">·</span>
                              <span>min {m.puissanceMinTracteur} ch</span>
                            </div>
                          )}
                        </td>
                        <td className="px-3 py-3.5 text-xs text-[#171a17]">
                          {resp ? `${resp.prenom} ${resp.nom}` : "—"}
                        </td>
                        <td className="px-3 py-3.5 font-mono text-xs font-medium text-[#171a17] tabular-nums">
                          {formatEuros(tarif2026)}
                        </td>
                        <td className="px-3 py-3.5">
                          <StatusBadge tone={etatTone(m.etat)}>
                            {ETAT_MATERIEL_LABELS[m.etat]}
                          </StatusBadge>
                        </td>
                        <td className="px-3 py-3.5 text-right">
                          <FlatButton
                            size="sm"
                            variant="secondary"
                            onClick={() => setSelectedId(m.id)}
                          >
                            Fiche
                          </FlatButton>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          </Surface>
        ) : (
          <Surface className="p-6">
            <div className="mb-5">
              <h2 className="text-base font-semibold text-[#171a17]">
                Tarifs HT par catégorie (AG de mars)
              </h2>
              <p className="mt-0.5 text-xs text-[#5c615b]">
                Historique conservé par année civile (RG9). Chaque catégorie fixe
                l&apos;unité de facturation et l&apos;éligibilité chauffeur.
              </p>
            </div>

            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead>
                  <tr className="bg-[#f4f4f0] text-xs font-medium uppercase tracking-wider text-[#5c615b]">
                    <th className="px-3 py-2.5">Catégorie</th>
                    <th className="px-3 py-2.5">Unité</th>
                    <th className="px-3 py-2.5">Chauffeur CUMA</th>
                    <th className="px-3 py-2.5 text-right">Tarif 2025 HT</th>
                    <th className="px-3 py-2.5 text-right">Tarif 2026 HT</th>
                    <th className="px-3 py-2.5 text-right">Action</th>
                  </tr>
                </thead>
                <tbody>
                  {categories.map((c, idx) => {
                    const t2025 = getTarifPourAnnee(c.id, 2025, tarifs);
                    const t2026 = getTarifPourAnnee(c.id, 2026, tarifs);
                    return (
                      <tr
                        key={c.id}
                        className={idx % 2 === 1 ? "bg-[#fafaf7]" : "bg-white"}
                      >
                        <td className="px-3 py-3.5 font-medium text-[#171a17]">
                          {c.libelle}
                        </td>
                        <td className="px-3 py-3.5 text-xs text-[#5c615b]">
                          {UNITE_FACTURATION_FULL[c.uniteFacturation]}
                        </td>
                        <td className="px-3 py-3.5">
                          <StatusBadge
                            tone={
                              c.avecChauffeurPossible ? "accent" : "neutral"
                            }
                          >
                            {c.avecChauffeurPossible
                              ? "Possible"
                              : "Sans chauffeur"}
                          </StatusBadge>
                        </td>
                        <td className="px-3 py-3.5 text-right font-mono text-xs text-[#5c615b] tabular-nums">
                          {formatEuros(t2025)}
                        </td>
                        <td className="px-3 py-3.5 text-right font-mono text-xs font-semibold text-[#171a17] tabular-nums">
                          {formatEuros(t2026)}
                        </td>
                        <td className="px-3 py-3.5 text-right">
                          {canEditTarif ? (
                            <FlatButton
                              size="sm"
                              variant="secondary"
                              onClick={() => {
                                setEditTarifCatId(c.id);
                                setEditTarifVal(String(t2026));
                              }}
                            >
                              Ajuster 2026
                            </FlatButton>
                          ) : (
                            <span className="text-xs text-[#848982]">—</span>
                          )}
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          </Surface>
        )}

        {/* Drawer fiche matériel */}
        <DrawerPanel
          open={Boolean(selectedMateriel)}
          title={
            selectedMateriel
              ? `${selectedMateriel.numeroInventaire} — ${selectedMateriel.marque} ${selectedMateriel.modele}`
              : ""
          }
          subtitle={selectedMateriel?.designation}
          onClose={() => setSelectedId(null)}
        >
          {selectedMateriel && (
            <div className="space-y-6">
              <div className="grid grid-cols-2 gap-3">
                <div className="bg-[#f4f4f0] p-3.5">
                  <div className="text-[11px] uppercase tracking-wider text-[#5c615b]">
                    Type
                  </div>
                  <div className="mt-1 text-sm font-medium text-[#171a17]">
                    {selectedMateriel.typeMateriel === "AUTOMOTEUR"
                      ? "Automoteur"
                      : "Outil attelé"}
                  </div>
                </div>
                <div className="bg-[#f4f4f0] p-3.5">
                  <div className="text-[11px] uppercase tracking-wider text-[#5c615b]">
                    Date d&apos;achat
                  </div>
                  <div className="mt-1 text-sm font-medium text-[#171a17] tabular-nums">
                    {formatDate(selectedMateriel.dateAchat)}
                  </div>
                </div>
                <div className="bg-[#f4f4f0] p-3.5">
                  <div className="text-[11px] uppercase tracking-wider text-[#5c615b]">
                    Prix d&apos;acquisition
                  </div>
                  <div className="mt-1 font-mono text-sm font-medium text-[#171a17] tabular-nums">
                    {formatEuros(selectedMateriel.prixAchat)}
                  </div>
                </div>
                <div className="bg-[#f4f4f0] p-3.5">
                  <div className="text-[11px] uppercase tracking-wider text-[#5c615b]">
                    Entretien pièces 2026
                  </div>
                  <div className="mt-1 font-mono text-sm font-medium text-[#171a17] tabular-nums">
                    {formatEuros(
                      getMaterielCoutEntretien(
                        selectedMateriel.id,
                        2026,
                        interventions
                      )
                    )}
                  </div>
                </div>
              </div>

              {selectedMateriel.typeMateriel === "AUTOMOTEUR" ? (
                <div className="bg-[#efefe9] p-4 space-y-2 text-sm">
                  <div className="text-xs font-semibold uppercase tracking-wider text-[#5c615b]">
                    Données automoteur (RG5)
                  </div>
                  <div className="flex justify-between">
                    <span className="text-[#5c615b]">Puissance moteur</span>
                    <span className="font-mono font-medium">
                      {selectedMateriel.puissanceCh} ch
                    </span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-[#5c615b]">Compteur horaire</span>
                    <span className="font-mono font-medium">
                      {selectedMateriel.compteurHoraire.toFixed(1)} h
                    </span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-[#5c615b]">Immatriculation</span>
                    <span className="font-mono font-medium">
                      {selectedMateriel.immatriculation ?? "Non immatriculé"}
                    </span>
                  </div>
                </div>
              ) : (
                <div className="bg-[#efefe9] p-4 space-y-2 text-sm">
                  <div className="text-xs font-semibold uppercase tracking-wider text-[#5c615b]">
                    Données outil attelé (RG6)
                  </div>
                  <div className="flex justify-between">
                    <span className="text-[#5c615b]">Largeur de travail</span>
                    <span className="font-mono font-medium">
                      {selectedMateriel.largeurTravail.toFixed(2)} m
                    </span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-[#5c615b]">
                      Puissance tracteur min.
                    </span>
                    <span className="font-mono font-medium">
                      {selectedMateriel.puissanceMinTracteur} ch
                    </span>
                  </div>
                </div>
              )}

              <div className="space-y-3">
                <FlatSelect
                  label="Changer l'état opérationnel (RG4 / RG12)"
                  value={selectedMateriel.etat}
                  disabled={!canEditEtat}
                  onChange={(e) =>
                    void handleChangeEtat(
                      selectedMateriel.id,
                      e.target.value as EtatMateriel
                    )
                  }
                >
                  <option value="DISPONIBLE">Disponible</option>
                  <option value="EN_REVISION">En révision</option>
                  <option value="EN_PANNE">En panne</option>
                  <option value="REFORME">Réformé</option>
                </FlatSelect>
                <p className="text-xs text-[#5c615b]">
                  Passer un matériel en panne ou en révision bloque toute
                  nouvelle confirmation de réservation.
                </p>
              </div>
            </div>
          )}
        </DrawerPanel>

        {/* Drawer modifier tarif */}
        <DrawerPanel
          open={editTarifCatId !== null}
          title="Modifier le tarif 2026"
          subtitle={
            categories.find((c) => c.id === editTarifCatId)?.libelle ?? ""
          }
          onClose={() => setEditTarifCatId(null)}
        >
          <form onSubmit={handleSaveTarif} className="space-y-5">
            <FlatInput
              label="Tarif unitaire HT (€)"
              type="number"
              step="0.01"
              min="0.01"
              required
              value={editTarifVal}
              onChange={(e) => setEditTarifVal(e.target.value)}
            />
            <div className="flex justify-end gap-2">
              <FlatButton
                type="button"
                variant="secondary"
                onClick={() => setEditTarifCatId(null)}
              >
                Annuler
              </FlatButton>
              <FlatButton type="submit">Enregistrer</FlatButton>
            </div>
          </form>
        </DrawerPanel>

        {/* Drawer créer un matériel */}
        <DrawerPanel
          open={createOpen}
          title="Nouveau matériel CUMA"
          subtitle="Enregistrement d'un automoteur (RG5) ou d'un outil attelé (RG6) avec responsable bénévole (RG7)."
          onClose={() => setCreateOpen(false)}
        >
          <form onSubmit={handleCreateMateriel} className="space-y-4">
            <div className="grid grid-cols-2 gap-3">
              <FlatSelect
                label="Type de matériel"
                value={typeMateriel}
                onChange={(e) =>
                  setTypeMateriel(
                    e.target.value as "AUTOMOTEUR" | "OUTIL_ATTELE"
                  )
                }
              >
                <option value="AUTOMOTEUR">Automoteur</option>
                <option value="OUTIL_ATTELE">Outil attelé</option>
              </FlatSelect>
              <FlatInput
                label="N° d'inventaire"
                required
                maxLength={20}
                value={numeroInventaire}
                onChange={(e) => setNumeroInventaire(e.target.value)}
                placeholder="ex. TRA-02"
              />
            </div>

            <FlatInput
              label="Désignation"
              required
              maxLength={150}
              value={designation}
              onChange={(e) => setDesignation(e.target.value)}
              placeholder="ex. Tracteur John Deere 6R 175"
            />

            <div className="grid grid-cols-2 gap-3">
              <FlatInput
                label="Marque"
                required
                maxLength={80}
                value={marque}
                onChange={(e) => setMarque(e.target.value)}
              />
              <FlatInput
                label="Modèle"
                required
                maxLength={80}
                value={modele}
                onChange={(e) => setModele(e.target.value)}
              />
            </div>

            <div className="grid grid-cols-2 gap-3">
              <FlatInput
                label="Date d'achat"
                type="date"
                required
                value={dateAchat}
                onChange={(e) => setDateAchat(e.target.value)}
              />
              <FlatInput
                label="Prix d'achat (€)"
                type="number"
                step="0.01"
                min="0"
                required
                value={prixAchat}
                onChange={(e) => setPrixAchat(e.target.value)}
              />
            </div>

            <div className="grid grid-cols-2 gap-3">
              <FlatSelect
                label="Catégorie (RG8)"
                value={activeCategorieId}
                onChange={(e) => setCategorieId(Number(e.target.value))}
              >
                {categories.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.libelle}
                  </option>
                ))}
              </FlatSelect>
              <FlatSelect
                label="Responsable bénévole (RG7)"
                value={activeResponsableId}
                onChange={(e) => setResponsableId(Number(e.target.value))}
              >
                {agriculteurs.map((a) => (
                  <option key={a.id} value={a.id}>
                    {a.prenom} {a.nom}
                  </option>
                ))}
              </FlatSelect>
            </div>

            {typeMateriel === "AUTOMOTEUR" ? (
              <div className="grid grid-cols-3 gap-3 bg-[#f4f4f0] p-3.5">
                <FlatInput
                  label="Puissance (ch)"
                  type="number"
                  min="1"
                  required
                  value={puissanceCh}
                  onChange={(e) => setPuissanceCh(e.target.value)}
                />
                <FlatInput
                  label="Compteur (h)"
                  type="number"
                  step="0.1"
                  min="0"
                  required
                  value={compteurHoraire}
                  onChange={(e) => setCompteurHoraire(e.target.value)}
                />
                <FlatInput
                  label="Immatriculation"
                  maxLength={15}
                  value={immatriculation}
                  onChange={(e) => setImmatriculation(e.target.value)}
                  placeholder="AA-123-BB"
                />
              </div>
            ) : (
              <div className="grid grid-cols-2 gap-3 bg-[#f4f4f0] p-3.5">
                <FlatInput
                  label="Largeur de travail (m)"
                  type="number"
                  step="0.01"
                  min="0.01"
                  required
                  value={largeurTravail}
                  onChange={(e) => setLargeurTravail(e.target.value)}
                />
                <FlatInput
                  label="Puissance min. tracteur (ch)"
                  type="number"
                  min="1"
                  required
                  value={puissanceMinTracteur}
                  onChange={(e) => setPuissanceMinTracteur(e.target.value)}
                />
              </div>
            )}

            {(categories.length === 0 || agriculteurs.length === 0) && (
              <div className="bg-[#f4ebd4] px-3.5 py-2.5 text-xs text-[#7a4b00]">
                {categories.length === 0 && (
                  <div className="flex items-center justify-between gap-2">
                    <span>Aucune catégorie disponible.</span>
                    <button
                      type="button"
                      onClick={() => {
                        setCreateOpen(false);
                        setTab("tarifs");
                        setCatDrawerOpen(true);
                      }}
                      className="cursor-pointer font-medium underline"
                    >
                      Créer une catégorie
                    </button>
                  </div>
                )}
                {agriculteurs.length === 0 && (
                  <div>
                    Aucun agriculteur disponible (créez d&apos;abord une
                    exploitation dans Adhérents).
                  </div>
                )}
              </div>
            )}

            <div className="flex justify-end gap-2 pt-2">
              <FlatButton
                type="button"
                variant="secondary"
                onClick={() => setCreateOpen(false)}
              >
                Annuler
              </FlatButton>
              <FlatButton
                type="submit"
                disabled={activeCategorieId === 0 || activeResponsableId === 0}
              >
                Créer le matériel
              </FlatButton>
            </div>
          </form>
        </DrawerPanel>

        {/* Drawer créer une catégorie */}
        <DrawerPanel
          open={catDrawerOpen}
          title="Nouvelle catégorie de matériel"
          subtitle="Définit l'unité de facturation commune et l'éligibilité chauffeur (RG8, RG9)."
          onClose={() => setCatDrawerOpen(false)}
        >
          <form onSubmit={handleCreateCategorie} className="space-y-4">
            <FlatInput
              label="Libellé de la catégorie"
              required
              maxLength={100}
              value={catLibelle}
              onChange={(e) => setCatLibelle(e.target.value)}
              placeholder="ex. Tracteur forte puissance"
            />
            <div className="grid grid-cols-2 gap-3">
              <FlatSelect
                label="Unité de facturation"
                value={catUnite}
                onChange={(e) =>
                  setCatUnite(e.target.value as UniteFacturation)
                }
              >
                <option value="HEURE">Heure</option>
                <option value="HECTARE">Hectare</option>
                <option value="JOUR">Jour</option>
              </FlatSelect>
              <FlatSelect
                label="Chauffeur CUMA possible"
                value={catChauffeur ? "OUI" : "NON"}
                onChange={(e) => setCatChauffeur(e.target.value === "OUI")}
              >
                <option value="OUI">Oui</option>
                <option value="NON">Non (sans chauffeur)</option>
              </FlatSelect>
            </div>
            <FlatInput
              label="Tarif 2026 HT (€) — facultatif"
              type="number"
              step="0.01"
              min="0.01"
              value={catTarif2026}
              onChange={(e) => setCatTarif2026(e.target.value)}
              placeholder="ex. 28.00"
            />
            <div className="flex justify-end gap-2 pt-2">
              <FlatButton
                type="button"
                variant="secondary"
                onClick={() => setCatDrawerOpen(false)}
              >
                Annuler
              </FlatButton>
              <FlatButton type="submit">Créer la catégorie</FlatButton>
            </div>
          </form>
        </DrawerPanel>
      </div>
    </AppShell>
  );
}
