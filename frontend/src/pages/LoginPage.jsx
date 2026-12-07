import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ArrowRight, Mail, Lock, Loader2, ShieldCheck, Sparkles, Target } from 'lucide-react';
import Logo from '../components/Logo';
import { authApi } from '../services/api';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function LoginPage() {
  const navigate = useNavigate();
  const { loginSuccess } = useAuth();
  const { showToast } = useToast();

  const [form, setForm] = useState({ email: '', password: '' });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const res = await authApi.login(form);
      loginSuccess(res.data);
      showToast('Welcome back to WRAMPATH!', 'success');
      navigate('/dashboard');
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to sign in. Check your credentials.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="min-h-screen grid lg:grid-cols-2 bg-surface">
      {/* Left Brand Panel */}
      <div className="hidden lg:flex flex-col justify-between bg-gradient-to-br from-navy-900 via-brand-900 to-indigo-900 text-white p-12">
        <div className="flex items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-brand-500 shadow-lg">
            <svg viewBox="0 0 24 24" className="h-5 w-5 text-white" fill="none" stroke="currentColor" strokeWidth="2.3">
              <path d="M4 17L9 7l3.5 6L16 8l4 9" />
              <circle cx="20" cy="7" r="1.8" fill="currentColor" />
            </svg>
          </div>
          <div>
            <div className="text-xl font-extrabold tracking-tight">WRAMPATH</div>
            <div className="text-xs text-brand-200">Your path to the right people.</div>
          </div>
        </div>

        <div className="space-y-8 max-w-md">
          <h1 className="text-4xl font-bold leading-tight">
            Discover Indian startups and craft honest, high-signal cold emails.
          </h1>
          <div className="space-y-4">
            {[
              { icon: Target, title: 'Explainable Founder Matching', desc: 'Weighted scoring across skills, projects, industry, role, and city.' },
              { icon: Sparkles, title: 'Local AI Personalization', desc: 'Powered by Ollama with zero fabricated mutual connections.' },
              { icon: ShieldCheck, title: 'Safe Test-Send Guardrails', desc: 'Practice outreach safely to your own verified inbox only.' },
            ].map((item) => (
              <div key={item.title} className="flex items-start gap-3.5 rounded-2xl bg-white/10 p-4 backdrop-blur-xs border border-white/10">
                <item.icon className="h-5 w-5 text-brand-300 shrink-0 mt-0.5" />
                <div>
                  <div className="text-sm font-semibold">{item.title}</div>
                  <div className="text-xs text-slate-300 mt-0.5">{item.desc}</div>
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className="text-xs text-slate-400">
          Curated Indian Startup Intelligence • Spring Boot + React + MySQL + Ollama
        </div>
      </div>

      {/* Right Auth Form */}
      <div className="flex items-center justify-center p-6 sm:p-12">
        <div className="w-full max-w-md space-y-8">
          <div className="lg:hidden">
            <Logo />
          </div>

          <div>
            <h2 className="text-2xl font-bold text-navy-900">Sign in to WRAMPATH</h2>
            <p className="text-sm text-slate-500 mt-1.5">
              Enter your account credentials to access your outreach workspace.
            </p>
          </div>

          <form onSubmit={handleSubmit} className="card-surface p-6 sm:p-8 space-y-5">
            {error && (
              <div className="rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">
                {error}
              </div>
            )}

            <div>
              <label className="block text-xs font-semibold uppercase tracking-wide text-slate-600 mb-1.5">
                Email Address
              </label>
              <div className="relative">
                <Mail className="h-4 w-4 text-slate-400 absolute left-3.5 top-3" />
                <input
                  type="email"
                  required
                  value={form.email}
                  onChange={(e) => setForm({ ...form, email: e.target.value })}
                  placeholder="you@example.com"
                  className="input-field pl-10"
                />
              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold uppercase tracking-wide text-slate-600 mb-1.5">
                Password
              </label>
              <div className="relative">
                <Lock className="h-4 w-4 text-slate-400 absolute left-3.5 top-3" />
                <input
                  type="password"
                  required
                  value={form.password}
                  onChange={(e) => setForm({ ...form, password: e.target.value })}
                  placeholder="••••••••"
                  className="input-field pl-10"
                />
              </div>
            </div>

            <div className="flex justify-end -mt-2">
              <Link to="/forgot-password" className="text-sm font-semibold text-brand-600 hover:text-brand-700">
                Forgot password?
              </Link>
            </div>

            <button type="submit" disabled={submitting} className="btn-primary w-full">
              {submitting ? <Loader2 className="h-4 w-4 animate-spin" /> : <ArrowRight className="h-4 w-4" />}
              {submitting ? 'Signing in...' : 'Sign In'}
            </button>
          </form>

          <p className="text-center text-sm text-slate-600">
            New to WRAMPATH?{' '}
            <Link to="/register" className="font-semibold text-brand-600 hover:text-brand-700">
              Create an account
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
