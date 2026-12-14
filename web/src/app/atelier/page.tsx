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
  type Tone,
} from "@/components/ui";
import { useCuma } from "@/context/CumaContext";
import {
  TYPE_INTERVENTION_LABELS,
  formatDate,
  formatEuros,
  getInterventionCoutPieces,
} from "@/lib/cuma";
import type { TypeIntervention } from "@/types/domain";

function interventionTone(type: TypeIntervention): Tone {
  if (type === "ENTRETIEN_PREVENTIF") return "accent";
  if (type === "REPARATION_PANNE") return "warning";
  return "danger";
}

export default function AtelierPage() {
  const {
    interventions,
    pieces,
    materiels,
    salaries,
    bons,
    session,
    createIntervention,
  } = useCuma();

  const canCreateIntervention =
    session?.role === "ADMIN" || session?.role === "SALARIE";

  const [tab, setTab] = useState<"interventions" | "pieces">(
    "interventions"
  );
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [feedback, setFeedback] = useState<{
    ok: boolean;
    message: string;
  } | null>(null);

  const [materielId, setMaterielId] = useState<number>(0);
  const [mecanicienId, setMecanicienId] = useState<number>(0);
  const [dateIntervention, setDateIntervention] = useState("2026-12-07");
  const [type, setType] = useState<TypeIntervention>("ENTRETIEN_PREVENTIF");
  const [dureeHeures, setDureeHeures] = useState("2.0");
  const [description, setDescription] = useState("");
  const [bonOrigineId, setBonOrigineId] = useState<string>("");
  const [montantFranchise, setMontantFranchise] = useState("");
  const [pieceId, setPieceId] = useState<string>("");
  const [quantitePiece, setQuantitePiece] = useState("1");

  const activeMaterielId = materiels.some((m) => m.id === materielId)
    ? materielId
    : (materiels[0]?.id ?? 0);
  const activeMecanicienId = salaries.some((s) => s.id === mecanicienId)
    ? mecanicienId
    : (salaries[1]?.id ?? salaries[0]?.id ?? 0);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await createIntervention({
      materielId: activeMaterielId,
      mecanicienId: activeMecanicienId,
      dateIntervention,
      type,
      dureeHeures: Number.parseFloat(dureeHeures),
      description,
      bonOrigineId: bonOrigineId ? Number(bonOrigineId) : undefined,
      montantFranchise: montantFranchise
        ? Number.parseFloat(montantFranchise)
        : undefined,
      piecesUtilisees: pieceId
        ? [
            {
              pieceId: Number(pieceId),
              quantiteUtilisee: Number.parseInt(quantitePiece, 10) || 1,
            },
          ]
        : [],
    });
    setFeedback(res);
    if (res.ok) {
      setDrawerOpen(false);
      setDescription("");
      setBonOrigineId("");
      setMontantFranchise("");
      setPieceId("");
    }
  };

  return (
    <AppShell>
      <div className="space-y-6">
        <PageHeader
          title="Atelier & Pièces"
          subtitle="Fiches d'intervention, coûts figés des pièces consommées (RG23) et franchises après casse (RG22)."
          action={
            <div className="flex flex-wrap items-center gap-3">
              <div className="flex bg-[#eaeae4] p-1">
                <button
                  type="button"
                  onClick={() => setTab("interventions")}
                  className={`cursor-pointer px-4 py-1.5 text-xs font-medium transition-colors ${
                    tab === "interventions"
                      ? "bg-[#1e4d3b] text-white"
                      : "text-[#5c615b] hover:text-[#171a17]"
                  }`}
                >
                  Fiches d&apos;atelier ({interventions.length})
                </button>
                <button
                  type="button"
                  onClick={() => setTab("pieces")}
                  className={`cursor-pointer px-4 py-1.5 text-xs font-medium transition-colors ${
                    tab === "pieces"
                      ? "bg-[#1e4d3b] text-white"
                      : "text-[#5c615b] hover:text-[#171a17]"
                  }`}
                >
                  Stock pièces ({pieces.length})
                </button>
              </div>

              {canCreateIntervention && (
                <FlatButton onClick={() => setDrawerOpen(true)}>
                  <Plus className="h-4 w-4" strokeWidth={1.75} />
                  <span>Nouvelle fiche</span>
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

        {tab === "interventions" ? (
          <div className="space-y-4">
            {interventions.map((interv) => {
              const mat = materiels.find((m) => m.id === interv.materielId);
              const meca = salaries.find((s) => s.id === interv.mecanicienId);
              const bonOrigine = interv.bonOrigineId
                ? bons.find((b) => b.id === interv.bonOrigineId)
                : undefined;
              const coutPieces = getInterventionCoutPieces(interv);

              return (
                <Surface key={interv.id} className="p-6">
                  <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
                    <div>
                      <div className="flex flex-wrap items-center gap-2.5">
                        <span className="font-mono text-xs font-semibold text-[#171a17]">
                          {interv.numero}
                        </span>
                        <StatusBadge tone={interventionTone(interv.type)}>
                          {TYPE_INTERVENTION_LABELS[interv.type]}
                        </StatusBadge>
                        <span className="text-xs text-[#5c615b] tabular-nums">
                          {formatDate(interv.dateIntervention)}
                        </span>
                      </div>
                      <h2 className="mt-2 text-base font-semibold text-[#171a17]">
                        {mat?.numeroInventaire} — {mat?.marque} {mat?.modele}
                      </h2>
                      <p className="mt-1 text-sm text-[#4c504a]">
                        {interv.description}
                      </p>
                    </div>

                    <div className="flex shrink-0 gap-3 text-right">
                      <div className="bg-[#f4f4f0] px-3.5 py-2">
                        <div className="text-[11px] uppercase tracking-wider text-[#5c615b]">
                          Coût pièces
                        </div>
                        <div className="font-mono text-sm font-semibold text-[#171a17] tabular-nums">
                          {formatEuros(coutPieces)}
                        </div>
                      </div>
                      {interv.montantFranchise !== undefined && (
                        <div className="bg-[#f6dfdf] px-3.5 py-2">
                          <div className="text-[11px] uppercase tracking-wider text-[#8d1f24]">
                            Franchise HT
                          </div>
                          <div className="font-mono text-sm font-semibold text-[#8d1f24] tabular-nums">
                            {formatEuros(interv.montantFranchise)}
                          </div>
                        </div>
                      )}
                    </div>
                  </div>

                  <div className="mt-4 flex flex-wrap gap-x-6 gap-y-2 text-xs text-[#5c615b]">
                    <span>
                      Mécanicien :{" "}
                      <strong className="font-medium text-[#171a17]">
                        {meca?.prenom} {meca?.nom}
                      </strong>
                    </span>
                    <span className="tabular-nums">
                      Durée passée :{" "}
                      <strong className="font-medium text-[#171a17]">
                        {interv.dureeHeures} h
                      </strong>
                    </span>
                    {bonOrigine && (
                      <span>
                        Bon d&apos;origine :{" "}
                        <strong className="font-mono font-medium text-[#171a17]">
                          #{bonOrigine.numero}
                        </strong>
                      </span>
                    )}
                  </div>

                  {interv.consommations.length > 0 && (
                    <div className="mt-4 space-y-1.5">
                      <div className="text-[11px] font-medium uppercase tracking-wider text-[#5c615b]">
                        Pièces consommées (prix figés)
                      </div>
                      {interv.consommations.map((c) => {
                        const piece = pieces.find((p) => p.id === c.pieceId);
                        return (
                          <div
                            key={c.id}
                            className="flex items-center justify-between gap-4 bg-[#f4f4f0] px-3 py-2 text-xs"
                          >
                            <div>
                              <span className="font-mono font-semibold text-[#171a17]">
                                {piece?.referenceFournisseur}
                              </span>{" "}
                              <span className="text-[#4c504a]">
                                · {piece?.libelle}
                              </span>
                            </div>
                            <div className="font-mono text-[#171a17] tabular-nums">
                              {c.quantiteUtilisee} ×{" "}
                              {formatEuros(c.prixUnitaireApplique)} ={" "}
                              <strong>
                                {formatEuros(
                                  c.quantiteUtilisee * c.prixUnitaireApplique
                                )}
                              </strong>
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  )}
                </Surface>
              );
            })}
          </div>
        ) : (
          <Surface className="p-6">
            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead>
                  <tr className="bg-[#f4f4f0] text-xs font-medium uppercase tracking-wider text-[#5c615b]">
                    <th className="px-3 py-2.5">Réf. fournisseur</th>
                    <th className="px-3 py-2.5">Désignation</th>
                    <th className="px-3 py-2.5 text-right">
                      Prix catalogue HT
                    </th>
                    <th className="px-3 py-2.5 text-right">Stock atelier</th>
                    <th className="px-3 py-2.5">Disponibilité</th>
                  </tr>
                </thead>
                <tbody>
                  {pieces.map((p, idx) => (
                    <tr
                      key={p.id}
                      className={idx % 2 === 1 ? "bg-[#fafaf7]" : "bg-white"}
                    >
                      <td className="px-3 py-3.5 font-mono text-xs font-semibold text-[#171a17]">
                        {p.referenceFournisseur}
                      </td>
                      <td className="px-3 py-3.5 text-[#171a17]">
                        {p.libelle}
                      </td>
                      <td className="px-3 py-3.5 text-right font-mono text-xs font-medium text-[#171a17] tabular-nums">
                        {formatEuros(p.prixUnitaire)}
                      </td>
                      <td className="px-3 py-3.5 text-right font-mono text-xs font-semibold text-[#171a17] tabular-nums">
                        {p.quantiteStock}
                      </td>
                      <td className="px-3 py-3.5">
                        <StatusBadge
                          tone={
                            p.quantiteStock === 0
                              ? "danger"
                              : p.quantiteStock <= 3
                                ? "warning"
                                : "success"
                          }
                        >
                          {p.quantiteStock === 0
                            ? "Rupture"
                            : p.quantiteStock <= 3
                              ? "Stock bas"
                              : "En stock"}
                        </StatusBadge>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </Surface>
        )}

        <DrawerPanel
          open={drawerOpen}
          title="Nouvelle fiche d'atelier"
          subtitle="Enregistre une intervention et décrémente automatiquement le stock de pièces."
          onClose={() => setDrawerOpen(false)}
        >
          <form onSubmit={handleSubmit} className="space-y-4">
            <FlatSelect
              label="Matériel concerné"
              value={activeMaterielId}
              onChange={(e) => setMaterielId(Number(e.target.value))}
            >
              {materiels.map((m) => (
                <option key={m.id} value={m.id}>
                  {m.numeroInventaire} — {m.marque} {m.modele}
                </option>
              ))}
            </FlatSelect>

            <div className="grid grid-cols-2 gap-3">
              <FlatSelect
                label="Type d'intervention"
                value={type}
                onChange={(e) => setType(e.target.value as TypeIntervention)}
              >
                <option value="ENTRETIEN_PREVENTIF">Entretien préventif</option>
                <option value="REPARATION_PANNE">Réparation panne</option>
                <option value="REPARATION_CASSE">Réparation casse</option>
              </FlatSelect>
              <FlatSelect
                label="Mécanicien"
                value={activeMecanicienId}
                onChange={(e) => setMecanicienId(Number(e.target.value))}
              >
                {salaries.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.prenom} {s.nom}
                  </option>
                ))}
              </FlatSelect>
            </div>

            <div className="grid grid-cols-2 gap-3">
              <FlatInput
                label="Date d'intervention"
                type="date"
                required
                value={dateIntervention}
                onChange={(e) => setDateIntervention(e.target.value)}
              />
              <FlatInput
                label="Durée (heures)"
                type="number"
                step="0.5"
                min="0.5"
                required
                value={dureeHeures}
                onChange={(e) => setDureeHeures(e.target.value)}
              />
            </div>

            {type === "REPARATION_CASSE" && (
              <div className="space-y-3 bg-[#f6dfdf] p-3.5">
                <div className="text-xs font-semibold uppercase tracking-wider text-[#8d1f24]">
                  Rattachement casse (RG22)
                </div>
                <FlatSelect
                  label="Bon de travail d'origine (obligatoire)"
                  value={bonOrigineId}
                  onChange={(e) => setBonOrigineId(e.target.value)}
                >
                  <option value="">Sélectionner un bon...</option>
                  {bons.map((b) => (
                    <option key={b.id} value={b.id}>
                      Bon #{b.numero} — {formatDate(b.dateUtilisation)} (
                      {b.commune})
                    </option>
                  ))}
                </FlatSelect>
                <FlatInput
                  label="Montant franchise HT (€, facultatif)"
                  type="number"
                  step="0.01"
                  min="0"
                  value={montantFranchise}
                  onChange={(e) => setMontantFranchise(e.target.value)}
                />
              </div>
            )}

            <div className="grid grid-cols-3 gap-3 bg-[#f4f4f0] p-3">
              <div className="col-span-2">
                <FlatSelect
                  label="Pièce consommée (optionnel)"
                  value={pieceId}
                  onChange={(e) => setPieceId(e.target.value)}
                >
                  <option value="">Aucune pièce</option>
                  {pieces.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.referenceFournisseur} — {p.libelle} ({p.quantiteStock}{" "}
                      en stock)
                    </option>
                  ))}
                </FlatSelect>
              </div>
              <FlatInput
                label="Qté"
                type="number"
                min="1"
                disabled={!pieceId}
                value={quantitePiece}
                onChange={(e) => setQuantitePiece(e.target.value)}
              />
            </div>

            <FlatTextarea
              label="Compte rendu des opérations"
              rows={3}
              required
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Opérations réalisées, contrôles effectués..."
            />

            <div className="flex justify-end gap-2 pt-2">
              <FlatButton
                type="button"
                variant="secondary"
                onClick={() => setDrawerOpen(false)}
              >
                Annuler
              </FlatButton>
              <FlatButton type="submit">Enregistrer la fiche</FlatButton>
            </div>
          </form>
        </DrawerPanel>
      </div>
    </AppShell>
  );
}
