"use client";

import React, { useState } from "react";
import Link from "next/link";
import { ArrowRight, AlertTriangle } from "lucide-react";
import { AppShell } from "@/components/AppShell";
import {
  FlatButton,
  NoticeBanner,
  PageHeader,
  StatTile,
  StatusBadge,
  Surface,
  type Tone,
} from "@/components/ui";
import { useCuma } from "@/context/CumaContext";
import {
  ETAT_MATERIEL_LABELS,
  STATUT_FACTURE_LABELS,
  STATUT_RESERVATION_LABELS,
  UNITE_FACTURATION_LABELS,
  formatDate,
  formatDateTime,
  formatEuros,
  getBonMontantHT,
  getCategorieOfMateriel,
  getExploitationOfAgriculteur,
  getFactureTotaux,
} from "@/lib/cuma";

function reservationTone(statut: string): Tone {
  if (statut === "CONFIRMEE") return "success";
  if (statut === "DEMANDEE") return "warning";
  return "neutral";
}

function materielTone(etat: string): Tone {
  if (etat === "DISPONIBLE") return "success";
  if (etat === "EN_REVISION") return "warning";
  if (etat === "EN_PANNE") return "danger";
  return "neutral";
}

function factureTone(statut: string): Tone {
  if (statut === "PAYEE") return "success";
  if (statut === "EMISE") return "warning";
  return "danger";
}

export default function DashboardPage() {
  const {
    materiels,
    categories,
    tarifs,
    reservations,
    bons,
    interventions,
    factures,
    agriculteurs,
    exploitations,
    confirmerReservation,
    annulerReservation,
  } = useCuma();

  const [feedback, setFeedback] = useState<{
    ok: boolean;
    message: string;
  } | null>(null);

  const disponibles = materiels.filter((m) => m.etat === "DISPONIBLE").length;
  const actifs = materiels.filter((m) => m.etat !== "REFORME").length;
  const enAttente = reservations.filter((r) => r.statut === "DEMANDEE").length;
  const bonsNonFactures = bons.filter((b) => b.factureId === undefined).length;

  const facturesOuvertes = factures.filter((f) => f.statut !== "PAYEE");
  const montantOuvertTTC = facturesOuvertes.reduce(
    (sum, f) =>
      sum +
      getFactureTotaux(f, bons, interventions, materiels, tarifs).totalTTC,
    0
  );

  // Alertes métier
  const materielsEnPanne = materiels.filter((m) => m.etat === "EN_PANNE");
  const facturesEnRetard = factures.filter((f) => f.statut === "EN_RETARD");
  const reservationsEnConflitPanne = reservations.filter((r) => {
    if (r.statut === "ANNULEE") return false;
    const mat = materiels.find((m) => m.id === r.materielId);
    return mat?.etat === "EN_PANNE";
  });

  const handleConfirm = async (id: number) => {
    setFeedback(await confirmerReservation(id));
  };

  const handleCancel = async (id: number) => {
    setFeedback(await annulerReservation(id));
  };

  return (
    <AppShell>
      <div className="space-y-8">
        <PageHeader
          title="Tableau de bord"
          subtitle="Vue synthétique de la CUMA du Haut-Limousin — parc, planning, chantiers et facturation."
          action={
            <>
              <Link href="/reservations">
                <FlatButton variant="secondary">Voir le planning</FlatButton>
              </Link>
              <Link href="/bons">
                <FlatButton>Saisir un bon</FlatButton>
              </Link>
            </>
          }
        />

        {feedback && (
          <NoticeBanner
            tone={feedback.ok ? "success" : "danger"}
            message={feedback.message}
            onClose={() => setFeedback(null)}
          />
        )}

        {/* KPI Grid */}
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
          <StatTile
            label="Parc disponible"
            value={`${disponibles} / ${actifs}`}
            hint={`${materiels.length - actifs} matériel réformé`}
            tone="success"
          />
          <StatTile
            label="Demandes à valider"
            value={enAttente}
            hint={`${reservations.filter((r) => r.statut === "CONFIRMEE").length} réservations confirmées`}
            tone={enAttente > 0 ? "warning" : "neutral"}
          />
          <StatTile
            label="Bons à facturer"
            value={bonsNonFactures}
            hint={`Sur ${bons.length} bons enregistrés`}
            tone={bonsNonFactures > 0 ? "accent" : "neutral"}
          />
          <StatTile
            label="Factures ouvertes"
            value={formatEuros(montantOuvertTTC)}
            hint={`${facturesOuvertes.length} facture(s) en attente de règlement`}
            tone={facturesEnRetard.length > 0 ? "danger" : "neutral"}
          />
        </div>

        {/* Points de vigilance */}
        {(materielsEnPanne.length > 0 ||
          facturesEnRetard.length > 0 ||
          reservationsEnConflitPanne.length > 0) && (
          <Surface variant="subtle" className="p-5">
            <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-[#5c615b]">
              <AlertTriangle className="h-4 w-4 text-[#9c6500]" strokeWidth={1.75} />
              <span>Points de vigilance</span>
            </div>
            <div className="mt-3 grid grid-cols-1 gap-3 md:grid-cols-3">
              {materielsEnPanne.map((m) => (
                <div key={m.id} className="bg-white p-4">
                  <div className="flex items-center justify-between gap-2">
                    <span className="font-mono text-xs font-semibold text-[#171a17]">
                      {m.numeroInventaire}
                    </span>
                    <StatusBadge tone="danger">En panne</StatusBadge>
                  </div>
                  <p className="mt-1.5 text-sm font-medium text-[#171a17]">
                    {m.designation}
                  </p>
                  <p className="mt-1 text-xs text-[#5c615b]">
                    Confirmation de réservation bloquée (RG12).
                  </p>
                </div>
              ))}

              {reservationsEnConflitPanne.map((r) => {
                const mat = materiels.find((m) => m.id === r.materielId);
                return (
                  <div key={r.id} className="bg-white p-4">
                    <div className="flex items-center justify-between gap-2">
                      <span className="font-mono text-xs font-semibold text-[#171a17]">
                        {r.numero}
                      </span>
                      <StatusBadge tone="warning">Matériel immobilisé</StatusBadge>
                    </div>
                    <p className="mt-1.5 text-sm font-medium text-[#171a17]">
                      Demande sur {mat?.numeroInventaire}
                    </p>
                    <p className="mt-1 text-xs text-[#5c615b]">
                      Prévue le {formatDate(r.dateDebut)}.
                    </p>
                  </div>
                );
              })}

              {facturesEnRetard.map((f) => {
                const exp = exploitations.find((e) => e.id === f.exploitationId);
                const totaux = getFactureTotaux(
                  f,
                  bons,
                  interventions,
                  materiels,
                  tarifs
                );
                return (
                  <div key={f.id} className="bg-white p-4">
                    <div className="flex items-center justify-between gap-2">
                      <span className="font-mono text-xs font-semibold text-[#171a17]">
                        {f.numero}
                      </span>
                      <StatusBadge tone="danger">Échéance dépassée</StatusBadge>
                    </div>
                    <p className="mt-1.5 text-sm font-medium text-[#171a17]">
                      {exp?.raisonSociale}
                    </p>
                    <p className="mt-1 text-xs text-[#5c615b] tabular-nums">
                      {formatEuros(totaux.totalTTC)} TTC — échéance{" "}
                      {formatDate(totaux.dateEcheance)}
                    </p>
                  </div>
                );
              })}
            </div>
          </Surface>
        )}

        {/* Two-column main content */}
        <div className="grid grid-cols-1 gap-6 xl:grid-cols-3">
          {/* Réservations récentes */}
          <Surface className="p-6 xl:col-span-2">
            <div className="flex items-center justify-between gap-4">
              <div>
                <h2 className="text-base font-semibold text-[#171a17]">
                  Réservations récentes
                </h2>
                <p className="text-xs text-[#5c615b]">
                  Validation et suivi des créneaux demandés par les adhérents.
                </p>
              </div>
              <Link
                href="/reservations"
                className="inline-flex items-center gap-1.5 text-xs font-medium text-[#1e4d3b] hover:underline"
              >
                <span>Tout voir</span>
                <ArrowRight className="h-3.5 w-3.5" strokeWidth={1.75} />
              </Link>
            </div>

            <div className="mt-5 overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead>
                  <tr className="bg-[#f4f4f0] text-xs font-medium uppercase tracking-wider text-[#5c615b]">
                    <th className="px-3 py-2.5">N°</th>
                    <th className="px-3 py-2.5">Matériel</th>
                    <th className="px-3 py-2.5">Exploitation</th>
                    <th className="px-3 py-2.5">Période</th>
                    <th className="px-3 py-2.5">Statut</th>
                    <th className="px-3 py-2.5 text-right">Action</th>
                  </tr>
                </thead>
                <tbody>
                  {reservations.slice(0, 6).map((r, idx) => {
                    const mat = materiels.find((m) => m.id === r.materielId);
                    const ag = agriculteurs.find((a) => a.id === r.demandeurId);
                    const exp = getExploitationOfAgriculteur(
                      r.demandeurId,
                      agriculteurs,
                      exploitations
                    );
                    return (
                      <tr
                        key={r.id}
                        className={
                          idx % 2 === 1 ? "bg-[#fafaf7]" : "bg-white"
                        }
                      >
                        <td className="px-3 py-3 font-mono text-xs font-medium text-[#171a17]">
                          {r.numero}
                        </td>
                        <td className="px-3 py-3">
                          <div className="font-medium text-[#171a17]">
                            {mat?.numeroInventaire}
                          </div>
                          <div className="text-xs text-[#5c615b]">
                            {mat?.marque} {mat?.modele}
                          </div>
                        </td>
                        <td className="px-3 py-3">
                          <div className="text-[#171a17]">
                            {exp?.raisonSociale}
                          </div>
                          <div className="text-xs text-[#5c615b]">
                            {ag?.prenom} {ag?.nom}
                          </div>
                        </td>
                        <td className="px-3 py-3 text-xs text-[#5c615b] tabular-nums">
                          <div>{formatDateTime(r.dateDebut)}</div>
                          <div>→ {formatDateTime(r.dateFin)}</div>
                        </td>
                        <td className="px-3 py-3">
                          <StatusBadge tone={reservationTone(r.statut)}>
                            {STATUT_RESERVATION_LABELS[r.statut]}
                          </StatusBadge>
                        </td>
                        <td className="px-3 py-3 text-right">
                          {r.statut === "DEMANDEE" ? (
                            <div className="inline-flex gap-1.5">
                              <FlatButton
                                size="sm"
                                onClick={() => handleConfirm(r.id)}
                              >
                                Confirmer
                              </FlatButton>
                              <FlatButton
                                size="sm"
                                variant="secondary"
                                onClick={() => handleCancel(r.id)}
                              >
                                Annuler
                              </FlatButton>
                            </div>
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

          {/* État du parc & Factures */}
          <div className="space-y-6">
            <Surface className="p-6">
              <div className="flex items-center justify-between gap-3">
                <h2 className="text-base font-semibold text-[#171a17]">
                  État du parc
                </h2>
                <Link
                  href="/materiel"
                  className="text-xs font-medium text-[#1e4d3b] hover:underline"
                >
                  Gérer
                </Link>
              </div>
              <div className="mt-4 space-y-2">
                {materiels.slice(0, 6).map((m) => (
                  <div
                    key={m.id}
                    className="flex items-center justify-between gap-3 bg-[#f4f4f0] px-3 py-2.5"
                  >
                    <div className="min-w-0">
                      <div className="flex items-center gap-2">
                        <span className="font-mono text-xs font-semibold text-[#171a17]">
                          {m.numeroInventaire}
                        </span>
                        <span className="truncate text-sm text-[#171a17]">
                          {m.marque} {m.modele}
                        </span>
                      </div>
                    </div>
                    <StatusBadge tone={materielTone(m.etat)}>
                      {ETAT_MATERIEL_LABELS[m.etat]}
                    </StatusBadge>
                  </div>
                ))}
              </div>
            </Surface>

            <Surface className="p-6">
              <div className="flex items-center justify-between gap-3">
                <h2 className="text-base font-semibold text-[#171a17]">
                  Derniers bons & factures
                </h2>
                <Link
                  href="/facturation"
                  className="text-xs font-medium text-[#1e4d3b] hover:underline"
                >
                  Facturation
                </Link>
              </div>

              <div className="mt-4 space-y-2">
                {bons.slice(0, 3).map((b) => {
                  const mat = materiels.find((m) => m.id === b.materielId);
                  const cat = mat
                    ? getCategorieOfMateriel(mat, categories)
                    : undefined;
                  const montant = getBonMontantHT(b, materiels, tarifs);
                  return (
                    <div
                      key={b.id}
                      className="flex items-center justify-between gap-3 bg-[#f4f4f0] px-3 py-2.5"
                    >
                      <div>
                        <div className="text-sm font-medium text-[#171a17]">
                          Bon #{b.numero} · {mat?.numeroInventaire}
                        </div>
                        <div className="text-xs text-[#5c615b] tabular-nums">
                          {b.quantiteRealisee}{" "}
                          {cat
                            ? UNITE_FACTURATION_LABELS[cat.uniteFacturation]
                            : ""}{" "}
                          · {b.commune}
                        </div>
                      </div>
                      <div className="text-right font-mono text-xs font-semibold text-[#171a17] tabular-nums">
                        {formatEuros(montant.totalHT)} HT
                      </div>
                    </div>
                  );
                })}

                {factures.slice(0, 2).map((f) => {
                  const exp = exploitations.find(
                    (e) => e.id === f.exploitationId
                  );
                  return (
                    <div
                      key={f.id}
                      className="flex items-center justify-between gap-3 bg-[#efefe9] px-3 py-2.5"
                    >
                      <div>
                        <div className="font-mono text-xs font-semibold text-[#171a17]">
                          Facture {f.numero}
                        </div>
                        <div className="text-xs text-[#5c615b]">
                          {exp?.raisonSociale}
                        </div>
                      </div>
                      <StatusBadge tone={factureTone(f.statut)}>
                        {STATUT_FACTURE_LABELS[f.statut]}
                      </StatusBadge>
                    </div>
                  );
                })}
              </div>
            </Surface>
          </div>
        </div>
      </div>
    </AppShell>
  );
}
