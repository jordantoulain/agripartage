"use client";

import React, { useState } from "react";
import { Plus } from "lucide-react";
import { AppShell } from "@/components/AppShell";
import {
  DrawerPanel,
  FlatButton,
  FlatInput,
  FlatSelect,
  FlatTextarea,
  NoticeBanner,
  PageHeader,
  StatusBadge,
  Surface,
} from "@/components/ui";
import { useCuma } from "@/context/CumaContext";
import {
  UNITE_FACTURATION_LABELS,
  formatDate,
  formatEuros,
  getBonMontantHT,
  getCategorieOfMateriel,
  getExploitationOfAgriculteur,
} from "@/lib/cuma";

export default function BonsDeTravailPage() {
  const {
    bons,
    materiels,
    categories,
    tarifs,
    agriculteurs,
    exploitations,
    reservations,
    salaries,
    factures,
    createBon,
  } = useCuma();

  const [drawerOpen, setDrawerOpen] = useState(false);
  const [feedback, setFeedback] = useState<{
    ok: boolean;
    message: string;
  } | null>(null);

  const [materielId, setMaterielId] = useState<number>(0);
  const [utilisateurId, setUtilisateurId] = useState<number>(0);
  const [reservationId, setReservationId] = useState<string>("");
  const [dateUtilisation, setDateUtilisation] = useState("2026-12-07");
  const [quantiteRealisee, setQuantiteRealisee] = useState("6.5");
  const [commune, setCommune] = useState("Saint-Yrieix-la-Perche");
  const [compteurDepart, setCompteurDepart] = useState("2323.0");
  const [compteurRetour, setCompteurRetour] = useState("2329.5");
  const [chauffeurId, setChauffeurId] = useState<string>("");
  const [heuresChauffeur, setHeuresChauffeur] = useState("6.5");
  const [observations, setObservations] = useState("");

  const activeMaterielId = materiels.some((m) => m.id === materielId)
    ? materielId
    : (materiels[0]?.id ?? 0);
  const activeUtilisateurId = agriculteurs.some((a) => a.id === utilisateurId)
    ? utilisateurId
    : (agriculteurs[0]?.id ?? 0);

  const selectedMateriel = materiels.find((m) => m.id === activeMaterielId);
  const selectedCategorie = selectedMateriel
    ? getCategorieOfMateriel(selectedMateriel, categories)
    : undefined;

  const handleMaterielChange = (id: number) => {
    setMaterielId(id);
    const mat = materiels.find((m) => m.id === id);
    if (mat?.typeMateriel === "AUTOMOTEUR") {
      setCompteurDepart(String(mat.compteurHoraire));
      setCompteurRetour(String(mat.compteurHoraire + 5));
    }
    const cat = mat ? getCategorieOfMateriel(mat, categories) : undefined;
    if (!cat?.avecChauffeurPossible) {
      setChauffeurId("");
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await createBon({
      materielId: activeMaterielId,
      utilisateurId: activeUtilisateurId,
      reservationId: reservationId ? Number(reservationId) : undefined,
      dateUtilisation,
      quantiteRealisee: Number.parseFloat(quantiteRealisee),
      commune,
      observations,
      compteurDepart:
        selectedMateriel?.typeMateriel === "AUTOMOTEUR"
          ? Number.parseFloat(compteurDepart)
          : undefined,
      compteurRetour:
        selectedMateriel?.typeMateriel === "AUTOMOTEUR"
          ? Number.parseFloat(compteurRetour)
          : undefined,
      chauffeurId: chauffeurId ? Number(chauffeurId) : undefined,
      heuresChauffeur: chauffeurId
        ? Number.parseFloat(heuresChauffeur)
        : undefined,
    });
    setFeedback(res);
    if (res.ok) {
      setDrawerOpen(false);
      setObservations("");
    }
  };

  return (
    <AppShell>
      <div className="space-y-6">
        <PageHeader
          title="Bons de travail"
          subtitle="Saisie des utilisations réelles, relevés horaires des automoteurs (RG18) et prestations chauffeur (RG19)."
          action={
            <FlatButton onClick={() => setDrawerOpen(true)}>
              <Plus className="h-4 w-4" strokeWidth={1.75} />
              <span>Nouveau bon</span>
            </FlatButton>
          }
        />

        {feedback && (
          <NoticeBanner
            tone={feedback.ok ? "success" : "danger"}
            message={feedback.message}
            onClose={() => setFeedback(null)}
          />
        )}

        <Surface className="p-6">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead>
                <tr className="bg-[#f4f4f0] text-xs font-medium uppercase tracking-wider text-[#5c615b]">
                  <th className="px-3 py-2.5">Bon</th>
                  <th className="px-3 py-2.5">Date & Lieu</th>
                  <th className="px-3 py-2.5">Matériel</th>
                  <th className="px-3 py-2.5">Exploitation</th>
                  <th className="px-3 py-2.5">Quantité / Compteur</th>
                  <th className="px-3 py-2.5">Chauffeur</th>
                  <th className="px-3 py-2.5 text-right">Montant HT</th>
                  <th className="px-3 py-2.5">Facturation</th>
                </tr>
              </thead>
              <tbody>
                {bons.map((b, idx) => {
                  const mat = materiels.find((m) => m.id === b.materielId);
                  const cat = mat
                    ? getCategorieOfMateriel(mat, categories)
                    : undefined;
                  const ag = agriculteurs.find((a) => a.id === b.utilisateurId);
                  const exp = getExploitationOfAgriculteur(
                    b.utilisateurId,
                    agriculteurs,
                    exploitations
                  );
                  const chauffeur = b.chauffeurId
                    ? salaries.find((s) => s.id === b.chauffeurId)
                    : undefined;
                  const facture = b.factureId
                    ? factures.find((f) => f.id === b.factureId)
                    : undefined;
                  const montant = getBonMontantHT(b, materiels, tarifs);

                  return (
                    <tr
                      key={b.id}
                      className={idx % 2 === 1 ? "bg-[#fafaf7]" : "bg-white"}
                    >
                      <td className="px-3 py-3.5 font-mono text-xs font-semibold text-[#171a17]">
                        <div>#{b.numero}</div>
                        {b.reservationId && (
                          <div className="mt-0.5 text-[11px] font-normal text-[#5c615b]">
                            {
                              reservations.find((r) => r.id === b.reservationId)
                                ?.numero
                            }
                          </div>
                        )}
                      </td>
                      <td className="px-3 py-3.5">
                        <div className="text-xs font-medium text-[#171a17] tabular-nums">
                          {formatDate(b.dateUtilisation)}
                        </div>
                        <div className="text-xs text-[#5c615b]">
                          {b.commune}
                        </div>
                      </td>
                      <td className="px-3 py-3.5">
                        <div className="font-medium text-[#171a17]">
                          {mat?.numeroInventaire} · {mat?.marque}
                        </div>
                        {b.observations && (
                          <div className="mt-0.5 max-w-xs truncate text-xs text-[#5c615b]">
                            {b.observations}
                          </div>
                        )}
                      </td>
                      <td className="px-3 py-3.5">
                        <div className="text-[#171a17]">
                          {exp?.raisonSociale}
                        </div>
                        <div className="text-xs text-[#5c615b]">
                          {ag?.prenom} {ag?.nom}
                        </div>
                      </td>
                      <td className="px-3 py-3.5 text-xs tabular-nums">
                        <div className="font-medium text-[#171a17]">
                          {b.quantiteRealisee}{" "}
                          {cat
                            ? UNITE_FACTURATION_LABELS[cat.uniteFacturation]
                            : ""}
                        </div>
                        {b.compteurDepart !== undefined &&
                          b.compteurRetour !== undefined && (
                            <div className="text-[#5c615b]">
                              {b.compteurDepart.toFixed(1)} →{" "}
                              {b.compteurRetour.toFixed(1)} h
                            </div>
                          )}
                      </td>
                      <td className="px-3 py-3.5 text-xs text-[#5c615b]">
                        {chauffeur ? (
                          <div>
                            <div className="text-[#171a17]">
                              {chauffeur.prenom} {chauffeur.nom}
                            </div>
                            <div className="tabular-nums">
                              {b.heuresChauffeur} h ×{" "}
                              {formatEuros(b.tauxHoraireChauffeur ?? 0)}
                            </div>
                          </div>
                        ) : (
                          "—"
                        )}
                      </td>
                      <td className="px-3 py-3.5 text-right font-mono text-xs font-semibold text-[#171a17] tabular-nums">
                        {formatEuros(montant.totalHT)}
                      </td>
                      <td className="px-3 py-3.5">
                        {facture ? (
                          <StatusBadge tone="success">
                            {facture.numero}
                          </StatusBadge>
                        ) : (
                          <StatusBadge tone="warning">À facturer</StatusBadge>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </Surface>

        <DrawerPanel
          open={drawerOpen}
          title="Enregistrer un bon de travail"
          subtitle="Constate l'utilisation réelle d'un matériel (RG15–RG19)."
          onClose={() => setDrawerOpen(false)}
        >
          <form onSubmit={handleSubmit} className="space-y-4">
            <FlatSelect
              label="Matériel utilisé"
              value={activeMaterielId}
              onChange={(e) => handleMaterielChange(Number(e.target.value))}
            >
              {materiels
                .filter((m) => m.etat !== "REFORME")
                .map((m) => (
                  <option key={m.id} value={m.id}>
                    {m.numeroInventaire} — {m.marque} {m.modele}
                  </option>
                ))}
            </FlatSelect>

            <FlatSelect
              label="Utilisateur (Agriculteur)"
              value={activeUtilisateurId}
              onChange={(e) => setUtilisateurId(Number(e.target.value))}
            >
              {agriculteurs.map((a) => {
                const exp = exploitations.find(
                  (ex) => ex.id === a.exploitationId
                );
                return (
                  <option key={a.id} value={a.id}>
                    {a.prenom} {a.nom} — {exp?.raisonSociale}
                  </option>
                );
              })}
            </FlatSelect>

            <FlatSelect
              label="Réservation d'origine (facultatif — dépannage si vide)"
              value={reservationId}
              onChange={(e) => setReservationId(e.target.value)}
            >
              <option value="">Aucune (dépannage sans réservation)</option>
              {reservations
                .filter(
                  (r) => r.statut === "CONFIRMEE" && r.materielId === materielId
                )
                .map((r) => (
                  <option key={r.id} value={r.id}>
                    {r.numero} ({formatDate(r.dateDebut)})
                  </option>
                ))}
            </FlatSelect>

            <div className="grid grid-cols-2 gap-3">
              <FlatInput
                label="Date d'utilisation"
                type="date"
                required
                value={dateUtilisation}
                onChange={(e) => setDateUtilisation(e.target.value)}
              />
              <FlatInput
                label={`Quantité (${
                  selectedCategorie
                    ? UNITE_FACTURATION_LABELS[
                        selectedCategorie.uniteFacturation
                      ]
                    : "unité"
                })`}
                type="number"
                step="0.1"
                min="0.1"
                required
                value={quantiteRealisee}
                onChange={(e) => setQuantiteRealisee(e.target.value)}
              />
            </div>

            <FlatInput
              label="Commune du chantier"
              required
              value={commune}
              onChange={(e) => setCommune(e.target.value)}
            />

            {selectedMateriel?.typeMateriel === "AUTOMOTEUR" && (
              <div className="grid grid-cols-2 gap-3 bg-[#f4f4f0] p-3">
                <FlatInput
                  label="Compteur départ (h)"
                  type="number"
                  step="0.1"
                  required
                  value={compteurDepart}
                  onChange={(e) => setCompteurDepart(e.target.value)}
                />
                <FlatInput
                  label="Compteur retour (h)"
                  type="number"
                  step="0.1"
                  required
                  value={compteurRetour}
                  onChange={(e) => setCompteurRetour(e.target.value)}
                />
              </div>
            )}

            {selectedCategorie?.avecChauffeurPossible && (
              <div className="grid grid-cols-2 gap-3 bg-[#f4f4f0] p-3">
                <FlatSelect
                  label="Chauffeur CUMA (optionnel)"
                  value={chauffeurId}
                  onChange={(e) => setChauffeurId(e.target.value)}
                >
                  <option value="">Sans chauffeur</option>
                  {salaries
                    .filter((s) => s.poste === "CHAUFFEUR_MECANICIEN")
                    .map((s) => (
                      <option key={s.id} value={s.id}>
                        {s.prenom} {s.nom} ({formatEuros(s.tauxHoraireFacturation)}
                        /h)
                      </option>
                    ))}
                </FlatSelect>
                {chauffeurId && (
                  <FlatInput
                    label="Heures chauffeur"
                    type="number"
                    step="0.5"
                    min="0.5"
                    value={heuresChauffeur}
                    onChange={(e) => setHeuresChauffeur(e.target.value)}
                  />
                )}
              </div>
            )}

            <FlatTextarea
              label="Observations de fin de chantier"
              rows={3}
              value={observations}
              onChange={(e) => setObservations(e.target.value)}
              placeholder="RAS ou anomalie constatée..."
            />

            <div className="flex justify-end gap-2 pt-2">
              <FlatButton
                type="button"
                variant="secondary"
                onClick={() => setDrawerOpen(false)}
              >
                Annuler
              </FlatButton>
              <FlatButton type="submit">Valider le bon</FlatButton>
            </div>
          </form>
        </DrawerPanel>
      </div>
    </AppShell>
  );
}
