import type { Metadata } from "next";
import "./globals.css";
import { CumaProvider } from "@/context/CumaContext";

export const metadata: Metadata = {
  title: "AgriPartage — CUMA du Haut-Limousin",
  description:
    "Gestion centralisée des adhérents, matériels, réservations, bons de travail, atelier et facturation.",
  manifest: "/site.webmanifest",
  icons: {
    icon: [
      { url: "/favicon.ico", sizes: "any" },
      { url: "/favicon.svg", type: "image/svg+xml" },
      { url: "/favicon-96x96.png", sizes: "96x96", type: "image/png" },
    ],
    apple: [
      { url: "/apple-touch-icon.png", sizes: "180x180", type: "image/png" },
    ],
    shortcut: ["/favicon.ico"],
  },
  appleWebApp: {
    title: "AgriPartage",
  },
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="fr">
      <body className="min-h-screen bg-[#f4f4f0] font-sans text-[#171a17] antialiased selection:bg-[#1e4d3b] selection:text-white">
        <CumaProvider>{children}</CumaProvider>
      </body>
    </html>
  );
}
