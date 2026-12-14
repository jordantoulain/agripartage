"use client";

import React, { useState } from "react";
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
} from "@/components/ui";
import { useCuma } from "@/context/CumaContext";
import {
  FORME_JURIDIQUE_LABELS,
  POSTE_SALARIE_LABELS,
  formatDate,
  formatEuros,
} from "@/lib/cuma";
import type { FormeJuridique } from "@/types/domain";

export default function AdherentsPage() {
  const { exploitations, agriculteurs, salaries, session, createExploitation } =
    useCuma();

  const canCreateExploitation = session?.role === "ADMIN";

  const [tab, setTab] = useState<"exploitations" | "salaries">(
    "exploitations"
  );
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [feedback, setFeedback] = useState<{
    ok: boolean;
    message: string;
  } | null>(null);

  const [siret, setSiret] = useState("");
  const [raisonSociale, setRaisonSociale] = useState("");
  const [formeJuridique, setFormeJuridique] =
    useState<FormeJuridique>("GAEC");
  const [adresse, setAdresse] = useState("");
  const [nbPartsSociales, setNbPartsSociales] = useState("10");
  const [representantPrenom, setRepresentantPrenom] = useState("");
  const [representantNom, setRepresentantNom] = useState("");
  const [representantTelephone, setRepresentantTelephone] = useState("");
  const [representantEmail, setRepresentantEmail] = useState("");

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await createExploitation({
      siret,
      raisonSociale,
      formeJuridique,
      adresse,
      dateAdhesion: new Date().toISOString().slice(0, 10),
      nbPartsSociales: Number.parseInt(nbPartsSociales, 10) || 0,
      representant: {
        nom: representantNom,
        prenom: representantPrenom,
        telephone: representantTelephone,
        email: representantEmail,
      },
    });
    setFeedback(res);
    if (res.ok) {
      setDrawerOpen(false);
      setSiret("");
      setRaisonSociale("");
      setAdresse("");
      setRepresentantPrenom("");
      setRepresentantNom("");
      setRepresentantTelephone("");
      setRepresentantEmail("");
    }
  };

  return (
    <AppShell>
      <div className="space-y-6">
        <PageHeader
          title="Adhérents & Salariés"
          subtitle="Exploitations adhérentes (RG1–RG3) et personnel salarié de la CUMA (RG20)."
          action={
            <div className="flex flex-wrap items-center gap-3">
              <div className="flex bg-[#eaeae4] p-1">
                <button
                  type="button"
                  onClick={() => setTab("exploitations")}
                  className={`cursor-pointer px-4 py-1.5 text-xs font-medium transition-colors ${
                    tab === "exploitations"
                      ? "bg-[#1e4d3b] text-white"
                      : "text-[#5c615b] hover:text-[#171a17]"
                  }`}
                >
                  Exploitations ({exploitations.length})
                </button>
                <button
                  type="button"
                  onClick={() => setTab("salaries")}
                  className={`cursor-pointer px-4 py-1.5 text-xs font-medium transition-colors ${
                    tab === "salaries"
                      ? "bg-[#1e4d3b] text-white"
                      : "text-[#5c615b] hover:text-[#171a17]"
                  }`}
                >
                  Salariés ({salaries.length})
                </button>
              </div>

              {tab === "exploitations" && canCreateExploitation && (
                <FlatButton onClick={() => setDrawerOpen(true)}>
                  <Plus className="h-4 w-4" strokeWidth={1.75} />
                  <span>Nouvel adhérent</span>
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

        {tab === "exploitations" ? (
          <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
            {exploitations.map((exp) => {
              const membres = agriculteurs.filter(
                (a) => a.exploitationId === exp.id
              );
              const representant = membres.find(
                (a) => a.id === exp.representantId
              );
              return (
                <Surface key={exp.id} className="p-6">
                  <div className="flex items-start justify-between gap-3">
                    <div>
                      <div className="flex items-center gap-2">
                        <h2 className="text-base font-semibold text-[#171a17]">
                          {exp.raisonSociale}
                        </h2>
                        <StatusBadge tone="accent">
                          {FORME_JURIDIQUE_LABELS[exp.formeJuridique]}
                        </StatusBadge>
                      </div>
                      <div className="mt-1 font-mono text-xs text-[#5c615b] tabular-nums">
                        SIRET {exp.siret}
                      </div>
                    </div>
                    <div className="bg-[#f4f4f0] px-3 py-1.5 text-right">
                      <div className="text-[11px] uppercase tracking-wider text-[#5c615b]">
                        Parts
                      </div>
                      <div className="font-mono text-sm font-semibold text-[#171a17] tabular-nums">
                        {exp.nbPartsSociales}
                      </div>
                    </div>
                  </div>

                  <p className="mt-3 text-xs text-[#5c615b]">{exp.adresse}</p>
                  <p className="mt-1 text-xs text-[#848982] tabular-nums">
                    Adhésion le {formatDate(exp.dateAdhesion)} · Représentant :{" "}
                    <span className="font-medium text-[#171a17]">
                      {representant
                        ? `${representant.prenom} ${representant.nom}`
                        : "—"}
                    </span>
                  </p>

                  <div className="mt-4 space-y-1.5">
                    <div className="text-[11px] font-medium uppercase tracking-wider text-[#5c615b]">
                      Agriculteurs rattachés ({membres.length})
                    </div>
                    {membres.map((m) => (
                      <div
                        key={m.id}
                        className="flex flex-wrap items-center justify-between gap-2 bg-[#f4f4f0] px-3 py-2 text-xs"
                      >
                        <div className="flex items-center gap-2">
                          <span className="font-medium text-[#171a17]">
                            {m.prenom} {m.nom}
                          </span>
                          {m.id === exp.representantId && (
                            <StatusBadge tone="success">
                              Représentant
                            </StatusBadge>
                          )}
                        </div>
                        <div className="text-[#5c615b]">
                          {m.telephone} · {m.email}
                        </div>
                      </div>
                    ))}
                  </div>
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
                    <th className="px-3 py-2.5">Matricule</th>
                    <th className="px-3 py-2.5">Salarié</th>
                    <th className="px-3 py-2.5">Poste</th>
                    <th className="px-3 py-2.5">Date d&apos;embauche</th>
                    <th className="px-3 py-2.5 text-right">
                      Taux horaire facturé HT
                    </th>
                  </tr>
                </thead>
                <tbody>
                  {salaries.map((s, idx) => (
                    <tr
                      key={s.id}
                      className={idx % 2 === 1 ? "bg-[#fafaf7]" : "bg-white"}
                    >
                      <td className="px-3 py-3.5 font-mono text-xs font-semibold text-[#171a17]">
                        {s.matricule}
                      </td>
                      <td className="px-3 py-3.5 font-medium text-[#171a17]">
                        {s.prenom} {s.nom}
                      </td>
                      <td className="px-3 py-3.5">
                        <StatusBadge
                          tone={
                            s.poste === "CHAUFFEUR_MECANICIEN"
                              ? "accent"
                              : "neutral"
                          }
                        >
                          {POSTE_SALARIE_LABELS[s.poste]}
                        </StatusBadge>
                      </td>
                      <td className="px-3 py-3.5 text-xs text-[#5c615b] tabular-nums">
                        {formatDate(s.dateEmbauche)}
                      </td>
                      <td className="px-3 py-3.5 text-right font-mono text-xs font-semibold text-[#171a17] tabular-nums">
                        {formatEuros(s.tauxHoraireFacturation)} / h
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
          title="Nouvelle exploitation adhérente"
          subtitle="Saisie avec représentant légal obligatoire (RG1, RG2, RG3)."
          onClose={() => setDrawerOpen(false)}
        >
          <form onSubmit={handleSubmit} className="space-y-4">
            <FlatInput
              label="Raison sociale"
              required
              value={raisonSociale}
              onChange={(e) => setRaisonSociale(e.target.value)}
              placeholder="ex. GAEC des Châtaigniers"
            />
            <div className="grid grid-cols-2 gap-3">
              <FlatInput
                label="Numéro SIRET (14 chiffres)"
                required
                maxLength={14}
                value={siret}
                onChange={(e) => setSiret(e.target.value)}
                placeholder="87891234500011"
              />
              <FlatSelect
                label="Forme juridique"
                value={formeJuridique}
                onChange={(e) =>
                  setFormeJuridique(e.target.value as FormeJuridique)
                }
              >
                <option value="GAEC">GAEC</option>
                <option value="EARL">EARL</option>
                <option value="SCEA">SCEA</option>
                <option value="INDIVIDUELLE">Individuelle</option>
              </FlatSelect>
            </div>
            <FlatInput
              label="Adresse du siège"
              required
              value={adresse}
              onChange={(e) => setAdresse(e.target.value)}
              placeholder="Lieu-dit, code postal, commune"
            />
            <FlatInput
              label="Parts sociales souscrites"
              type="number"
              min="1"
              required
              value={nbPartsSociales}
              onChange={(e) => setNbPartsSociales(e.target.value)}
            />

            <div className="bg-[#f4f4f0] p-4 space-y-3">
              <div className="text-xs font-semibold uppercase tracking-wider text-[#5c615b]">
                Représentant auprès de la CUMA
              </div>
              <div className="grid grid-cols-2 gap-3">
                <FlatInput
                  label="Prénom"
                  required
                  value={representantPrenom}
                  onChange={(e) => setRepresentantPrenom(e.target.value)}
                />
                <FlatInput
                  label="Nom"
                  required
                  value={representantNom}
                  onChange={(e) => setRepresentantNom(e.target.value)}
                />
              </div>
              <FlatInput
                label="Téléphone"
                required
                value={representantTelephone}
                onChange={(e) => setRepresentantTelephone(e.target.value)}
                placeholder="06 00 00 00 00"
              />
              <FlatInput
                label="Email (unique)"
                type="email"
                required
                value={representantEmail}
                onChange={(e) => setRepresentantEmail(e.target.value)}
              />
            </div>

            <div className="flex justify-end gap-2 pt-2">
              <FlatButton
                type="button"
                variant="secondary"
                onClick={() => setDrawerOpen(false)}
              >
                Annuler
              </FlatButton>
              <FlatButton type="submit">Créer l&apos;exploitation</FlatButton>
            </div>
          </form>
        </DrawerPanel>
      </div>
    </AppShell>
  );
}
