"use client";

import React, { useMemo, useState } from "react";
import { Plus } from "lucide-react";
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
  STATUT_RESERVATION_LABELS,
  formatDateTime,
  getExploitationOfAgriculteur,
} from "@/lib/cuma";
import type { StatutReservation } from "@/types/domain";

function statutTone(statut: StatutReservation): Tone {
  if (statut === "CONFIRMEE") return "success";
  if (statut === "DEMANDEE") return "warning";
  return "neutral";
}

export default function ReservationsPage() {
  const {
    reservations,
    materiels,
    agriculteurs,
    exploitations,
    bons,
    createReservation,
    confirmerReservation,
    annulerReservation,
  } = useCuma();

  const [filterStatut, setFilterStatut] = useState<StatutReservation | "TOUS">(
    "TOUS"
  );
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [feedback, setFeedback] = useState<{
    ok: boolean;
    message: string;
  } | null>(null);

  const [materielId, setMaterielId] = useState<number>(0);
  const [demandeurId, setDemandeurId] = useState<number>(0);
  const [dateDebut, setDateDebut] = useState("2026-12-18T08:00");
  const [dateFin, setDateFin] = useState("2026-12-18T18:00");

  const activeMaterielId = materiels.some((m) => m.id === materielId)
    ? materielId
    : (materiels[0]?.id ?? 0);
  const activeDemandeurId = agriculteurs.some((a) => a.id === demandeurId)
    ? demandeurId
    : (agriculteurs[0]?.id ?? 0);

  const filtered = useMemo(() => {
    return reservations.filter((r) =>
      filterStatut === "TOUS" ? true : r.statut === filterStatut
    );
  }, [reservations, filterStatut]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await createReservation({
      materielId: activeMaterielId,
      demandeurId: activeDemandeurId,
      dateDebut,
      dateFin,
    });
    setFeedback(res);
    if (res.ok) setDrawerOpen(false);
  };

  return (
    <AppShell>
      <div className="space-y-6">
        <PageHeader
          title="Réservations"
          subtitle="Planning des mises à disposition, contrôle de disponibilité (RG12) et anti-chevauchement (RG13)."
          action={
            <FlatButton onClick={() => setDrawerOpen(true)}>
              <Plus className="h-4 w-4" strokeWidth={1.75} />
              <span>Nouvelle réservation</span>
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
          <div className="flex flex-wrap items-center justify-between gap-4">
            <div className="flex flex-wrap gap-1.5">
              {(["TOUS", "DEMANDEE", "CONFIRMEE", "ANNULEE"] as const).map(
                (st) => (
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
                    {st === "TOUS" ? "Toutes" : STATUT_RESERVATION_LABELS[st]}
                  </button>
                )
              )}
            </div>
            <div className="text-xs text-[#5c615b]">
              {filtered.length} réservation(s)
            </div>
          </div>

          <div className="mt-6 overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead>
                <tr className="bg-[#f4f4f0] text-xs font-medium uppercase tracking-wider text-[#5c615b]">
                  <th className="px-3 py-2.5">Numéro</th>
                  <th className="px-3 py-2.5">Matériel</th>
                  <th className="px-3 py-2.5">Demandeur & Exploitation</th>
                  <th className="px-3 py-2.5">Créneau</th>
                  <th className="px-3 py-2.5">Demande</th>
                  <th className="px-3 py-2.5">Statut</th>
                  <th className="px-3 py-2.5 text-right">Actions</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((r, idx) => {
                  const mat = materiels.find((m) => m.id === r.materielId);
                  const ag = agriculteurs.find((a) => a.id === r.demandeurId);
                  const exp = getExploitationOfAgriculteur(
                    r.demandeurId,
                    agriculteurs,
                    exploitations
                  );
                  const bonCount = bons.filter(
                    (b) => b.reservationId === r.id
                  ).length;
                  return (
                    <tr
                      key={r.id}
                      className={idx % 2 === 1 ? "bg-[#fafaf7]" : "bg-white"}
                    >
                      <td className="px-3 py-3.5 font-mono text-xs font-semibold text-[#171a17]">
                        <div>{r.numero}</div>
                        {bonCount > 0 && (
                          <div className="mt-0.5 text-[11px] font-normal text-[#1e4d3b]">
                            {bonCount} bon(s)
                          </div>
                        )}
                      </td>
                      <td className="px-3 py-3.5">
                        <div className="font-medium text-[#171a17]">
                          {mat?.numeroInventaire} · {mat?.marque} {mat?.modele}
                        </div>
                        <div className="text-xs text-[#5c615b]">
                          {mat ? ETAT_MATERIEL_LABELS[mat.etat] : ""}
                        </div>
                      </td>
                      <td className="px-3 py-3.5">
                        <div className="font-medium text-[#171a17]">
                          {exp?.raisonSociale}
                        </div>
                        <div className="text-xs text-[#5c615b]">
                          {ag?.prenom} {ag?.nom}
                        </div>
                      </td>
                      <td className="px-3 py-3.5 text-xs text-[#171a17] tabular-nums">
                        <div>Du {formatDateTime(r.dateDebut)}</div>
                        <div className="text-[#5c615b]">
                          Au {formatDateTime(r.dateFin)}
                        </div>
                      </td>
                      <td className="px-3 py-3.5 text-xs text-[#5c615b] tabular-nums">
                        {formatDateTime(r.dateDemande)}
                      </td>
                      <td className="px-3 py-3.5">
                        <StatusBadge tone={statutTone(r.statut)}>
                          {STATUT_RESERVATION_LABELS[r.statut]}
                        </StatusBadge>
                      </td>
                      <td className="px-3 py-3.5 text-right">
                        <div className="inline-flex gap-1.5">
                          {r.statut === "DEMANDEE" && (
                            <FlatButton
                              size="sm"
                              onClick={async () =>
                                setFeedback(await confirmerReservation(r.id))
                              }
                            >
                              Confirmer
                            </FlatButton>
                          )}
                          {r.statut !== "ANNULEE" && (
                            <FlatButton
                              size="sm"
                              variant="secondary"
                              onClick={async () =>
                                setFeedback(await annulerReservation(r.id))
                              }
                            >
                              Annuler
                            </FlatButton>
                          )}
                          {r.statut === "ANNULEE" && (
                            <span className="text-xs text-[#848982]">—</span>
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

        <DrawerPanel
          open={drawerOpen}
          title="Déposer une demande de réservation"
          subtitle="La réservation est créée au statut Demandée (RG12). L'exploitation est déduite du demandeur (RG11)."
          onClose={() => setDrawerOpen(false)}
        >
          <form onSubmit={handleSubmit} className="space-y-4">
            <FlatSelect
              label="Matériel"
              value={activeMaterielId}
              onChange={(e) => setMaterielId(Number(e.target.value))}
            >
              {materiels
                .filter((m) => m.etat !== "REFORME")
                .map((m) => (
                  <option key={m.id} value={m.id}>
                    {m.numeroInventaire} — {m.marque} {m.modele} (
                    {ETAT_MATERIEL_LABELS[m.etat]})
                  </option>
                ))}
            </FlatSelect>

            <FlatSelect
              label="Demandeur (Agriculteur)"
              value={activeDemandeurId}
              onChange={(e) => setDemandeurId(Number(e.target.value))}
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

            <FlatInput
              label="Date et heure de début"
              type="datetime-local"
              required
              value={dateDebut}
              onChange={(e) => setDateDebut(e.target.value)}
            />

            <FlatInput
              label="Date et heure de fin"
              type="datetime-local"
              required
              value={dateFin}
              onChange={(e) => setDateFin(e.target.value)}
            />

            <div className="flex justify-end gap-2 pt-2">
              <FlatButton
                type="button"
                variant="secondary"
                onClick={() => setDrawerOpen(false)}
              >
                Annuler
              </FlatButton>
              <FlatButton type="submit">Enregistrer la demande</FlatButton>
            </div>
          </form>
        </DrawerPanel>
      </div>
    </AppShell>
  );
}
