import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowLeft, Mail, Loader2 } from 'lucide-react';
import Logo from '../components/Logo';
import { authApi } from '../services/api';

export default function ForgotPasswordPage() {
  const [email, setEmail] = useState('');
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const submit = async (event) => {
    event.preventDefault(); setBusy(true); setMessage(''); setError('');
    try {
      const response = await authApi.forgotPassword(email);
      setMessage(response.data?.message || 'If an account exists, a reset link has been sent.');
    } catch (e) {
      setError(e.response?.data?.message || 'Unable to process the request. Please try again.');
    } finally { setBusy(false); }
  };

  return <main className="min-h-screen flex items-center justify-center bg-surface p-6">
    <section className="w-full max-w-md space-y-6">
      <div className="flex justify-center"><Logo /></div>
      <div><h1 className="text-2xl font-bold text-navy-900">Forgot your password?</h1>
        <p className="mt-2 text-sm text-slate-500">Enter the email address linked to your WRAMPATH account. We'll send a reset link if the account exists.</p></div>
      <form onSubmit={submit} className="card-surface p-6 space-y-4">
        {message && <div role="status" className="rounded-xl border border-emerald-200 bg-emerald-50 p-3 text-sm text-emerald-700">{message}</div>}
        {error && <div role="alert" className="rounded-xl border border-rose-200 bg-rose-50 p-3 text-sm text-rose-700">{error}</div>}
        <label className="block text-xs font-semibold uppercase tracking-wide text-slate-600">Email address</label>
        <div className="relative"><Mail className="absolute left-3.5 top-3 h-4 w-4 text-slate-400"/>
          <input className="input-field pl-10" type="email" required value={email} onChange={e=>setEmail(e.target.value)} placeholder="you@example.com"/></div>
        <button className="btn-primary w-full" disabled={busy}>{busy ? <Loader2 className="h-4 w-4 animate-spin"/> : null}{busy ? 'Sending...' : 'Send reset link'}</button>
      </form>
      <Link to="/login" className="flex items-center justify-center gap-2 text-sm font-semibold text-brand-600"><ArrowLeft className="h-4 w-4"/> Back to sign in</Link>
    </section>
  </main>;
}
