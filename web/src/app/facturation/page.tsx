"use client";

import React, { useMemo, useState } from "react";
import { Check, Plus } from "lucide-react";
import { AppShell } from "@/components/AppShell";
import {
  DrawerPanel,
  FlatButton,
  FlatSelect,
  NoticeBanner,
  PageHeader,
  StatusBadge,
  Surface,
  type Tone,
} from "@/components/ui";
import { useCuma } from "@/context/CumaContext";
import {
  MOIS_FR,
  STATUT_FACTURE_LABELS,
  UNITE_FACTURATION_LABELS,
  formatDate,
  formatEuros,
  getBonMontantHT,
  getCategorieOfMateriel,
  getFactureTotaux,
} from "@/lib/cuma";
import type { StatutFacture } from "@/types/domain";

function factureTone(statut: StatutFacture): Tone {
  if (statut === "PAYEE") return "success";
  if (statut === "EMISE") return "warning";
  return "danger";
}

export default function FacturationPage() {
  const {
    factures,
    exploitations,
    agriculteurs,
    bons,
    interventions,
    materiels,
    categories,
    tarifs,
    salaries,
    session,
    marquerFacturePayee,
    genererFactureMois,
    verifierRetardsFactures,
  } = useCuma();

  const isAdmin = session?.role === "ADMIN";
  const canCheckRetards =
    session?.role === "ADMIN" || session?.role === "SALARIE";

  const [filterStatut, setFilterStatut] = useState<StatutFacture | "TOUTES">(
    "TOUTES"
  );
  const [selectedFactureId, setSelectedFactureId] = useState<number | null>(
    null
  );
  const [generateOpen, setGenerateOpen] = useState(false);
  const [feedback, setFeedback] = useState<{
    ok: boolean;
    message: string;
  } | null>(null);

  const [genExpId, setGenExpId] = useState<number>(0);
  const [genAnnee, setGenAnnee] = useState<number>(2026);
  const [genMois, setGenMois] = useState<number>(8);

  const activeGenExpId = exploitations.some((e) => e.id === genExpId)
    ? genExpId
    : (exploitations[0]?.id ?? 0);

  const filtered = useMemo(() => {
    return factures.filter((f) =>
      filterStatut === "TOUTES" ? true : f.statut === filterStatut
    );
  }, [factures, filterStatut]);

  const selectedFacture = factures.find((f) => f.id === selectedFactureId);

  const handleGenerate = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await genererFactureMois(activeGenExpId, genAnnee, genMois);
    setFeedback(res);
    if (res.ok) setGenerateOpen(false);
  };

  return (
    <AppShell>
      <div className="space-y-6">
        <PageHeader
          title="Facturation mensuelle"
          subtitle="Calcul automatique HT, TVA 20 %, TTC et échéance +30 jours (RG24–RG28)."
          action={
            <div className="flex flex-wrap items-center gap-2">
              {canCheckRetards && (
                <FlatButton
                  variant="secondary"
                  onClick={async () =>
                    setFeedback(await verifierRetardsFactures())
                  }
                >
                  Vérifier retards
                </FlatButton>
              )}
              {isAdmin && (
                <FlatButton onClick={() => setGenerateOpen(true)}>
                  <Plus className="h-4 w-4" strokeWidth={1.75} />
                  <span>Générer une facture</span>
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

        <Surface className="p-6">
          <div className="flex flex-wrap gap-1.5">
            {(["TOUTES", "EMISE", "EN_RETARD", "PAYEE"] as const).map((st) => (
              <button
                key={st}
                type="button"
                onClick={() => setFilterStatut(st)}
                className={`cursor-pointer px-3 py-1.5 text-xs font-medium transition-colors ${
                  filterStatut === st
                    ? "bg-[#1e4d3b] text-white"
                    : "bg-[#f4f4f0] text-[#5c615b] hover:bg-[#eaeae4] hover:text-[#171a17]"
                }`}
              >
                {st === "TOUTES" ? "Toutes" : STATUT_FACTURE_LABELS[st]}
              </button>
            ))}
          </div>

          <div className="mt-6 overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead>
                <tr className="bg-[#f4f4f0] text-xs font-medium uppercase tracking-wider text-[#5c615b]">
                  <th className="px-3 py-2.5">Numéro</th>
                  <th className="px-3 py-2.5">Période</th>
                  <th className="px-3 py-2.5">Exploitation</th>
                  <th className="px-3 py-2.5">Émission / Échéance</th>
                  <th className="px-3 py-2.5 text-right">Total HT</th>
                  <th className="px-3 py-2.5 text-right">Total TTC</th>
                  <th className="px-3 py-2.5">Statut</th>
                  <th className="px-3 py-2.5 text-right">Actions</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((f, idx) => {
                  const exp = exploitations.find(
                    (e) => e.id === f.exploitationId
                  );
                  const rep = agriculteurs.find(
                    (a) => a.id === exp?.representantId
                  );
                  const totaux = getFactureTotaux(
                    f,
                    bons,
                    interventions,
                    materiels,
                    tarifs
                  );
                  return (
                    <tr
                      key={f.id}
                      className={idx % 2 === 1 ? "bg-[#fafaf7]" : "bg-white"}
                    >
                      <td className="px-3 py-3.5 font-mono text-xs font-semibold text-[#171a17]">
                        {f.numero}
                      </td>
                      <td className="px-3 py-3.5 text-xs text-[#171a17]">
                        {MOIS_FR[f.mois - 1]} {f.annee}
                      </td>
                      <td className="px-3 py-3.5">
                        <div className="font-medium text-[#171a17]">
                          {exp?.raisonSociale}
                        </div>
                        <div className="text-xs text-[#5c615b]">
                          À l&apos;att. de {rep?.prenom} {rep?.nom}
                        </div>
                      </td>
                      <td className="px-3 py-3.5 text-xs text-[#5c615b] tabular-nums">
                        <div>Émise le {formatDate(f.dateEmission)}</div>
                        <div>Éch. {formatDate(totaux.dateEcheance)}</div>
                      </td>
                      <td className="px-3 py-3.5 text-right font-mono text-xs text-[#5c615b] tabular-nums">
                        {formatEuros(totaux.totalHT)}
                      </td>
                      <td className="px-3 py-3.5 text-right font-mono text-xs font-semibold text-[#171a17] tabular-nums">
                        {formatEuros(totaux.totalTTC)}
                      </td>
                      <td className="px-3 py-3.5">
                        <StatusBadge tone={factureTone(f.statut)}>
                          {STATUT_FACTURE_LABELS[f.statut]}
                        </StatusBadge>
                      </td>
                      <td className="px-3 py-3.5 text-right">
                        <div className="inline-flex gap-1.5">
                          <FlatButton
                            size="sm"
                            variant="secondary"
                            onClick={() => setSelectedFactureId(f.id)}
                          >
                            Détail
                          </FlatButton>
                          {isAdmin && f.statut !== "PAYEE" && (
                            <FlatButton
                              size="sm"
                              onClick={async () =>
                                setFeedback(await marquerFacturePayee(f.id))
                              }
                            >
                              <Check className="h-3.5 w-3.5" strokeWidth={2} />
                              <span>Payée</span>
                            </FlatButton>
                          )}
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </Surface>

        {/* Détail facture */}
        <DrawerPanel
          open={Boolean(selectedFacture)}
          title={selectedFacture ? `Facture n° ${selectedFacture.numero}` : ""}
          subtitle={
            selectedFacture
              ? `${MOIS_FR[selectedFacture.mois - 1]} ${selectedFacture.annee}`
              : ""
          }
          onClose={() => setSelectedFactureId(null)}
        >
          {selectedFacture &&
            (() => {
              const exp = exploitations.find(
                (e) => e.id === selectedFacture.exploitationId
              );
              const rep = agriculteurs.find(
                (a) => a.id === exp?.representantId
              );
              const totaux = getFactureTotaux(
                selectedFacture,
                bons,
                interventions,
                materiels,
                tarifs
              );

              return (
                <div className="space-y-6">
                  <div className="bg-[#f4f4f0] p-4 text-sm">
                    <div className="flex items-start justify-between gap-2">
                      <div>
                        <div className="font-semibold text-[#171a17]">
                          {exp?.raisonSociale}
                        </div>
                        <div className="text-xs text-[#5c615b]">
                          {exp?.adresse}
                        </div>
                        <div className="mt-1 text-xs text-[#5c615b]">
                          À l&apos;attention de {rep?.prenom} {rep?.nom}
                        </div>
                      </div>
                      <StatusBadge tone={factureTone(selectedFacture.statut)}>
                        {STATUT_FACTURE_LABELS[selectedFacture.statut]}
                      </StatusBadge>
                    </div>
                    <div className="mt-3 flex justify-between text-xs text-[#5c615b] tabular-nums">
                      <span>
                        Émise le {formatDate(selectedFacture.dateEmission)}
                      </span>
                      <span>
                        Échéance le {formatDate(totaux.dateEcheance)}
                      </span>
                    </div>
                  </div>

                  <div className="space-y-2">
                    <div className="text-xs font-semibold uppercase tracking-wider text-[#5c615b]">
                      Lignes facturées
                    </div>
                    {totaux.bonsLies.map((b) => {
                      const mat = materiels.find((m) => m.id === b.materielId);
                      const cat = mat
                        ? getCategorieOfMateriel(mat, categories)
                        : undefined;
                      const m = getBonMontantHT(b, materiels, tarifs);
                      const chauffeur = b.chauffeurId
                        ? salaries.find((s) => s.id === b.chauffeurId)
                        : undefined;

                      return (
                        <div
                          key={b.id}
                          className="space-y-1.5 bg-[#fafaf7] p-3 text-xs"
                        >
                          <div className="flex justify-between gap-2">
                            <div>
                              <span className="font-mono font-semibold text-[#171a17]">
                                Bon #{b.numero}
                              </span>{" "}
                              · {mat?.designation} ({mat?.numeroInventaire})
                            </div>
                            <span className="font-mono font-semibold text-[#171a17] tabular-nums">
                              {formatEuros(m.materielHT)}
                            </span>
                          </div>
                          <div className="text-[#5c615b] tabular-nums">
                            {formatDate(b.dateUtilisation)} ·{" "}
                            {b.quantiteRealisee}{" "}
                            {cat
                              ? UNITE_FACTURATION_LABELS[cat.uniteFacturation]
                              : ""}{" "}
                            × {formatEuros(m.tarifUnitaire)}
                          </div>
                          {chauffeur && m.chauffeurHT > 0 && (
                            <div className="flex justify-between bg-[#efefe9] px-2.5 py-1.5 text-[#171a17]">
                              <span>
                                Chauffeur {chauffeur.prenom} {chauffeur.nom} (
                                {b.heuresChauffeur} h ×{" "}
                                {formatEuros(b.tauxHoraireChauffeur ?? 0)})
                              </span>
                              <span className="font-mono font-medium tabular-nums">
                                {formatEuros(m.chauffeurHT)}
                              </span>
                            </div>
                          )}
                        </div>
                      );
                    })}

                    {totaux.franchisesLiees.map((interv) => (
                      <div
                        key={interv.id}
                        className="flex justify-between gap-2 bg-[#f6dfdf] p-3 text-xs text-[#8d1f24]"
                      >
                        <div>
                          <span className="font-mono font-semibold">
                            {interv.numero}
                          </span>{" "}
                          · Franchise casse matérielle
                        </div>
                        <span className="font-mono font-semibold tabular-nums">
                          {formatEuros(interv.montantFranchise ?? 0)}
                        </span>
                      </div>
                    ))}
                  </div>

                  <div className="bg-[#eaeae4] p-4 space-y-2 text-sm tabular-nums">
                    <div className="flex justify-between text-[#5c615b]">
                      <span>Total HT</span>
                      <span className="font-mono">
                        {formatEuros(totaux.totalHT)}
                      </span>
                    </div>
                    <div className="flex justify-between text-[#5c615b]">
                      <span>TVA (20 %)</span>
                      <span className="font-mono">
                        {formatEuros(totaux.montantTVA)}
                      </span>
                    </div>
                    <div className="flex justify-between pt-1 text-base font-semibold text-[#171a17]">
                      <span>Total TTC</span>
                      <span className="font-mono">
                        {formatEuros(totaux.totalTTC)}
                      </span>
                    </div>
                  </div>

                  {isAdmin && selectedFacture.statut !== "PAYEE" && (
                    <FlatButton
                      className="w-full"
                      onClick={async () => {
                        setFeedback(
                          await marquerFacturePayee(selectedFacture.id)
                        );
                        setSelectedFactureId(null);
                      }}
                    >
                      Enregistrer le règlement
                    </FlatButton>
                  )}
                </div>
              );
            })()}
        </DrawerPanel>

        {/* Générer facture */}
        <DrawerPanel
          open={generateOpen}
          title="Générer une facture mensuelle"
          subtitle="Regroupe les bons non facturés et franchises du mois pour une exploitation (RG24, RG26, RG27)."
          onClose={() => setGenerateOpen(false)}
        >
          <form onSubmit={handleGenerate} className="space-y-4">
            <FlatSelect
              label="Exploitation"
              value={activeGenExpId}
              onChange={(e) => setGenExpId(Number(e.target.value))}
            >
              {exploitations.map((exp) => (
                <option key={exp.id} value={exp.id}>
                  {exp.raisonSociale}
                </option>
              ))}
            </FlatSelect>

            <div className="grid grid-cols-2 gap-3">
              <FlatSelect
                label="Mois"
                value={genMois}
                onChange={(e) => setGenMois(Number(e.target.value))}
              >
                {MOIS_FR.map((m, i) => (
                  <option key={m} value={i + 1}>
                    {m}
                  </option>
                ))}
              </FlatSelect>
              <FlatSelect
                label="Année"
                value={genAnnee}
                onChange={(e) => setGenAnnee(Number(e.target.value))}
              >
                <option value={2026}>2026</option>
                <option value={2025}>2025</option>
              </FlatSelect>
            </div>

            <div className="bg-[#f4f4f0] p-3.5 text-xs text-[#5c615b]">
              Sélectionnez une exploitation et une période disposant de bons
              non encore facturés (ex. août 2026 avec le jeu de démo{" "}
              <code className="font-mono">dev</code>).
            </div>

            <div className="flex justify-end gap-2 pt-2">
              <FlatButton
                type="button"
                variant="secondary"
                onClick={() => setGenerateOpen(false)}
              >
                Annuler
              </FlatButton>
              <FlatButton type="submit">Émettre la facture</FlatButton>
            </div>
          </form>
        </DrawerPanel>
      </div>
    </AppShell>
  );
}
