import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import {
  Search,
  MapPin,
  Building2,
  Calendar,
  Users,
  ExternalLink,
  Sparkles,
  ChevronLeft,
  ChevronRight,
  X,
  Compass,
} from 'lucide-react';
import { startupApi } from '../services/api';
import { CardSkeleton } from '../components/Skeleton';
import { MatchScoreBadge, VerificationBadge } from '../components/StatusBadge';
import EmptyState from '../components/EmptyState';

export default function DiscoverStartupsPage() {
  const [startups, setStartups] = useState([]);
  const [filterOpts, setFilterOpts] = useState({
    industries: [],
    locations: [],
    fundingStages: [],
    employeeSizes: [],
    technologies: [],
  });
  const [loading, setLoading] = useState(true);
  const [selectedStartup, setSelectedStartup] = useState(null);

  const [filters, setFilters] = useState({
    q: '',
    industry: '',
    location: '',
    fundingStage: '',
    employeeSize: '',
    technology: '',
    jobRole: '',
    sortBy: 'match',
    page: 0,
    size: 9,
  });
  const [pageMeta, setPageMeta] = useState({ totalElements: 0, totalPages: 1 });

  useEffect(() => {
    startupApi.filters().then((res) => setFilterOpts(res.data)).catch(() => {});
  }, []);

  useEffect(() => {
    fetchStartups();
  }, [filters]);

  const fetchStartups = async () => {
    setLoading(true);
    try {
      const cleanParams = Object.fromEntries(
        Object.entries(filters).filter(([, v]) => v !== '' && v !== null)
      );
      const res = await startupApi.list(cleanParams);
      setStartups(res.data.content || []);
      setPageMeta({
        totalElements: res.data.totalElements || 0,
        totalPages: Math.max(1, res.data.totalPages || 1),
      });
    } catch {
      setStartups([]);
    } finally {
      setLoading(false);
    }
  };

  const resetFilters = () => {
    setFilters({
      q: '',
      industry: '',
      location: '',
      fundingStage: '',
      employeeSize: '',
      technology: '',
      jobRole: '',
      sortBy: 'match',
      page: 0,
      size: 9,
    });
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-navy-900">Discover Startups</h1>
          <p className="text-sm text-slate-500 mt-1">
            Explore {pageMeta.totalElements} curated Indian startups with verified source links and personalized match insights.
          </p>
        </div>
        <Link to="/manage" className="btn-secondary text-xs">
          Manage Dataset / Import CSV
        </Link>
      </div>

      {/* Search & Filter Bar */}
      <div className="card-surface p-5 space-y-4">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-3">
          <div className="md:col-span-2 relative">
            <Search className="h-4 w-4 text-slate-400 absolute left-3.5 top-3" />
            <input
              className="input-field pl-10"
              placeholder="Search startup name, description, city, or sector..."
              value={filters.q}
              onChange={(e) => setFilters({ ...filters, q: e.target.value, page: 0 })}
            />
          </div>
          <input
            className="input-field"
            placeholder="Target role (e.g., Backend Engineer)"
            value={filters.jobRole}
            onChange={(e) => setFilters({ ...filters, jobRole: e.target.value, page: 0 })}
          />
          <select
            className="input-field"
            value={filters.sortBy}
            onChange={(e) => setFilters({ ...filters, sortBy: e.target.value, page: 0 })}
          >
            <option value="match">Sort by: Best Match</option>
            <option value="name">Sort by: Name (A–Z)</option>
            <option value="foundedYearDesc">Sort by: Newest Founded</option>
            <option value="foundedYearAsc">Sort by: Oldest Founded</option>
          </select>
        </div>

        <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-3">
          <select className="input-field" value={filters.industry} onChange={(e) => setFilters({ ...filters, industry: e.target.value, page: 0 })}>
            <option value="">All Industries</option>
            {filterOpts.industries.map((i) => <option key={i} value={i}>{i}</option>)}
          </select>
          <select className="input-field" value={filters.location} onChange={(e) => setFilters({ ...filters, location: e.target.value, page: 0 })}>
            <option value="">All Cities</option>
            {filterOpts.locations.map((l) => <option key={l} value={l}>{l}</option>)}
          </select>
          <select className="input-field" value={filters.fundingStage} onChange={(e) => setFilters({ ...filters, fundingStage: e.target.value, page: 0 })}>
            <option value="">All Funding Stages</option>
            {filterOpts.fundingStages.map((f) => <option key={f} value={f}>{f}</option>)}
          </select>
          <select className="input-field" value={filters.employeeSize} onChange={(e) => setFilters({ ...filters, employeeSize: e.target.value, page: 0 })}>
            <option value="">All Sizes</option>
            {filterOpts.employeeSizes.map((s) => <option key={s} value={s}>{s}</option>)}
          </select>
          <select className="input-field" value={filters.technology} onChange={(e) => setFilters({ ...filters, technology: e.target.value, page: 0 })}>
            <option value="">All Technologies</option>
            {filterOpts.technologies.map((t) => <option key={t} value={t}>{t}</option>)}
          </select>
          <button onClick={resetFilters} className="btn-secondary text-xs">
            Reset Filters
          </button>
        </div>
      </div>

      {/* Results Grid */}
      {loading ? (
        <CardSkeleton count={6} />
      ) : startups.length === 0 ? (
        <EmptyState
          icon={Compass}
          title="No startups match those filters"
          description="Try clearing one or more filters or broadening your search terms."
          action={<button onClick={resetFilters} className="btn-primary">Clear All Filters</button>}
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
          {startups.map((s) => (
            <div key={s.id} className="card-interactive p-5 flex flex-col justify-between gap-4">
              <div className="space-y-3">
                <div className="flex items-start justify-between gap-3">
                  <div className="flex items-center gap-3 min-w-0">
                    <div className="h-11 w-11 rounded-xl bg-gradient-to-br from-brand-500 to-indigo-600 text-white font-bold flex items-center justify-center shrink-0">
                      {s.name.slice(0, 2).toUpperCase()}
                    </div>
                    <div className="min-w-0">
                      <h3 className="font-bold text-navy-900 truncate">{s.name}</h3>
                      <div className="flex items-center gap-2 text-xs text-slate-500">
                        <span className="font-medium text-brand-600">{s.industry}</span>
                        <span>•</span>
                        <span className="inline-flex items-center gap-0.5"><MapPin className="h-3 w-3" /> {s.location}</span>
                      </div>
                    </div>
                  </div>
                  <MatchScoreBadge score={s.matchPercentage} />
                </div>

                <p className="text-xs text-slate-600 leading-relaxed line-clamp-3">{s.description}</p>

                <div className="rounded-xl bg-brand-50/60 border border-brand-100 p-2.5 text-[11px] text-brand-900 leading-snug">
                  <span className="font-semibold">Why it matches: </span>
                  {s.matchReason}
                </div>

                <div className="flex flex-wrap gap-1.5">
                  {(s.technologies || []).slice(0, 5).map((t) => (
                    <span key={t} className="rounded-md bg-slate-100 px-2 py-0.5 text-[11px] font-medium text-slate-700">
                      {t}
                    </span>
                  ))}
                </div>
              </div>

              <div className="pt-3 border-t border-slate-100 flex items-center justify-between text-xs text-slate-500">
                <div className="flex items-center gap-3">
                  {s.foundedYear && <span className="inline-flex items-center gap-1"><Calendar className="h-3.5 w-3.5" /> {s.foundedYear}</span>}
                  {s.employeeSize && <span className="inline-flex items-center gap-1"><Users className="h-3.5 w-3.5" /> {s.employeeSize}</span>}
                </div>
                <button
                  onClick={() => setSelectedStartup(s)}
                  className="font-semibold text-brand-600 hover:text-brand-700"
                >
                  View Details →
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Pagination */}
      {pageMeta.totalPages > 1 && (
        <div className="flex items-center justify-between pt-2">
          <div className="text-xs text-slate-500">
            Page {filters.page + 1} of {pageMeta.totalPages} ({pageMeta.totalElements} startups)
          </div>
          <div className="flex items-center gap-2">
            <button
              disabled={filters.page === 0}
              onClick={() => setFilters({ ...filters, page: filters.page - 1 })}
              className="btn-secondary py-1.5 px-3 text-xs"
            >
              <ChevronLeft className="h-4 w-4" /> Prev
            </button>
            <button
              disabled={filters.page + 1 >= pageMeta.totalPages}
              onClick={() => setFilters({ ...filters, page: filters.page + 1 })}
              className="btn-secondary py-1.5 px-3 text-xs"
            >
              Next <ChevronRight className="h-4 w-4" />
            </button>
          </div>
        </div>
      )}

      {/* Detailed Startup Modal */}
      {selectedStartup && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-navy-900/50 backdrop-blur-xs p-4">
          <div className="bg-white rounded-2xl max-w-2xl w-full max-h-[90vh] overflow-y-auto p-6 space-y-5 shadow-2xl">
            <div className="flex items-start justify-between gap-4">
              <div className="flex items-center gap-3.5">
                <div className="h-12 w-12 rounded-xl bg-brand-500 text-white font-bold flex items-center justify-center text-lg">
                  {selectedStartup.name.slice(0, 2).toUpperCase()}
                </div>
                <div>
                  <h2 className="text-xl font-bold text-navy-900">{selectedStartup.name}</h2>
                  <div className="text-xs text-slate-500 flex flex-wrap items-center gap-2 mt-0.5">
                    <span>{selectedStartup.industry}</span>
                    <span>•</span>
                    <span>{selectedStartup.location}</span>
                    {selectedStartup.fundingStage && <><span>•</span><span>{selectedStartup.fundingStage}</span></>}
                  </div>
                </div>
              </div>
              <button onClick={() => setSelectedStartup(null)} className="p-2 rounded-lg text-slate-400 hover:bg-slate-100">
                <X className="h-5 w-5" />
              </button>
            </div>

            <p className="text-sm text-slate-700 leading-relaxed">{selectedStartup.description}</p>

            <section className="rounded-xl border border-slate-200 bg-slate-50 p-4 space-y-1.5">
              <h4 className="text-xs font-semibold uppercase tracking-wide text-slate-600">Official company contact</h4>
              {selectedStartup.companyContactEmail ? (
                <>
                  <a className="text-sm font-semibold text-brand-700 hover:underline" href={`mailto:${selectedStartup.companyContactEmail}`}>{selectedStartup.companyContactEmail}</a>
                  <p className="text-xs text-slate-600">Contact function: {selectedStartup.companyContactType || 'Company contact'}</p>
                  {selectedStartup.companyContactVerifiedDate && <p className="text-xs text-slate-500">Checked: {selectedStartup.companyContactVerifiedDate}</p>}
                  {selectedStartup.companyContactSource && <a className="text-xs text-brand-600 hover:underline" href={selectedStartup.companyContactSource} target="_blank" rel="noreferrer">Official source ↗</a>}
                </>
              ) : (
                <p className="text-xs text-slate-600">No official company email verified yet. Use the company's website for its current contact options. This is not a founder email.</p>
              )}
            </section>

            <div className="grid grid-cols-2 sm:grid-cols-3 gap-3 text-xs bg-slate-50 rounded-xl p-4">
              <div><span className="text-slate-500 block">Founded</span><span className="font-semibold text-navy-900">{selectedStartup.foundedYear || 'N/A'}</span></div>
              <div><span className="text-slate-500 block">Team Size</span><span className="font-semibold text-navy-900">{selectedStartup.employeeSize || 'N/A'}</span></div>
              <div><span className="text-slate-500 block">Last Verified</span><span className="font-semibold text-navy-900">{selectedStartup.lastVerifiedDate}</span></div>
            </div>

            <div>
              <h4 className="text-xs font-semibold uppercase tracking-wide text-slate-500 mb-2">Founders</h4>
              <div className="space-y-2">
                {(selectedStartup.founders || []).map((f) => (
                  <div key={f.id} className="flex items-center justify-between rounded-xl border border-slate-200 p-3">
                    <div>
                      <div className="text-sm font-semibold text-navy-900">{f.founderName}</div>
                      <div className="text-xs text-slate-500">{f.designation}</div>
                    </div>
                    <div className="flex items-center gap-2.5">
                      <VerificationBadge status={f.verificationStatus} />
                      <Link to={`/founders/${f.id}`} className="btn-primary py-1.5 px-3 text-xs">
                        <Sparkles className="h-3.5 w-3.5" /> View Founder
                      </Link>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            <div className="flex flex-wrap items-center gap-3 pt-2 border-t border-slate-100 text-xs">
              <a href={selectedStartup.website} target="_blank" rel="noreferrer" className="btn-secondary py-2">
                <ExternalLink className="h-3.5 w-3.5" /> Website
              </a>
              {selectedStartup.careersPage && (
                <a href={selectedStartup.careersPage} target="_blank" rel="noreferrer" className="btn-secondary py-2">
                  <Building2 className="h-3.5 w-3.5" /> Careers Page
                </a>
              )}
              <a href={selectedStartup.sourceUrl} target="_blank" rel="noreferrer" className="text-brand-600 hover:underline ml-auto">
                Data Source ↗
              </a>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
