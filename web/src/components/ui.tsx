"use client";

import React from "react";
import { X } from "lucide-react";

export type Tone = "neutral" | "success" | "warning" | "danger" | "accent";

const TONE_CLASSES: Record<Tone, string> = {
  neutral: "bg-[#e7e8e3] text-[#4c504a]",
  success: "bg-[#e1efe6] text-[#184c31]",
  warning: "bg-[#f4ebd4] text-[#7a4b00]",
  danger: "bg-[#f6dfdf] text-[#8d1f24]",
  accent: "bg-[#e2ece7] text-[#1e4d3b]",
};

export function Surface({
  children,
  className = "",
  variant = "white",
}: {
  children: React.ReactNode;
  className?: string;
  variant?: "white" | "subtle" | "muted";
}) {
  const bg =
    variant === "white"
      ? "bg-white"
      : variant === "subtle"
        ? "bg-[#efefe9]"
        : "bg-[#eaeae4]";
  return <div className={`${bg} ${className}`}>{children}</div>;
}

export function PageHeader({
  title,
  subtitle,
  action,
}: {
  title: string;
  subtitle?: string;
  action?: React.ReactNode;
}) {
  return (
    <div className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight text-[#171a17]">
          {title}
        </h1>
        {subtitle && (
          <p className="mt-1 text-sm text-[#5c615b]">{subtitle}</p>
        )}
      </div>
      {action && <div className="flex flex-wrap items-center gap-2">{action}</div>}
    </div>
  );
}

export function StatTile({
  label,
  value,
  hint,
  tone = "neutral",
}: {
  label: string;
  value: string | number;
  hint?: string;
  tone?: Tone;
}) {
  const accentBar =
    tone === "success"
      ? "bg-[#1e4d3b]"
      : tone === "warning"
        ? "bg-[#9c6500]"
        : tone === "danger"
          ? "bg-[#a1262b]"
          : tone === "accent"
            ? "bg-[#1e4d3b]"
            : "bg-[#c8cbc3]";

  return (
    <div className="bg-white p-5">
      <div className="flex items-center justify-between gap-3">
        <span className="text-xs font-medium uppercase tracking-wider text-[#5c615b]">
          {label}
        </span>
        <span className={`h-2 w-2 shrink-0 ${accentBar}`} />
      </div>
      <div className="mt-3 text-2xl font-semibold tracking-tight text-[#171a17] tabular-nums">
        {value}
      </div>
      {hint && <div className="mt-1.5 text-xs text-[#848982]">{hint}</div>}
    </div>
  );
}

export function StatusBadge({
  children,
  tone = "neutral",
}: {
  children: React.ReactNode;
  tone?: Tone;
}) {
  return (
    <span
      className={`inline-flex items-center px-2 py-0.5 text-xs font-medium ${TONE_CLASSES[tone]}`}
    >
      {children}
    </span>
  );
}

export function FlatButton({
  children,
  variant = "primary",
  size = "md",
  className = "",
  ...props
}: React.ButtonHTMLAttributes<HTMLButtonElement> & {
  variant?: "primary" | "secondary" | "ghost" | "danger";
  size?: "sm" | "md";
}) {
  const variants = {
    primary:
      "bg-[#1e4d3b] text-white hover:bg-[#163a2c] disabled:bg-[#8fa69d]",
    secondary:
      "bg-[#eaeae4] text-[#171a17] hover:bg-[#deded6] disabled:text-[#848982]",
    ghost:
      "bg-transparent text-[#5c615b] hover:bg-[#eaeae4] hover:text-[#171a17]",
    danger:
      "bg-[#f6dfdf] text-[#8d1f24] hover:bg-[#edd0d0] disabled:opacity-50",
  };
  const sizes = {
    sm: "px-3 py-1.5 text-xs font-medium",
    md: "px-4 py-2 text-sm font-medium",
  };
  return (
    <button
      {...props}
      className={`inline-flex cursor-pointer items-center justify-center gap-2 transition-colors focus:outline-none disabled:cursor-not-allowed ${variants[variant]} ${sizes[size]} ${className}`}
    >
      {children}
    </button>
  );
}

export function FlatInput({
  label,
  className = "",
  ...props
}: React.InputHTMLAttributes<HTMLInputElement> & {
  label?: string;
}) {
  return (
    <label className="block space-y-1.5">
      {label && (
        <span className="block text-xs font-medium text-[#5c615b]">
          {label}
        </span>
      )}
      <input
        {...props}
        className={`w-full bg-[#efefe9] px-3 py-2 text-sm text-[#171a17] placeholder:text-[#848982] focus:bg-[#e5e9e2] focus:outline-none ${className}`}
      />
    </label>
  );
}

export function FlatSelect({
  label,
  className = "",
  children,
  ...props
}: React.SelectHTMLAttributes<HTMLSelectElement> & {
  label?: string;
}) {
  return (
    <label className="block space-y-1.5">
      {label && (
        <span className="block text-xs font-medium text-[#5c615b]">
          {label}
        </span>
      )}
      <select
        {...props}
        className={`w-full bg-[#efefe9] px-3 py-2 text-sm text-[#171a17] focus:bg-[#e5e9e2] focus:outline-none ${className}`}
      >
        {children}
      </select>
    </label>
  );
}

export function FlatTextarea({
  label,
  className = "",
  ...props
}: React.TextareaHTMLAttributes<HTMLTextAreaElement> & {
  label?: string;
}) {
  return (
    <label className="block space-y-1.5">
      {label && (
        <span className="block text-xs font-medium text-[#5c615b]">
          {label}
        </span>
      )}
      <textarea
        {...props}
        className={`w-full bg-[#efefe9] px-3 py-2 text-sm text-[#171a17] placeholder:text-[#848982] focus:bg-[#e5e9e2] focus:outline-none ${className}`}
      />
    </label>
  );
}

export function NoticeBanner({
  tone = "accent",
  message,
  onClose,
}: {
  tone?: Tone;
  message: string;
  onClose?: () => void;
}) {
  return (
    <div
      className={`flex items-center justify-between gap-4 px-4 py-3 text-sm ${TONE_CLASSES[tone]}`}
    >
      <span>{message}</span>
      {onClose && (
        <button
          type="button"
          onClick={onClose}
          className="cursor-pointer p-1 opacity-70 hover:opacity-100"
          aria-label="Fermer"
        >
          <X className="h-4 w-4" strokeWidth={1.75} />
        </button>
      )}
    </div>
  );
}

export function DrawerPanel({
  open,
  title,
  subtitle,
  onClose,
  children,
}: {
  open: boolean;
  title: string;
  subtitle?: string;
  onClose: () => void;
  children: React.ReactNode;
}) {
  if (!open) return null;

  return (
    <div className="fixed inset-0 z-50 flex justify-end bg-[#171a17]/35">
      <div className="flex h-full w-full max-w-lg flex-col bg-white">
        <div className="flex items-start justify-between gap-4 bg-[#f4f4f0] px-6 py-5">
          <div>
            <h2 className="text-lg font-semibold text-[#171a17]">{title}</h2>
            {subtitle && (
              <p className="mt-0.5 text-xs text-[#5c615b]">{subtitle}</p>
            )}
          </div>
          <button
            type="button"
            onClick={onClose}
            className="cursor-pointer p-1.5 text-[#5c615b] hover:bg-[#e7e8e3] hover:text-[#171a17]"
            aria-label="Fermer le panneau"
          >
            <X className="h-4 w-4" strokeWidth={1.75} />
          </button>
        </div>
        <div className="flex-1 overflow-y-auto p-6">{children}</div>
      </div>
    </div>
  );
}
