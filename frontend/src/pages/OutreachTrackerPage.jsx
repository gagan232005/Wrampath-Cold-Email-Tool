import React, { useState, useEffect } from 'react';
import { Search, Calendar, Send, CheckCircle2, Clock, Edit3 } from 'lucide-react';
import { outreachApi } from '../services/api';
import { OutreachStatusBadge } from '../components/StatusBadge';
import { TableSkeleton } from '../components/Skeleton';
import EmptyState from '../components/EmptyState';
import { useToast } from '../context/ToastContext';

const STATUSES = ['ALL', 'DRAFT', 'APPROVED', 'SENT', 'FAILED', 'REPLIED', 'FOLLOW_UP_REQUIRED'];

export default function OutreachTrackerPage() {
  const { showToast } = useToast();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [q, setQ] = useState('');
  const [editingItem, setEditingItem] = useState(null);
  const [editForm, setEditForm] = useState({ status: 'DRAFT', notes: '', followUpDate: '' });

  useEffect(() => {
    loadOutreach();
  }, [statusFilter, q]);

  const loadOutreach = async () => {
    setLoading(true);
    try {
      const params = {};
      if (statusFilter !== 'ALL') params.status = statusFilter;
      if (q.trim()) params.q = q.trim();
      const res = await outreachApi.list(params);
      setItems(res.data || []);
    } catch {
      showToast('Failed to load outreach records', 'error');
    } finally {
      setLoading(false);
    }
  };

  const openEdit = (item) => {
    setEditingItem(item);
    setEditForm({
      status: item.status,
      notes: item.notes || '',
      followUpDate: item.followUpDate || '',
    });
  };

  const saveStatus = async (e) => {
    e.preventDefault();
    try {
      await outreachApi.updateStatus(editingItem.id, {
        status: editForm.status,
        notes: editForm.notes,
        followUpDate: editForm.followUpDate || null,
      });
      setEditingItem(null);
      showToast('Outreach status updated!', 'success');
      loadOutreach();
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to update status', 'error');
    }
  };

  const followUpsDue = items.filter((i) => i.followUpDate || i.status === 'FOLLOW_UP_REQUIRED');

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-navy-900">Outreach Tracker</h1>
        <p className="text-sm text-slate-500 mt-1">
          Track test-sends, drafts, notes, and manual follow-up reminders. Replies and statuses are recorded explicitly by you.
        </p>
      </div>

      {/* Follow-up Reminders Banner */}
      {followUpsDue.length > 0 && (
        <div className="rounded-2xl border border-amber-200 bg-amber-50/70 p-4 flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-2.5 text-sm text-amber-900">
            <Clock className="h-5 w-5 text-amber-600" />
            <span>
              <strong>{followUpsDue.length}</strong> outreach record(s) have follow-up dates or require follow-up.
            </span>
          </div>
          <button onClick={() => setStatusFilter('FOLLOW_UP_REQUIRED')} className="text-xs font-semibold text-amber-800 underline">
            Filter Follow-ups
          </button>
        </div>
      )}

      {/* Filters & Search */}
      <div className="card-surface p-4 space-y-4">
        <div className="flex flex-wrap gap-2">
          {STATUSES.map((st) => (
            <button
              key={st}
              onClick={() => setStatusFilter(st)}
              className={`rounded-xl px-3 py-1.5 text-xs font-semibold transition-all ${
                statusFilter === st
                  ? 'bg-brand-500 text-white shadow-sm'
                  : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
              }`}
            >
              {st.replace(/_/g, ' ')}
            </button>
          ))}
        </div>

        <div className="relative max-w-md">
          <Search className="h-4 w-4 text-slate-400 absolute left-3.5 top-3" />
          <input
            className="input-field pl-10"
            placeholder="Search by founder, startup, or subject..."
            value={q}
            onChange={(e) => setQ(e.target.value)}
          />
        </div>
      </div>

      {/* Outreach Table */}
      {loading ? (
        <TableSkeleton rows={5} />
      ) : items.length === 0 ? (
        <EmptyState
          icon={Send}
          title="No outreach activity recorded yet"
          description="Generate an email draft and click 'Review & Test Send to Myself' to log your first outreach record."
        />
      ) : (
        <div className="card-surface overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-100 bg-slate-50/70 text-xs uppercase text-slate-500">
              <tr>
                <th className="px-5 py-3.5">Founder & Startup</th>
                <th className="px-5 py-3.5">Subject & Recipient</th>
                <th className="px-5 py-3.5">Status</th>
                <th className="px-5 py-3.5">Follow-Up</th>
                <th className="px-5 py-3.5">Date</th>
                <th className="px-5 py-3.5 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {items.map((item) => (
                <tr key={item.id} className="hover:bg-slate-50/60">
                  <td className="px-5 py-4">
                    <div className="font-semibold text-navy-900">{item.founderName}</div>
                    <div className="text-xs text-slate-500">{item.startupName}</div>
                  </td>
                  <td className="px-5 py-4 max-w-xs">
                    <div className="font-medium text-navy-900 truncate">{item.subject}</div>
                    <div className="text-xs text-slate-500 truncate">To: {item.recipientEmail} (Test Mode)</div>
                    {item.errorMessage && (
                      <div className="text-[11px] text-rose-600 mt-0.5">{item.errorMessage}</div>
                    )}
                    {item.notes && (
                      <div className="text-[11px] text-slate-500 mt-0.5">Note: {item.notes}</div>
                    )}
                  </td>
                  <td className="px-5 py-4">
                    <OutreachStatusBadge status={item.status} />
                  </td>
                  <td className="px-5 py-4 text-xs text-slate-600">
                    {item.followUpDate ? (
                      <span className="inline-flex items-center gap-1"><Calendar className="h-3.5 w-3.5 text-brand-500" /> {item.followUpDate}</span>
                    ) : '—'}
                  </td>
                  <td className="px-5 py-4 text-xs text-slate-500">
                    {(item.sentAt || item.createdAt || '').slice(0, 10)}
                  </td>
                  <td className="px-5 py-4 text-right">
                    <button onClick={() => openEdit(item)} className="btn-secondary py-1.5 px-3 text-xs">
                      <Edit3 className="h-3.5 w-3.5" /> Update
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Manual Status Update Modal */}
      {editingItem && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-navy-900/50 backdrop-blur-xs p-4">
          <form onSubmit={saveStatus} className="bg-white rounded-2xl max-w-md w-full p-6 space-y-4 shadow-2xl">
            <h3 className="text-lg font-bold text-navy-900">
              Update Outreach — {editingItem.founderName}
            </h3>
            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Status</label>
              <select
                className="input-field"
                value={editForm.status}
                onChange={(e) => setEditForm({ ...editForm, status: e.target.value })}
              >
                {STATUSES.filter((s) => s !== 'ALL').map((s) => (
                  <option key={s} value={s}>{s.replace(/_/g, ' ')}</option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Follow-up Date</label>
              <input
                type="date"
                className="input-field"
                value={editForm.followUpDate}
                onChange={(e) => setEditForm({ ...editForm, followUpDate: e.target.value })}
              />
            </div>
            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Notes</label>
              <textarea
                rows={3}
                className="input-field"
                value={editForm.notes}
                onChange={(e) => setEditForm({ ...editForm, notes: e.target.value })}
              />
            </div>
            <div className="flex justify-end gap-2.5 pt-2">
              <button type="button" onClick={() => setEditingItem(null)} className="btn-secondary">Cancel</button>
              <button type="submit" className="btn-primary"><CheckCircle2 className="h-4 w-4" /> Save Changes</button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
