import React, { useState, useEffect } from 'react';
import { Plus, Upload, Trash2, Building2, Users } from 'lucide-react';
import { startupApi, founderApi } from '../services/api';
import { useToast } from '../context/ToastContext';
import { VerificationBadge } from '../components/StatusBadge';

export default function ManagementPage() {
  const { showToast } = useToast();
  const [tab, setTab] = useState('startups');
  const [startups, setStartups] = useState([]);
  const [founders, setFounders] = useState([]);

  const [newStartup, setNewStartup] = useState({
    name: '', website: '', industry: 'SaaS', description: '', location: 'Bengaluru',
    foundedYear: 2022, employeeSize: '11-50', fundingStage: 'Seed', sourceUrl: '', technologiesText: '',
  });

  const [newFounder, setNewFounder] = useState({
    startupId: '', founderName: '', designation: 'Co-founder & CEO', background: '',
    professionalExperience: '', linkedinUrl: '', publicEmail: '', emailSource: 'Not publicly listed',
    verificationStatus: 'UNAVAILABLE', sourceUrl: '', skillsText: '',
  });

  useEffect(() => {
    loadAll();
  }, []);

  const loadAll = async () => {
    try {
      const [sRes, fRes] = await Promise.all([
        startupApi.list({ page: 0, size: 100, sortBy: 'name' }),
        founderApi.list({ page: 0, size: 100 }),
      ]);
      const sList = sRes.data.content || [];
      setStartups(sList);
      setFounders(fRes.data.content || []);
      if (sList.length > 0 && !newFounder.startupId) {
        setNewFounder((p) => ({ ...p, startupId: String(sList[0].id) }));
      }
    } catch {}
  };

  const handleCreateStartup = async (e) => {
    e.preventDefault();
    try {
      await startupApi.create({
        ...newStartup,
        foundedYear: Number(newStartup.foundedYear) || null,
        technologies: newStartup.technologiesText.split(',').map((s) => s.trim()).filter(Boolean),
      });
      showToast('Startup added to curated dataset!', 'success');
      setNewStartup({ name: '', website: '', industry: 'SaaS', description: '', location: 'Bengaluru', foundedYear: 2022, employeeSize: '11-50', fundingStage: 'Seed', sourceUrl: '', technologiesText: '' });
      loadAll();
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to add startup', 'error');
    }
  };

  const handleCreateFounder = async (e) => {
    e.preventDefault();
    try {
      await founderApi.create({
        ...newFounder,
        startupId: Number(newFounder.startupId),
        skills: newFounder.skillsText.split(',').map((s) => s.trim()).filter(Boolean),
      });
      showToast('Founder added!', 'success');
      setNewFounder((p) => ({ ...p, founderName: '', background: '', professionalExperience: '', linkedinUrl: '', publicEmail: '', sourceUrl: '', skillsText: '' }));
      loadAll();
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to add founder', 'error');
    }
  };

  const handleCsvUpload = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    try {
      const res = await startupApi.importCsv(file);
      showToast(`CSV Import: ${res.data.importedStartups} imported, ${res.data.skippedDuplicates} duplicates skipped.`, 'success');
      loadAll();
    } catch (err) {
      showToast(err.response?.data?.message || 'CSV import failed', 'error');
    } finally {
      e.target.value = '';
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-navy-900">Startup & Founder Dataset Manager</h1>
          <p className="text-sm text-slate-500 mt-1">
            Curate verified Indian startup records, import via CSV, and maintain honest email verification statuses.
          </p>
        </div>

        <label className="btn-secondary text-xs cursor-pointer shrink-0">
          <Upload className="h-4 w-4" /> Import Startups CSV
          <input type="file" accept=".csv" className="hidden" onChange={handleCsvUpload} />
        </label>
      </div>

      {/* Tabs */}
      <div className="flex gap-2">
        <button onClick={() => setTab('startups')} className={tab === 'startups' ? 'btn-primary text-xs' : 'btn-secondary text-xs'}>
          <Building2 className="h-4 w-4" /> Startups ({startups.length})
        </button>
        <button onClick={() => setTab('founders')} className={tab === 'founders' ? 'btn-primary text-xs' : 'btn-secondary text-xs'}>
          <Users className="h-4 w-4" /> Founders ({founders.length})
        </button>
      </div>

      {tab === 'startups' ? (
        <div className="space-y-6">
          <form onSubmit={handleCreateStartup} className="card-surface p-5 space-y-4">
            <h2 className="text-sm font-bold text-navy-900">Add Verified Startup</h2>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
              <input className="input-field" required placeholder="Startup Name" value={newStartup.name} onChange={(e) => setNewStartup({ ...newStartup, name: e.target.value })} />
              <input className="input-field" required placeholder="Official Website (https://...)" value={newStartup.website} onChange={(e) => setNewStartup({ ...newStartup, website: e.target.value })} />
              <input className="input-field" required placeholder="Source URL (https://...)" value={newStartup.sourceUrl} onChange={(e) => setNewStartup({ ...newStartup, sourceUrl: e.target.value })} />
              <input className="input-field" required placeholder="Industry (e.g. FinTech, SaaS)" value={newStartup.industry} onChange={(e) => setNewStartup({ ...newStartup, industry: e.target.value })} />
              <input className="input-field" required placeholder="City (e.g. Bengaluru)" value={newStartup.location} onChange={(e) => setNewStartup({ ...newStartup, location: e.target.value })} />
              <input className="input-field" placeholder="Technologies (comma-separated)" value={newStartup.technologiesText} onChange={(e) => setNewStartup({ ...newStartup, technologiesText: e.target.value })} />
            </div>
            <textarea rows={2} required className="input-field" placeholder="Company description..." value={newStartup.description} onChange={(e) => setNewStartup({ ...newStartup, description: e.target.value })} />
            <div className="flex justify-end">
              <button type="submit" className="btn-primary text-xs"><Plus className="h-4 w-4" /> Add Startup</button>
            </div>
          </form>

          <div className="card-surface overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-slate-100 bg-slate-50 text-slate-500 uppercase">
                <tr>
                  <th className="px-4 py-3">Name</th>
                  <th className="px-4 py-3">Industry</th>
                  <th className="px-4 py-3">Location</th>
                  <th className="px-4 py-3">Verified</th>
                  <th className="px-4 py-3 text-right">Remove</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {startups.map((s) => (
                  <tr key={s.id}>
                    <td className="px-4 py-3 font-semibold text-navy-900">{s.name}</td>
                    <td className="px-4 py-3">{s.industry}</td>
                    <td className="px-4 py-3">{s.location}</td>
                    <td className="px-4 py-3 text-slate-500">{s.lastVerifiedDate}</td>
                    <td className="px-4 py-3 text-right">
                      <button
                        onClick={() => startupApi.remove(s.id).then(() => { showToast('Deleted', 'info'); loadAll(); })}
                        className="text-slate-400 hover:text-rose-600 p-1"
                      >
                        <Trash2 className="h-4 w-4" />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      ) : (
        <div className="space-y-6">
          <form onSubmit={handleCreateFounder} className="card-surface p-5 space-y-4">
            <h2 className="text-sm font-bold text-navy-900">Add Verified Founder</h2>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
              <select className="input-field" value={newFounder.startupId} onChange={(e) => setNewFounder({ ...newFounder, startupId: e.target.value })}>
                {startups.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
              </select>
              <input className="input-field" required placeholder="Founder Full Name" value={newFounder.founderName} onChange={(e) => setNewFounder({ ...newFounder, founderName: e.target.value })} />
              <input className="input-field" required placeholder="Designation" value={newFounder.designation} onChange={(e) => setNewFounder({ ...newFounder, designation: e.target.value })} />
              <input className="input-field" required placeholder="Source URL (https://...)" value={newFounder.sourceUrl} onChange={(e) => setNewFounder({ ...newFounder, sourceUrl: e.target.value })} />
              <input className="input-field" placeholder="Public Email (leave blank if unavailable)" value={newFounder.publicEmail} onChange={(e) => setNewFounder({ ...newFounder, publicEmail: e.target.value })} />
              <input className="input-field" placeholder="Skills (comma-separated)" value={newFounder.skillsText} onChange={(e) => setNewFounder({ ...newFounder, skillsText: e.target.value })} />
            </div>
            <textarea rows={2} className="input-field" placeholder="Background & education..." value={newFounder.background} onChange={(e) => setNewFounder({ ...newFounder, background: e.target.value })} />
            <div className="flex justify-end">
              <button type="submit" className="btn-primary text-xs"><Plus className="h-4 w-4" /> Add Founder</button>
            </div>
          </form>

          <div className="card-surface overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-slate-100 bg-slate-50 text-slate-500 uppercase">
                <tr>
                  <th className="px-4 py-3">Founder</th>
                  <th className="px-4 py-3">Startup</th>
                  <th className="px-4 py-3">Email Status</th>
                  <th className="px-4 py-3 text-right">Remove</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {founders.map((f) => (
                  <tr key={f.id}>
                    <td className="px-4 py-3 font-semibold text-navy-900">{f.founderName} <span className="font-normal text-slate-500">({f.designation})</span></td>
                    <td className="px-4 py-3">{f.startupName}</td>
                    <td className="px-4 py-3"><VerificationBadge status={f.verificationStatus} /></td>
                    <td className="px-4 py-3 text-right">
                      <button
                        onClick={() => founderApi.remove(f.id).then(() => { showToast('Deleted', 'info'); loadAll(); })}
                        className="text-slate-400 hover:text-rose-600 p-1"
                      >
                        <Trash2 className="h-4 w-4" />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
