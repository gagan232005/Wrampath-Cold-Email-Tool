import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { ArrowLeft, Sparkles, ExternalLink, MapPin, Building2, Mail, ShieldAlert, CheckCircle2, Linkedin } from 'lucide-react';
import { founderApi } from '../services/api';
import { MatchScoreBadge, VerificationBadge } from '../components/StatusBadge';
import { useToast } from '../context/ToastContext';

export default function FounderProfilePage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { showToast } = useToast();
  const [founder, setFounder] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    founderApi
      .get(id)
      .then((res) => setFounder(res.data))
      .catch(() => showToast('Failed to load founder profile', 'error'))
      .finally(() => setLoading(false));
  }, [id]);

  if (loading) return <div className="card-surface p-8 animate-pulse h-96" />;
  if (!founder) {
    return (
      <div className="card-surface p-8 text-center">
        <p className="text-slate-600">Founder not found.</p>
        <Link to="/matches" className="btn-primary mt-4">Back to Matches</Link>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <button onClick={() => navigate(-1)} className="inline-flex items-center gap-1.5 text-sm font-medium text-slate-600 hover:text-navy-900">
        <ArrowLeft className="h-4 w-4" /> Back
      </button>

      {/* Hero Card */}
      <div className="card-surface p-6 sm:p-8 flex flex-col md:flex-row md:items-center justify-between gap-6">
        <div className="flex items-start gap-4">
          <div className="h-16 w-16 rounded-2xl bg-gradient-to-br from-brand-500 to-indigo-600 text-white text-xl font-bold flex items-center justify-center shrink-0">
            {founder.founderName.split(' ').map((n) => n[0]).slice(0, 2).join('')}
          </div>
          <div className="space-y-1.5">
            <div className="flex flex-wrap items-center gap-3">
              <h1 className="text-2xl font-bold text-navy-900">{founder.founderName}</h1>
              <MatchScoreBadge score={founder.matchScore} />
            </div>
            <p className="text-sm font-medium text-slate-700">{founder.designation}</p>
            <div className="flex flex-wrap items-center gap-3 text-xs text-slate-500">
              <span className="inline-flex items-center gap-1 font-semibold text-brand-600">
                <Building2 className="h-3.5 w-3.5" /> {founder.startupName} ({founder.startupIndustry})
              </span>
              <span className="inline-flex items-center gap-1">
                <MapPin className="h-3.5 w-3.5" /> {founder.startupLocation}
              </span>
            </div>
          </div>
        </div>

        <div className="flex flex-wrap gap-3">
          {founder.linkedinUrl && (
            <a href={founder.linkedinUrl} target="_blank" rel="noreferrer" className="btn-secondary text-xs">
              <Linkedin className="h-4 w-4 text-sky-600" /> Public LinkedIn
            </a>
          )}
          <button onClick={() => navigate(`/emails?founderId=${founder.id}`)} className="btn-primary">
            <Sparkles className="h-4 w-4" /> Generate Personalized Email
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Main Background */}
        <div className="lg:col-span-2 space-y-6">
          <div className="card-surface p-6 space-y-4">
            <h2 className="text-base font-semibold text-navy-900">Why This Person Is Relevant</h2>
            <p className="text-sm text-slate-700 leading-relaxed bg-brand-50/60 border border-brand-100 rounded-xl p-4">
              {founder.matchReason}
            </p>
            {founder.industryConnection && (
              <div className="text-xs text-slate-600">
                <span className="font-semibold text-navy-900">Industry Connection: </span>
                {founder.industryConnection}
              </div>
            )}
            {founder.sharedSkills?.length > 0 && (
              <div>
                <div className="text-xs font-semibold text-slate-500 mb-2">Shared Skills & Tech Alignment</div>
                <div className="flex flex-wrap gap-2">
                  {founder.sharedSkills.map((sk) => (
                    <span key={sk} className="inline-flex items-center gap-1 rounded-full bg-emerald-50 border border-emerald-200 px-3 py-1 text-xs font-medium text-emerald-800">
                      <CheckCircle2 className="h-3.5 w-3.5" /> {sk}
                    </span>
                  ))}
                </div>
              </div>
            )}
            {founder.relevantProjects?.length > 0 && (
              <div className="text-xs text-slate-700">
                <span className="font-semibold text-navy-900">Relevant Projects from Your Profile: </span>
                {founder.relevantProjects.join(', ')}
              </div>
            )}
          </div>

          <div className="card-surface p-6 space-y-4">
            <h2 className="text-base font-semibold text-navy-900">Founder Background & Experience</h2>
            <div className="space-y-3 text-sm text-slate-700 leading-relaxed">
              <div>
                <div className="text-xs font-semibold uppercase tracking-wide text-slate-500 mb-1">Background</div>
                <p>{founder.background || 'Not publicly listed'}</p>
              </div>
              <div>
                <div className="text-xs font-semibold uppercase tracking-wide text-slate-500 mb-1">Professional Experience</div>
                <p>{founder.professionalExperience || 'Not publicly listed'}</p>
              </div>
            </div>

            {founder.skills?.length > 0 && (
              <div>
                <div className="text-xs font-semibold uppercase tracking-wide text-slate-500 mb-2">Founder Focus & Skills</div>
                <div className="flex flex-wrap gap-1.5">
                  {founder.skills.map((sk) => (
                    <span key={sk} className="rounded-lg bg-slate-100 px-2.5 py-1 text-xs font-medium text-slate-700">
                      {sk}
                    </span>
                  ))}
                </div>
              </div>
            )}
          </div>
        </div>

        {/* Right Sidebar: Contact Transparency & Company */}
        <div className="space-y-6">
          <div className="card-surface p-6 space-y-4">
            <h2 className="text-base font-semibold text-navy-900">Public Contact & Verification</h2>
            <div className="flex items-center justify-between">
              <span className="text-xs text-slate-500">Email Status</span>
              <VerificationBadge status={founder.verificationStatus} />
            </div>

            <div className="rounded-xl bg-slate-50 border border-slate-200 p-3.5 space-y-2 text-xs">
              <div className="flex items-center gap-2 text-navy-900 font-medium">
                <Mail className="h-4 w-4 text-slate-400" />
                <span>{founder.publicEmail || 'Not publicly available'}</span>
              </div>
              <div className="text-slate-500">Source: {founder.emailSource || 'Not publicly listed'}</div>
              {founder.verificationDate && (
                <div className="text-slate-500">Checked: {founder.verificationDate}</div>
              )}
            </div>

            <div className="rounded-xl bg-amber-50 border border-amber-200 p-3 text-[11px] text-amber-800 flex items-start gap-2">
              <ShieldAlert className="h-4 w-4 text-amber-600 shrink-0 mt-0.5" />
              <span>
                WRAMPATH never invents founder email addresses and restricts test-sending strictly to your own inbox.
              </span>
            </div>
          </div>

          <div className="card-surface p-6 space-y-3">
            <h2 className="text-base font-semibold text-navy-900">About {founder.startupName}</h2>
            <p className="text-xs text-slate-600 leading-relaxed">{founder.startupDescription}</p>
            <div className="pt-2 flex flex-col gap-2 text-xs">
              <a href={founder.startupWebsite} target="_blank" rel="noreferrer" className="text-brand-600 hover:underline inline-flex items-center gap-1">
                Visit {founder.startupName} Website <ExternalLink className="h-3.5 w-3.5" />
              </a>
              <a href={founder.sourceUrl} target="_blank" rel="noreferrer" className="text-slate-500 hover:underline inline-flex items-center gap-1">
                Verify Profile Source <ExternalLink className="h-3.5 w-3.5" />
              </a>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
