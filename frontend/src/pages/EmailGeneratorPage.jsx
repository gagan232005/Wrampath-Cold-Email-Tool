import React, { useState, useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';
import {
  Sparkles,
  RefreshCw,
  Save,
  Send,
  CheckCircle2,
  Eye,
  ShieldCheck,
  Loader2,
  AlertCircle,
} from 'lucide-react';
import { emailApi, founderApi } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

const TONES = [
  { value: 'PROFESSIONAL', label: 'Professional', desc: 'Polished & crisp' },
  { value: 'FRIENDLY', label: 'Friendly', desc: 'Warm & conversational' },
  { value: 'SHORT_AND_DIRECT', label: 'Short & Direct', desc: 'Punchy & concise' },
];

export default function EmailGeneratorPage() {
  const [searchParams] = useSearchParams();
  const { user } = useAuth();
  const { showToast } = useToast();

  const [founders, setFounders] = useState([]);
  const [drafts, setDrafts] = useState([]);
  const [selectedFounderId, setSelectedFounderId] = useState(searchParams.get('founderId') || '');
  const [tone, setTone] = useState('PROFESSIONAL');
  const [customFocus, setCustomFocus] = useState('');

  const [activeDraft, setActiveDraft] = useState(null);
  const [subject, setSubject] = useState('');
  const [body, setBody] = useState('');
  const [approved, setApproved] = useState(false);

  const [generating, setGenerating] = useState(false);
  const [saving, setSaving] = useState(false);
  const [showPreviewModal, setShowPreviewModal] = useState(false);
  const [showTestSendModal, setShowTestSendModal] = useState(false);
  const [confirmTestSend, setConfirmTestSend] = useState(false);
  const [testSendNotes, setTestSendNotes] = useState('');
  const [sending, setSending] = useState(false);

  useEffect(() => {
    founderApi.list({ page: 0, size: 100 }).then((res) => {
      const list = res.data.content || [];
      setFounders(list);
      if (!selectedFounderId && list.length > 0) {
        setSelectedFounderId(String(list[0].id));
      }
    }).catch(() => {});
    loadDrafts();
  }, []);

  useEffect(() => {
    const fId = searchParams.get('founderId');
    if (fId) setSelectedFounderId(fId);
  }, [searchParams]);

  const loadDrafts = async () => {
    try {
      const res = await emailApi.list();
      setDrafts(res.data || []);
    } catch {}
  };

  const selectDraft = (d) => {
    setActiveDraft(d);
    setSelectedFounderId(String(d.founderId));
    setTone(d.tone);
    setSubject(d.subject);
    setBody(d.body);
    setApproved(d.approved);
  };

  const handleGenerate = async () => {
    if (!selectedFounderId) {
      showToast('Please select a founder first.', 'error');
      return;
    }
    setGenerating(true);
    try {
      const res = await emailApi.generate(selectedFounderId, { tone, customFocus });
      selectDraft(res.data);
      await loadDrafts();
      showToast(
        res.data.generationMode === 'OLLAMA'
          ? `Personalized email generated with Ollama (${res.data.aiModelUsed})`
          : 'Email generated using deterministic fallback template',
        'success'
      );
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to generate email', 'error');
    } finally {
      setGenerating(false);
    }
  };

  const handleRegenerate = async (newTone = tone) => {
    if (!activeDraft) return handleGenerate();
    setTone(newTone);
    setGenerating(true);
    try {
      const res = await emailApi.regenerate(activeDraft.id, { tone: newTone, customFocus });
      selectDraft(res.data);
      await loadDrafts();
      showToast(`Regenerated in ${newTone.replace(/_/g, ' ').toLowerCase()} tone`, 'success');
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to regenerate email', 'error');
    } finally {
      setGenerating(false);
    }
  };

  const handleSaveDraft = async (approveFlag = approved) => {
    if (!activeDraft) return;
    setSaving(true);
    try {
      const res = await emailApi.update(activeDraft.id, {
        subject,
        body,
        tone,
        approved: approveFlag,
      });
      selectDraft(res.data);
      await loadDrafts();
      showToast(approveFlag ? 'Draft saved & approved!' : 'Draft saved!', 'success');
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to save draft', 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleTestSend = async () => {
    if (!activeDraft || !confirmTestSend) return;
    setSending(true);
    try {
      // Ensure latest edits are saved before test-send
      await emailApi.update(activeDraft.id, { subject, body, tone, approved: true });
      const res = await emailApi.testSend(activeDraft.id, {
        recipientEmail: user.email,
        confirmed: true,
        notes: testSendNotes || undefined,
      });
      setShowTestSendModal(false);
      setConfirmTestSend(false);
      if (res.data.status === 'SENT') {
        showToast(`Test email delivered to ${user.email}!`, 'success');
      } else {
        showToast(res.data.errorMessage || 'Test send recorded as FAILED (check SMTP settings).', 'error');
      }
      await loadDrafts();
    } catch (err) {
      showToast(err.response?.data?.message || 'Test-send failed', 'error');
    } finally {
      setSending(false);
    }
  };

  const wordCount = body.trim() ? body.trim().split(/\s+/).length : 0;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-navy-900">AI Cold Email Generator</h1>
        <p className="text-sm text-slate-500 mt-1">
          Generate honest, tailored outreach via local Ollama AI (or deterministic Java fallback) with safe self-test delivery.
        </p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        {/* Left Controls + Draft History */}
        <div className="lg:col-span-4 space-y-5">
          <div className="card-surface p-5 space-y-4">
            <h2 className="text-sm font-bold text-navy-900 uppercase tracking-wide">1. Configure Outreach</h2>

            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Target Founder</label>
              <select
                className="input-field"
                value={selectedFounderId}
                onChange={(e) => setSelectedFounderId(e.target.value)}
              >
                {founders.map((f) => (
                  <option key={f.id} value={f.id}>
                    {f.founderName} — {f.startupName} ({f.startupIndustry})
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Email Tone</label>
              <div className="grid grid-cols-1 gap-2">
                {TONES.map((t) => (
                  <button
                    key={t.value}
                    type="button"
                    onClick={() => {
                      setTone(t.value);
                      if (activeDraft) handleRegenerate(t.value);
                    }}
                    className={`text-left rounded-xl border px-3.5 py-2.5 transition-all ${
                      tone === t.value
                        ? 'border-brand-500 bg-brand-50/80 text-brand-900'
                        : 'border-slate-200 hover:bg-slate-50'
                    }`}
                  >
                    <div className="text-xs font-bold">{t.label}</div>
                    <div className="text-[11px] text-slate-500">{t.desc}</div>
                  </button>
                ))}
              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1.5">Optional Focus Note</label>
              <input
                className="input-field"
                placeholder="e.g., Interested in backend internship"
                value={customFocus}
                onChange={(e) => setCustomFocus(e.target.value)}
              />
            </div>

            <button onClick={handleGenerate} disabled={generating} className="btn-primary w-full">
              {generating ? <Loader2 className="h-4 w-4 animate-spin" /> : <Sparkles className="h-4 w-4" />}
              {generating ? 'Generating...' : 'Generate Personalized Email'}
            </button>
          </div>

          {/* Saved Drafts List */}
          <div className="card-surface p-5 space-y-3">
            <h2 className="text-sm font-bold text-navy-900 uppercase tracking-wide">Saved Drafts ({drafts.length})</h2>
            {drafts.length === 0 ? (
              <p className="text-xs text-slate-500">No drafts generated yet.</p>
            ) : (
              <div className="space-y-2 max-h-72 overflow-y-auto pr-1">
                {drafts.map((d) => (
                  <button
                    key={d.id}
                    onClick={() => selectDraft(d)}
                    className={`w-full text-left rounded-xl border p-3 transition-all ${
                      activeDraft?.id === d.id
                        ? 'border-brand-500 bg-brand-50/50'
                        : 'border-slate-200 hover:bg-slate-50'
                    }`}
                  >
                    <div className="flex items-center justify-between gap-2">
                      <span className="text-xs font-bold text-navy-900 truncate">{d.founderName}</span>
                      {d.approved && <CheckCircle2 className="h-3.5 w-3.5 text-emerald-600 shrink-0" />}
                    </div>
                    <div className="text-[11px] text-slate-500 truncate">{d.startupName} • {d.tone}</div>
                  </button>
                ))}
              </div>
            )}
          </div>
        </div>

        {/* Right Editor & Safe Test-Send */}
        <div className="lg:col-span-8">
          <div className="card-surface p-6 space-y-5">
            {!activeDraft ? (
              <div className="py-16 text-center space-y-3">
                <div className="h-12 w-12 rounded-2xl bg-brand-50 text-brand-500 flex items-center justify-center mx-auto">
                  <Sparkles className="h-6 w-6" />
                </div>
                <h3 className="text-base font-semibold text-navy-900">Ready to draft a cold email</h3>
                <p className="text-sm text-slate-500 max-w-md mx-auto">
                  Choose a founder on the left and click "Generate Personalized Email", or select an existing draft.
                </p>
              </div>
            ) : (
              <>
                <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-100 pb-4">
                  <div>
                    <div className="text-sm font-bold text-navy-900">
                      To: {activeDraft.founderName} ({activeDraft.startupName})
                    </div>
                    <div className="text-xs text-slate-500 flex items-center gap-2 mt-0.5">
                      <span>Mode: {activeDraft.generationMode}</span>
                      <span>•</span>
                      <span>Model: {activeDraft.aiModelUsed}</span>
                      <span>•</span>
                      <span className={wordCount >= 80 && wordCount <= 150 ? 'text-emerald-600 font-semibold' : 'text-amber-600 font-semibold'}>
                        {wordCount} words {wordCount >= 80 && wordCount <= 150 ? '(Target 80–150)' : ''}
                      </span>
                    </div>
                  </div>
                  <div className="flex items-center gap-2">
                    <button onClick={() => handleRegenerate(tone)} disabled={generating} className="btn-secondary py-2 text-xs">
                      <RefreshCw className={`h-3.5 w-3.5 ${generating ? 'animate-spin' : ''}`} /> Regenerate
                    </button>
                    <button onClick={() => setShowPreviewModal(true)} className="btn-secondary py-2 text-xs">
                      <Eye className="h-3.5 w-3.5" /> Preview
                    </button>
                  </div>
                </div>

                <div>
                  <label className="block text-xs font-semibold text-slate-600 mb-1.5">Subject Line</label>
                  <input
                    className="input-field font-medium"
                    value={subject}
                    onChange={(e) => setSubject(e.target.value)}
                  />
                </div>

                <div>
                  <label className="block text-xs font-semibold text-slate-600 mb-1.5">Email Body</label>
                  <textarea
                    rows={11}
                    className="input-field leading-relaxed"
                    value={body}
                    onChange={(e) => setBody(e.target.value)}
                  />
                </div>

                <div className="rounded-xl bg-brand-50/70 border border-brand-100 p-3.5 text-xs text-brand-900 flex items-start gap-2.5">
                  <ShieldCheck className="h-4 w-4 text-brand-600 shrink-0 mt-0.5" />
                  <div>
                    <span className="font-semibold">Assignment Safety Enforcement:</span> Sending to real founders is disabled. "Test Send" strictly delivers to your own authenticated inbox (<span className="font-semibold">{user?.email}</span>).
                  </div>
                </div>

                <div className="flex flex-wrap items-center justify-between gap-3 pt-2">
                  <div className="flex items-center gap-2.5">
                    <button onClick={() => handleSaveDraft(false)} disabled={saving} className="btn-secondary">
                      <Save className="h-4 w-4" /> Save Draft
                    </button>
                    <button onClick={() => handleSaveDraft(true)} disabled={saving} className="btn-secondary text-emerald-700 border-emerald-200 hover:bg-emerald-50">
                      <CheckCircle2 className="h-4 w-4" /> {approved ? 'Approved' : 'Approve Email'}
                    </button>
                  </div>

                  <button onClick={() => setShowTestSendModal(true)} className="btn-primary">
                    <Send className="h-4 w-4" /> Review & Test Send to Myself
                  </button>
                </div>
              </>
            )}
          </div>
        </div>
      </div>

      {/* Preview Modal */}
      {showPreviewModal && activeDraft && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-navy-900/50 backdrop-blur-xs p-4">
          <div className="bg-white rounded-2xl max-w-xl w-full p-6 space-y-4 shadow-2xl">
            <h3 className="text-lg font-bold text-navy-900">Email Preview</h3>
            <div className="rounded-xl border border-slate-200 bg-slate-50 p-4 space-y-2 text-xs">
              <div><span className="font-semibold text-slate-500">From:</span> {user?.fullName} &lt;{user?.email}&gt;</div>
              <div><span className="font-semibold text-slate-500">Intended Founder:</span> {activeDraft.founderName} ({activeDraft.startupName})</div>
              <div><span className="font-semibold text-slate-500">Test Delivery Target:</span> {user?.email}</div>
              <div><span className="font-semibold text-slate-500">Subject:</span> <span className="font-bold text-navy-900">{subject}</span></div>
            </div>
            <div className="rounded-xl border border-slate-200 p-4 text-sm text-navy-900 whitespace-pre-wrap leading-relaxed bg-white">
              {body}
            </div>
            <div className="flex justify-end">
              <button onClick={() => setShowPreviewModal(false)} className="btn-primary">Close Preview</button>
            </div>
          </div>
        </div>
      )}

      {/* Safe Test-Send Confirmation Modal */}
      {showTestSendModal && activeDraft && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-navy-900/50 backdrop-blur-xs p-4">
          <div className="bg-white rounded-2xl max-w-lg w-full p-6 space-y-4 shadow-2xl">
            <h3 className="text-lg font-bold text-navy-900">Confirm Safe Test Email</h3>
            <div className="rounded-xl bg-amber-50 border border-amber-200 p-3.5 text-xs text-amber-900 flex items-start gap-2">
              <AlertCircle className="h-4 w-4 text-amber-600 shrink-0 mt-0.5" />
              <span>
                This will ONLY send a test email to your own verified email address: <strong>{user?.email}</strong>. No email will be sent to {activeDraft.founderName}.
              </span>
            </div>

            <div className="text-xs space-y-1.5 text-slate-600 bg-slate-50 rounded-xl p-3.5">
              <div><strong>Recipient (Locked):</strong> {user?.email}</div>
              <div><strong>Subject:</strong> [WRAMPATH TEST] {subject}</div>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-600 mb-1">Outreach Tracker Notes (optional)</label>
              <input
                className="input-field"
                placeholder="e.g., Reviewed tone and skills alignment"
                value={testSendNotes}
                onChange={(e) => setTestSendNotes(e.target.value)}
              />
            </div>

            <label className="flex items-start gap-2.5 text-xs text-slate-700 cursor-pointer">
              <input
                type="checkbox"
                className="mt-0.5 rounded border-slate-300 text-brand-600"
                checked={confirmTestSend}
                onChange={(e) => setConfirmTestSend(e.target.checked)}
              />
              <span>I confirm this is a safe self-test email to my own address ({user?.email}).</span>
            </label>

            <div className="flex justify-end gap-2.5 pt-2">
              <button onClick={() => setShowTestSendModal(false)} className="btn-secondary">Cancel</button>
              <button onClick={handleTestSend} disabled={!confirmTestSend || sending} className="btn-primary">
                {sending ? <Loader2 className="h-4 w-4 animate-spin" /> : <Send className="h-4 w-4" />}
                {sending ? 'Sending...' : 'Send Test Email'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
