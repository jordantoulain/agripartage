"use client";

import React, { useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import { ArrowLeft } from "lucide-react";
import {
  FlatButton,
  FlatInput,
  FlatSelect,
  NoticeBanner,
  Surface,
} from "@/components/ui";
import { useCuma } from "@/context/CumaContext";
import type { Role } from "@/types/domain";

const DEV_PROFILES: {
  label: string;
  email: string;
  motDePasse: string;
  role: Role;
  description: string;
}[] = [
  {
    label: "Administrateur CUMA",
    email: "admin@agripartage.fr",
    motDePasse: "AgriAdmin2026!",
    role: "ADMIN",
    description: "Accès complet : parc, adhérents, tarifs et facturation.",
  },
  {
    label: "Salarié (Chauffeur-mécanicien)",
    email: "salarie@agripartage.fr",
    motDePasse: "AgriSalarie2026!",
    role: "SALARIE",
    description: "État du matériel, bons de travail, atelier et stock pièces.",
  },
  {
    label: "Agriculteur adhérent",
    email: "agriculteur@agripartage.fr",
    motDePasse: "AgriUser2026!",
    role: "AGRICULTEUR",
    description: "Consultation du parc, réservations, bons et factures.",
  },
];

export default function ConnexionPage() {
  const router = useRouter();
  const { login, register, session } = useCuma();

  const [mode, setMode] = useState<"login" | "register">("login");
  const [email, setEmail] = useState("admin@agripartage.fr");
  const [motDePasse, setMotDePasse] = useState("AgriAdmin2026!");
  const [role, setRole] = useState<Role>("AGRICULTEUR");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!email.trim() || !motDePasse.trim()) {
      setError("Veuillez renseigner votre email et votre mot de passe.");
      return;
    }
    if (mode === "register" && motDePasse.length < 8) {
      setError("Le mot de passe doit contenir au moins 8 caractères.");
      return;
    }

    setSubmitting(true);
    setError(null);
    const res =
      mode === "login"
        ? await login(email.trim(), motDePasse)
        : await register(email.trim(), motDePasse, role);
    setSubmitting(false);

    if (res.ok) {
      router.push("/");
    } else {
      setError(res.message);
    }
  };

  const handleDevLogin = async (
    profileEmail: string,
    profilePassword: string
  ) => {
    setEmail(profileEmail);
    setMotDePasse(profilePassword);
    setMode("login");
    setSubmitting(true);
    setError(null);
    const res = await login(profileEmail, profilePassword);
    setSubmitting(false);

    if (res.ok) {
      router.push("/");
    } else {
      setError(res.message);
    }
  };

  return (
    <div className="flex min-h-screen flex-col justify-center bg-[#f4f4f0] px-5 py-12">
      <div className="mx-auto w-full max-w-md space-y-6">
        {session && (
          <Link
            href="/"
            className="inline-flex items-center gap-2 text-xs font-medium text-[#5c615b] hover:text-[#171a17]"
          >
            <ArrowLeft className="h-3.5 w-3.5" strokeWidth={1.75} />
            <span>Retour au tableau de bord</span>
          </Link>
        )}

        <Surface className="p-8">
          <div className="flex items-center gap-3">
            <div className="flex h-9 w-9 items-center justify-center bg-[#1e4d3b] text-xs font-semibold tracking-wider text-white">
              AP
            </div>
            <div>
              <h1 className="text-lg font-semibold text-[#171a17]">
                {mode === "login"
                  ? "Connexion AgriPartage"
                  : "Créer un compte"}
              </h1>
              <p className="text-xs text-[#5c615b]">
                CUMA du Haut-Limousin · Authentification JWT API
              </p>
            </div>
          </div>

          <div className="mt-6 grid grid-cols-2 gap-2 bg-[#f4f4f0] p-1">
            <button
              type="button"
              onClick={() => {
                setMode("login");
                setError(null);
              }}
              className={`cursor-pointer py-2 text-xs font-medium transition-colors ${
                mode === "login"
                  ? "bg-white text-[#171a17]"
                  : "text-[#5c615b] hover:text-[#171a17]"
              }`}
            >
              Se connecter
            </button>
            <button
              type="button"
              onClick={() => {
                setMode("register");
                setError(null);
              }}
              className={`cursor-pointer py-2 text-xs font-medium transition-colors ${
                mode === "register"
                  ? "bg-white text-[#171a17]"
                  : "text-[#5c615b] hover:text-[#171a17]"
              }`}
            >
              Créer un compte
            </button>
          </div>

          {error && (
            <div className="mt-5">
              <NoticeBanner
                tone="danger"
                message={error}
                onClose={() => setError(null)}
              />
            </div>
          )}

          <form onSubmit={handleSubmit} className="mt-6 space-y-4">
            <FlatInput
              label="Adresse email"
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
            />
            <FlatInput
              label="Mot de passe"
              type="password"
              required
              value={motDePasse}
              onChange={(e) => setMotDePasse(e.target.value)}
            />
            {mode === "register" && (
              <FlatSelect
                label="Rôle attribué"
                value={role}
                onChange={(e) => setRole(e.target.value as Role)}
              >
                <option value="AGRICULTEUR">Agriculteur</option>
                <option value="SALARIE">Salarié</option>
                <option value="ADMIN">Administrateur</option>
              </FlatSelect>
            )}
            <FlatButton type="submit" disabled={submitting} className="w-full">
              {submitting
                ? "Traitement en cours…"
                : mode === "login"
                  ? "Se connecter"
                  : "Créer le compte"}
            </FlatButton>
          </form>

          <div className="mt-8 space-y-2">
            <div className="text-[11px] font-medium uppercase tracking-wider text-[#5c615b]">
              Comptes de démo (profil Spring dev)
            </div>
            {DEV_PROFILES.map((p) => (
              <button
                key={p.role}
                type="button"
                disabled={submitting}
                onClick={() => void handleDevLogin(p.email, p.motDePasse)}
                className="w-full cursor-pointer bg-[#f4f4f0] p-3 text-left transition-colors hover:bg-[#e7e9e2] disabled:opacity-50"
              >
                <div className="flex items-center justify-between text-xs font-semibold text-[#171a17]">
                  <span>{p.label}</span>
                  <span className="font-mono text-[11px] text-[#1e4d3b]">
                    {p.role}
                  </span>
                </div>
                <p className="mt-0.5 text-xs text-[#5c615b]">{p.description}</p>
              </button>
            ))}
          </div>
        </Surface>
      </div>
    </div>
  );
}
