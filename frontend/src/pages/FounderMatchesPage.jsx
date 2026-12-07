import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { RefreshCw, Sparkles, UserCheck, MapPin, Building2, ArrowRight } from 'lucide-react';
import { matchApi } from '../services/api';
import { useToast } from '../context/ToastContext';
import { CardSkeleton } from '../components/Skeleton';
import { MatchScoreBadge, VerificationBadge } from '../components/StatusBadge';
import EmptyState from '../components/EmptyState';

export default function FounderMatchesPage() {
  const navigate = useNavigate();
  const { showToast } = useToast();
  const [matches, setMatches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [recomputing, setRecomputing] = useState(false);

  useEffect(() => {
    loadMatches(false);
  }, []);

  const loadMatches = async (recalc) => {
    if (recalc) setRecomputing(true);
    else setLoading(true);
    try {
      const res = await matchApi.recommended(recalc);
      setMatches(res.data || []);
      if (recalc) showToast('Founder match scores recalculated!', 'success');
    } catch {
      showToast('Failed to load founder matches', 'error');
    } finally {
      setLoading(false);
      setRecomputing(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-navy-900">Intelligent Founder Matches</h1>
          <p className="text-sm text-slate-500 mt-1">
            Explainable ranking: Skills (30%) + Industry (20%) + Projects (20%) + Role (15%) + Education/Exp (10%) + City (5%).
          </p>
        </div>
        <button onClick={() => loadMatches(true)} disabled={recomputing} className="btn-secondary shrink-0">
          <RefreshCw className={`h-4 w-4 ${recomputing ? 'animate-spin' : ''}`} />
          {recomputing ? 'Recalculating...' : 'Recalculate Scores'}
        </button>
      </div>

      {loading ? (
        <CardSkeleton count={6} />
      ) : matches.length === 0 ? (
        <EmptyState
          icon={UserCheck}
          title="No founder matches yet"
          description="Complete your profile skills, projects, and preferred industries to generate personalized founder rankings."
          action={<Link to="/profile" className="btn-primary">Update My Profile</Link>}
        />
      ) : (
        <div className="space-y-4">
          {matches.map((m, idx) => (
            <div key={m.founderId} className="card-interactive p-5 sm:p-6">
              <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-5">
                <div className="space-y-3 flex-1">
                  <div className="flex flex-wrap items-center gap-3">
                    <span className="inline-flex h-7 w-7 items-center justify-center rounded-lg bg-slate-100 text-xs font-bold text-slate-600">
                      #{idx + 1}
                    </span>
                    <h3 className="text-lg font-bold text-navy-900">{m.founderName}</h3>
                    <MatchScoreBadge score={m.totalScore} />
                    <VerificationBadge status={m.verificationStatus} />
                  </div>

                  <div className="flex flex-wrap items-center gap-3 text-xs text-slate-600">
                    <span className="font-semibold text-navy-800">{m.designation}</span>
                    <span>â€¢</span>
                    <span className="inline-flex items-center gap-1 font-semibold text-brand-600">
                      <Building2 className="h-3.5 w-3.5" /> {m.startupName} ({m.startupIndustry})
                    </span>
                    <span>â€¢</span>
                    <span className="inline-flex items-center gap-1">
                      <MapPin className="h-3.5 w-3.5" /> {m.startupLocation}
                    </span>
                  </div>

                  <p className="text-sm text-slate-700 bg-slate-50 rounded-xl px-3.5 py-2.5 border border-slate-100">
                    {m.matchReason}
                  </p>

                  {/* Weight Breakdown Pills */}
                  <div className="grid grid-cols-3 sm:grid-cols-6 gap-2 text-[11px]">
                    {[
                      { label: 'Skills (30%)', val: m.skillsScore },
                      { label: 'Industry (20%)', val: m.industryScore },
                      { label: 'Projects (20%)', val: m.projectScore },
                      { label: 'Role (15%)', val: m.roleScore },
                      { label: 'Edu/Exp (10%)', val: m.educationExperienceScore },
                      { label: 'City (5%)', val: m.locationScore },
                    ].map((b) => (
                      <div key={b.label} className="rounded-lg border border-slate-200/80 px-2.5 py-1.5 bg-white">
                        <div className="text-slate-500">{b.label}</div>
                        <div className="font-bold text-navy-900">{Math.round(b.val)}%</div>
                      </div>
                    ))}
                  </div>

                  {m.sharedSkills?.length > 0 && (
                    <div className="flex flex-wrap items-center gap-1.5">
                      <span className="text-xs font-semibold text-slate-500 mr-1">Shared skills:</span>
                      {m.sharedSkills.map((sk) => (
                        <span key={sk} className="rounded-full bg-brand-50 text-brand-700 border border-brand-100 px-2.5 py-0.5 text-xs font-medium">
                          {sk}
                        </span>
                      ))}
                    </div>
                  )}
                </div>

                <div className="flex sm:flex-row lg:flex-col gap-2.5 shrink-0">
                  <button
                    onClick={() => navigate(`/emails?founderId=${m.founderId}`)}
                    className="btn-primary text-xs"
                  >
                    <Sparkles className="h-4 w-4" /> Generate Cold Email
                  </button>
                  <Link to={`/founders/${m.founderId}`} className="btn-secondary text-xs">
                    Founder Profile <ArrowRight className="h-3.5 w-3.5" />
                  </Link>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

