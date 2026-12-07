import React, { useEffect, useState } from 'react';
import { ShieldCheck, Cpu, Mail, BookOpen, ExternalLink } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { dashboardApi } from '../services/api';

export default function SettingsPage() {
  const { user } = useAuth();
  const [sys, setSys] = useState(null);

  useEffect(() => {
    dashboardApi.stats().then((res) => setSys(res.data)).catch(() => {});
  }, []);

  return (
    <div className="space-y-6 max-w-3xl">
      <div>
        <h1 className="text-2xl font-bold text-navy-900">Settings & System Diagnostics</h1>
        <p className="text-sm text-slate-500 mt-1">
          Verify account identity, local Ollama AI status, SMTP environment readiness, and API documentation.
        </p>
      </div>

      <div className="card-surface p-6 space-y-4">
        <h2 className="text-base font-semibold text-navy-900">Authenticated Account</h2>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-sm">
          <div className="rounded-xl bg-slate-50 p-3.5">
            <div className="text-xs text-slate-500">Full Name</div>
            <div className="font-semibold text-navy-900 mt-0.5">{user?.fullName}</div>
          </div>
          <div className="rounded-xl bg-slate-50 p-3.5">
            <div className="text-xs text-slate-500">Verified Test-Send Email</div>
            <div className="font-semibold text-navy-900 mt-0.5">{user?.email}</div>
          </div>
        </div>
      </div>

      <div className="card-surface p-6 space-y-4">
        <h2 className="text-base font-semibold text-navy-900">Runtime Integrations</h2>
        <div className="space-y-3 text-sm">
          <div className="flex items-center justify-between rounded-xl border border-slate-200 p-4">
            <div className="flex items-center gap-3">
              <Cpu className="h-5 w-5 text-brand-500" />
              <div>
                <div className="font-semibold text-navy-900">Local Ollama AI Engine</div>
                <div className="text-xs text-slate-500">Falls back automatically to Java templates if unavailable.</div>
              </div>
            </div>
            <span className={`rounded-full px-3 py-1 text-xs font-semibold ${sys?.ollamaAvailable ? 'bg-emerald-50 text-emerald-700' : 'bg-amber-50 text-amber-800'}`}>
              {sys ? (sys.ollamaAvailable ? 'Online' : 'Fallback Active') : 'Checking...'}
            </span>
          </div>

          <div className="flex items-center justify-between rounded-xl border border-slate-200 p-4">
            <div className="flex items-center gap-3">
              <Mail className="h-5 w-5 text-indigo-500" />
              <div>
                <div className="font-semibold text-navy-900">Gmail SMTP (Environment Variables)</div>
                <div className="text-xs text-slate-500">Configured via MAIL_USERNAME and MAIL_PASSWORD.</div>
              </div>
            </div>
            <span className={`rounded-full px-3 py-1 text-xs font-semibold ${sys?.smtpConfigured ? 'bg-emerald-50 text-emerald-700' : 'bg-slate-100 text-slate-700'}`}>
              {sys ? (sys.smtpConfigured ? 'Configured' : 'Not Set') : 'Checking...'}
            </span>
          </div>

          <div className="flex items-center justify-between rounded-xl border border-slate-200 p-4">
            <div className="flex items-center gap-3">
              <ShieldCheck className="h-5 w-5 text-emerald-600" />
              <div>
                <div className="font-semibold text-navy-900">Safe Test-Send Restriction</div>
                <div className="text-xs text-slate-500">Outbound emails to real founders are blocked at the backend.</div>
              </div>
            </div>
            <span className="rounded-full bg-emerald-50 text-emerald-700 px-3 py-1 text-xs font-semibold">
              Enforced
            </span>
          </div>
        </div>
      </div>

      <div className="card-surface p-6 flex items-center justify-between">
        <div className="flex items-center gap-3">
          <BookOpen className="h-5 w-5 text-brand-500" />
          <div>
            <div className="text-sm font-semibold text-navy-900">Swagger / OpenAPI Documentation</div>
            <div className="text-xs text-slate-500">Inspect and test all REST API contracts interactively.</div>
          </div>
        </div>
        <a
          href="http://localhost:8080/swagger-ui.html"
          target="_blank"
          rel="noreferrer"
          className="btn-secondary text-xs"
        >
          Open Swagger UI <ExternalLink className="h-3.5 w-3.5" />
        </a>
      </div>
    </div>
  );
}
