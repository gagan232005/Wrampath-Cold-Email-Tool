import React from 'react';

export default function Logo({ compact = false }) {
  return (
    <div className="flex items-center gap-2.5 select-none">
      <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-brand-500 to-indigo-600 shadow-sm">
        <svg viewBox="0 0 24 24" className="h-5 w-5 text-white" fill="none" stroke="currentColor" strokeWidth="2.3" strokeLinecap="round" strokeLinejoin="round">
          <path d="M4 17L9 7l3.5 6L16 8l4 9" />
          <circle cx="20" cy="7" r="1.8" fill="currentColor" />
        </svg>
      </div>
      {!compact && (
        <div>
          <div className="text-base font-extrabold tracking-tight text-navy-900 leading-none">
            WRAM<span className="text-brand-500">PATH</span>
          </div>
          <div className="text-[10px] font-medium text-slate-500 mt-0.5">
            Your path to the right people
          </div>
        </div>
      )}
    </div>
  );
}
