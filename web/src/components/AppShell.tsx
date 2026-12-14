"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import {
  CalendarClock,
  ClipboardCheck,
  LayoutDashboard,
  LogIn,
  LogOut,
  Menu,
  Receipt,
  RefreshCw,
  Tractor,
  Users,
  Wrench,
  X,
} from "lucide-react";
import { useCuma } from "@/context/CumaContext";

const NAV_ITEMS = [
  { href: "/", label: "Tableau de bord", icon: LayoutDashboard },
  { href: "/materiel", label: "Matériel & Tarifs", icon: Tractor },
  { href: "/reservations", label: "Réservations", icon: CalendarClock },
  { href: "/bons", label: "Bons de travail", icon: ClipboardCheck },
  { href: "/adherents", label: "Adhérents & Salariés", icon: Users },
  { href: "/atelier", label: "Atelier & Pièces", icon: Wrench },
  { href: "/facturation", label: "Facturation", icon: Receipt },
];

export function AppShell({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();
  const router = useRouter();
  const { session, authReady, loading, error, logout, refreshData } = useCuma();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  useEffect(() => {
    if (authReady && !session && pathname !== "/connexion") {
      router.replace("/connexion");
    }
  }, [authReady, pathname, router, session]);

  const handleLogout = () => {
    logout();
    setMobileMenuOpen(false);
    router.push("/connexion");
  };

  if (!authReady || (!session && pathname !== "/connexion")) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-[#f4f4f0] px-5">
        <div className="bg-white px-6 py-4 text-sm text-[#5c615b]">
          Vérification de la session…
        </div>
      </div>
    );
  }

  const navContent = (
    <div className="flex h-full flex-col justify-between bg-[#eaeae4] p-5">
      <div className="space-y-8">
        <div>
          <Link
            href="/"
            onClick={() => setMobileMenuOpen(false)}
            className="block"
          >
            <div className="flex items-center gap-2.5">
              <div className="flex h-8 w-8 items-center justify-center bg-[#1e4d3b] text-xs font-semibold tracking-wider text-white">
                AP
              </div>
              <div>
                <div className="text-sm font-semibold tracking-tight text-[#171a17]">
                  AgriPartage
                </div>
                <div className="text-[11px] text-[#5c615b]">
                  CUMA du Haut-Limousin
                </div>
              </div>
            </div>
          </Link>
        </div>

        <nav className="space-y-1">
          {NAV_ITEMS.map((item) => {
            const Icon = item.icon;
            const active =
              item.href === "/"
                ? pathname === "/"
                : pathname.startsWith(item.href);

            return (
              <Link
                key={item.href}
                href={item.href}
                onClick={() => setMobileMenuOpen(false)}
                className={`flex items-center gap-3 px-3 py-2.5 text-sm transition-colors ${
                  active
                    ? "bg-[#1e4d3b] font-medium text-white"
                    : "text-[#4c504a] hover:bg-[#dfdfda] hover:text-[#171a17]"
                }`}
              >
                <Icon className="h-4 w-4 shrink-0" strokeWidth={1.75} />
                <span>{item.label}</span>
              </Link>
            );
          })}
        </nav>
      </div>

      <div className="space-y-3">
        <div className="bg-[#dfdfd8] px-3 py-2.5">
          <div className="flex items-center justify-between">
            <span className="text-[11px] font-medium uppercase tracking-wider text-[#5c615b]">
              API Spring Boot
            </span>
            {session && (
              <button
                type="button"
                onClick={() => void refreshData()}
                disabled={loading}
                className="cursor-pointer text-[#5c615b] hover:text-[#171a17] disabled:opacity-50"
                title="Actualiser les données"
              >
                <RefreshCw
                  className={`h-3.5 w-3.5 ${loading ? "animate-spin" : ""}`}
                  strokeWidth={1.75}
                />
              </button>
            )}
          </div>
          <p className="mt-0.5 text-xs leading-relaxed text-[#5c615b]">
            {error
              ? "Erreur de synchronisation API."
              : loading
                ? "Synchronisation en cours…"
                : "Connecté à PostgreSQL via JWT."}
          </p>
        </div>

        {session ? (
          <div className="bg-white p-3">
            <div className="text-xs font-medium text-[#171a17]">
              {session.nomComplet}
            </div>
            <div className="mt-0.5 truncate text-[11px] text-[#5c615b]">
              {session.role} · {session.exploitation ?? session.email}
            </div>
            <div className="mt-2.5 flex items-center gap-2">
              <Link
                href="/connexion"
                onClick={() => setMobileMenuOpen(false)}
                className="flex-1 bg-[#efefe9] px-2.5 py-1.5 text-center text-xs font-medium text-[#171a17] hover:bg-[#e5e5de]"
              >
                Changer
              </Link>
              <button
                type="button"
                onClick={handleLogout}
                className="cursor-pointer bg-[#efefe9] p-1.5 text-[#5c615b] hover:bg-[#f6dfdf] hover:text-[#8d1f24]"
                title="Déconnexion"
              >
                <LogOut className="h-3.5 w-3.5" strokeWidth={1.75} />
              </button>
            </div>
          </div>
        ) : (
          <Link
            href="/connexion"
            onClick={() => setMobileMenuOpen(false)}
            className="flex items-center justify-center gap-2 bg-[#1e4d3b] px-3 py-2.5 text-xs font-medium text-white hover:bg-[#163a2c]"
          >
            <LogIn className="h-3.5 w-3.5" strokeWidth={1.75} />
            <span>Se connecter</span>
          </Link>
        )}
      </div>
    </div>
  );

  return (
    <div className="min-h-screen bg-[#f4f4f0]">
      {/* Mobile top bar */}
      <header className="flex items-center justify-between bg-[#eaeae4] px-4 py-3 lg:hidden">
        <Link href="/" className="flex items-center gap-2">
          <div className="flex h-7 w-7 items-center justify-center bg-[#1e4d3b] text-xs font-semibold text-white">
            AP
          </div>
          <span className="text-sm font-semibold text-[#171a17]">
            AgriPartage
          </span>
        </Link>
        <button
          type="button"
          onClick={() => setMobileMenuOpen((v) => !v)}
          className="cursor-pointer bg-white p-2 text-[#171a17]"
          aria-label="Menu"
        >
          {mobileMenuOpen ? (
            <X className="h-4 w-4" strokeWidth={1.75} />
          ) : (
            <Menu className="h-4 w-4" strokeWidth={1.75} />
          )}
        </button>
      </header>

      {mobileMenuOpen && (
        <div className="fixed inset-0 z-40 lg:hidden">
          <div
            className="fixed inset-0 bg-[#171a17]/35"
            onClick={() => setMobileMenuOpen(false)}
          />
          <div className="relative z-50 h-full w-68">{navContent}</div>
        </div>
      )}

      <div className="flex min-h-screen">
        {/* Desktop fixed sidebar */}
        <aside className="hidden w-64 shrink-0 lg:block">
          <div className="sticky top-0 h-screen">{navContent}</div>
        </aside>

        {/* Main workspace */}
        <main className="min-w-0 flex-1 px-5 py-7 sm:px-8 lg:px-10 lg:py-9">
          <div className="mx-auto max-w-6xl">
            {error && (
              <div className="mb-6 flex items-center justify-between bg-[#f6dfdf] px-4 py-3 text-xs text-[#8d1f24]">
                <span>{error}</span>
                <button
                  type="button"
                  onClick={() => void refreshData()}
                  className="cursor-pointer font-medium underline"
                >
                  Réessayer
                </button>
              </div>
            )}
            {children}
          </div>
        </main>
      </div>
    </div>
  );
}
