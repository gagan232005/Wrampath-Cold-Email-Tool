import React from 'react';

const VERIFICATION_STYLES = {
  VERIFIED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  UNVERIFIED: 'bg-amber-50 text-amber-700 border-amber-200',
  UNAVAILABLE: 'bg-slate-100 text-slate-600 border-slate-200',
};

const OUTREACH_STYLES = {
  DRAFT: 'bg-slate-100 text-slate-700 border-slate-200',
  APPROVED: 'bg-indigo-50 text-indigo-700 border-indigo-200',
  SENT: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  FAILED: 'bg-rose-50 text-rose-700 border-rose-200',
  REPLIED: 'bg-brand-50 text-brand-700 border-brand-200',
  FOLLOW_UP_REQUIRED: 'bg-amber-50 text-amber-700 border-amber-200',
};

export function VerificationBadge({ status }) {
  const label = status === 'VERIFIED' ? 'Verified' : status === 'UNVERIFIED' ? 'Unverified' : 'Email Unavailable';
  return (
    <span className={`inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-medium ${VERIFICATION_STYLES[status] || VERIFICATION_STYLES.UNAVAILABLE}`}>
      {label}
    </span>
  );
}

export function OutreachStatusBadge({ status }) {
  const label = (status || 'DRAFT').replace(/_/g, ' ');
  return (
    <span className={`inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold capitalize ${OUTREACH_STYLES[status] || OUTREACH_STYLES.DRAFT}`}>
      {label.toLowerCase()}
    </span>
  );
}

export function MatchScoreBadge({ score }) {
  const val = Math.round(score || 0);
  const color =
    val >= 70
      ? 'bg-emerald-50 text-emerald-700 border-emerald-200'
      : val >= 45
      ? 'bg-brand-50 text-brand-700 border-brand-200'
      : 'bg-amber-50 text-amber-700 border-amber-200';
  return (
    <span className={`inline-flex items-center gap-1 rounded-full border px-2.5 py-0.5 text-xs font-bold ${color}`}>
      {val}% match
    </span>
  );
}
