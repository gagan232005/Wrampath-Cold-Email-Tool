import React, { useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { ArrowLeft, Lock, Loader2 } from 'lucide-react';
import Logo from '../components/Logo';
import { authApi } from '../services/api';

export default function ResetPasswordPage() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const token = params.get('token') || '';
  const [password, setPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const submit = async (event) => {
    event.preventDefault(); setError(''); setSuccess('');
    if (!token) { setError('Reset token is missing. Request a new reset link.'); return; }
    if (password !== confirm) { setError('Passwords do not match.'); return; }
    if (password.length < 8) { setError('Password must contain at least 8 characters.'); return; }
    setBusy(true);
    try {
      const response = await authApi.resetPassword({ token, password });
      setSuccess(response.data?.message || 'Password reset successfully.');
      setTimeout(() => navigate('/login'), 1400);
    } catch (e) {
      setError(e.response?.data?.message || 'This reset link is invalid or expired. Request a new one.');
    } finally { setBusy(false); }
  };

  return <main className="min-h-screen flex items-center justify-center bg-surface p-6">
    <section className="w-full max-w-md space-y-6">
      <div className="flex justify-center"><Logo/></div>
      <div><h1 className="text-2xl font-bold text-navy-900">Set a new password</h1>
        <p className="mt-2 text-sm text-slate-500">Choose a new password for your WRAMPATH account.</p></div>
      <form onSubmit={submit} className="card-surface p-6 space-y-4">
        {error && <div role="alert" className="rounded-xl border border-rose-200 bg-rose-50 p-3 text-sm text-rose-700">{error}</div>}
        {success && <div role="status" className="rounded-xl border border-emerald-200 bg-emerald-50 p-3 text-sm text-emerald-700">{success}</div>}
        <label className="block text-xs font-semibold uppercase tracking-wide text-slate-600">New password</label>
        <div className="relative"><Lock className="absolute left-3.5 top-3 h-4 w-4 text-slate-400"/>
          <input className="input-field pl-10" type="password" minLength="8" required value={password} onChange={e=>setPassword(e.target.value)} placeholder="At least 8 characters"/></div>
        <label className="block text-xs font-semibold uppercase tracking-wide text-slate-600">Confirm password</label>
        <div className="relative"><Lock className="absolute left-3.5 top-3 h-4 w-4 text-slate-400"/>
          <input className="input-field pl-10" type="password" required value={confirm} onChange={e=>setConfirm(e.target.value)} placeholder="Repeat new password"/></div>
        <button className="btn-primary w-full" disabled={busy}>{busy ? <Loader2 className="h-4 w-4 animate-spin"/> : null}{busy ? 'Updating...' : 'Reset password'}</button>
      </form>
      <Link to="/login" className="flex items-center justify-center gap-2 text-sm font-semibold text-brand-600"><ArrowLeft className="h-4 w-4"/> Back to sign in</Link>
    </section>
  </main>;
}
