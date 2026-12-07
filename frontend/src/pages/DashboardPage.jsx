import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import {
  UserCircle,
  Building2,
  Users,
  Sparkles,
  Mail,
  Send,
  Clock,
  MessageSquare,
  ArrowRight,
  CheckCircle2,
  AlertCircle,
} from 'lucide-react';
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  PieChart,
  Pie,
  Cell,
  AreaChart,
  Area,
  CartesianGrid,
} from 'recharts';
import { dashboardApi } from '../services/api';
import { MatchScoreBadge, OutreachStatusBadge } from '../components/StatusBadge';

const CHART_COLORS = ['#7655E8', '#4F46E5', '#10B981', '#F59E0B', '#0EA5E9', '#EC4899', '#8B5CF6', '#64748B'];

export default function DashboardPage() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    dashboardApi
      .stats()
      .then((res) => setStats(res.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  if (loading || !stats) {
    return (
      <div className="space-y-6 animate-pulse">
        <div className="h-10 w-64 rounded-xl bg-slate-200" />
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
          {Array.from({ length: 8 }).map((_, i) => (
            <div key={i} className="h-28 rounded-2xl bg-white border border-slate-200" />
          ))}
        </div>
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div className="h-72 rounded-2xl bg-white border border-slate-200" />
          <div className="h-72 rounded-2xl bg-white border border-slate-200" />
        </div>
      </div>
    );
  }

  const kpis = [
    { label: 'Profile Completion', value: `${stats.profileCompletionPct}%`, icon: UserCircle, color: 'text-brand-600 bg-brand-50', to: '/profile' },
    { label: 'Total Startups', value: stats.totalStartups, icon: Building2, color: 'text-indigo-600 bg-indigo-50', to: '/discover' },
    { label: 'Recommended Founders', value: stats.recommendedFounders, icon: Users, color: 'text-emerald-600 bg-emerald-50', to: '/matches' },
    { label: 'Average Match Score', value: `${stats.averageMatchScore}%`, icon: Sparkles, color: 'text-brand-600 bg-brand-50', to: '/matches' },
    { label: 'Emails Generated', value: stats.emailsGenerated, icon: Mail, color: 'text-sky-600 bg-sky-50', to: '/emails' },
    { label: 'Test Emails Sent', value: stats.emailsSent, icon: Send, color: 'text-emerald-600 bg-emerald-50', to: '/outreach' },
    { label: 'Pending Approvals', value: stats.pendingApprovals, icon: Clock, color: 'text-amber-600 bg-amber-50', to: '/emails' },
    { label: 'Replies Recorded', value: stats.repliesRecorded, icon: MessageSquare, color: 'text-brand-600 bg-brand-50', to: '/outreach' },
  ];

  return (
    <div className="space-y-6">
      {/* Top Header + Quick Actions */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-navy-900">Outreach Command Center</h1>
          <p className="text-sm text-slate-500 mt-1">
            Live analytics across your profile, curated Indian startup database, matches, and safe test outreach.
          </p>
        </div>

        <div className="flex flex-wrap gap-2.5">
          <Link to="/profile" className="btn-secondary text-xs">Complete Profile</Link>
          <Link to="/discover" className="btn-secondary text-xs">Discover Startups</Link>
          <Link to="/emails" className="btn-primary text-xs">
            <Sparkles className="h-3.5 w-3.5" /> Generate Cold Email
          </Link>
        </div>
      </div>

      {/* System Readiness Strip */}
      <div className="flex flex-wrap gap-3 text-xs">
        <div className={`inline-flex items-center gap-1.5 rounded-full border px-3 py-1 font-medium ${stats.ollamaAvailable ? 'bg-emerald-50 border-emerald-200 text-emerald-700' : 'bg-amber-50 border-amber-200 text-amber-800'}`}>
          {stats.ollamaAvailable ? <CheckCircle2 className="h-3.5 w-3.5" /> : <AlertCircle className="h-3.5 w-3.5" />}
          {stats.ollamaAvailable ? 'Ollama Local AI: Connected' : 'Ollama Offline: Using Rule-Based Fallback'}
        </div>
        <div className={`inline-flex items-center gap-1.5 rounded-full border px-3 py-1 font-medium ${stats.smtpConfigured ? 'bg-emerald-50 border-emerald-200 text-emerald-700' : 'bg-slate-100 border-slate-200 text-slate-700'}`}>
          {stats.smtpConfigured ? <CheckCircle2 className="h-3.5 w-3.5" /> : <AlertCircle className="h-3.5 w-3.5" />}
          {stats.smtpConfigured ? 'Gmail SMTP: Configured' : 'SMTP Not Set: Draft & Preview Active'}
        </div>
      </div>

      {/* 8 KPI Cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        {kpis.map((k) => {
          const Icon = k.icon;
          return (
            <Link key={k.label} to={k.to} className="card-interactive p-4 sm:p-5 flex items-center justify-between gap-3">
              <div>
                <div className="text-xs font-medium text-slate-500">{k.label}</div>
                <div className="text-2xl font-bold text-navy-900 mt-1">{k.value}</div>
              </div>
              <div className={`h-10 w-10 rounded-xl flex items-center justify-center shrink-0 ${k.color}`}>
                <Icon className="h-5 w-5" />
              </div>
            </Link>
          );
        })}
      </div>

      {/* 4 Recharts Analytics Cards */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* 1. Startup Industry Distribution */}
        <div className="card-surface p-5">
          <h3 className="text-sm font-bold text-navy-900 mb-4">Startup Industry Distribution</h3>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={stats.startupIndustryDistribution}>
                <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
                <XAxis dataKey="industry" tick={{ fontSize: 11 }} interval={0} angle={-20} textAnchor="end" height={55} />
                <YAxis allowDecimals={false} tick={{ fontSize: 11 }} />
                <Tooltip />
                <Bar dataKey="count" fill="#7655E8" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* 2. Matching Score Distribution */}
        <div className="card-surface p-5">
          <h3 className="text-sm font-bold text-navy-900 mb-4">Founder Match Score Distribution</h3>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={stats.matchingScoreDistribution}>
                <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
                <XAxis dataKey="range" tick={{ fontSize: 12 }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 12 }} />
                <Tooltip />
                <Bar dataKey="count" fill="#4F46E5" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* 3. Outreach Activity */}
        <div className="card-surface p-5">
          <h3 className="text-sm font-bold text-navy-900 mb-4">Outreach Activity Over Time</h3>
          {stats.outreachActivityChart?.length > 0 ? (
            <div className="h-64">
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={stats.outreachActivityChart}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
                  <XAxis dataKey="date" tick={{ fontSize: 11 }} />
                  <YAxis allowDecimals={false} tick={{ fontSize: 11 }} />
                  <Tooltip />
                  <Area type="monotone" dataKey="total" stroke="#7655E8" fill="#EBE6FF" name="Total Logged" />
                  <Area type="monotone" dataKey="sent" stroke="#10B981" fill="#D1FAE5" name="Sent / Replied" />
                </AreaChart>
              </ResponsiveContainer>
            </div>
          ) : (
            <div className="h-64 flex items-center justify-center text-xs text-slate-400">
              No outreach activity logged yet. Generate and test-send an email to see activity trends.
            </div>
          )}
        </div>

        {/* 4. Email Status Distribution */}
        <div className="card-surface p-5">
          <h3 className="text-sm font-bold text-navy-900 mb-4">Email Status Distribution</h3>
          {stats.emailStatusDistribution?.length > 0 ? (
            <div className="h-64">
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={stats.emailStatusDistribution}
                    dataKey="count"
                    nameKey="status"
                    cx="50%"
                    cy="50%"
                    outerRadius={85}
                    label={({ status, count }) => `${status}: ${count}`}
                  >
                    {stats.emailStatusDistribution.map((_, idx) => (
                      <Cell key={idx} fill={CHART_COLORS[idx % CHART_COLORS.length]} />
                    ))}
                  </Pie>
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            </div>
          ) : (
            <div className="h-64 flex items-center justify-center text-xs text-slate-400">
              No outreach statuses recorded yet.
            </div>
          )}
        </div>
      </div>

      {/* Recommended Startups/Founders & Recent Activity */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="card-surface p-5 space-y-4">
          <div className="flex items-center justify-between">
            <h3 className="text-sm font-bold text-navy-900">Top Recommended Founders & Startups</h3>
            <Link to="/matches" className="text-xs font-semibold text-brand-600 inline-flex items-center gap-1">
              View All <ArrowRight className="h-3.5 w-3.5" />
            </Link>
          </div>
          <div className="space-y-3">
            {(stats.topMatches || []).map((m) => (
              <Link
                key={m.founderId}
                to={`/founders/${m.founderId}`}
                className="flex items-center justify-between rounded-xl border border-slate-100 p-3 hover:border-brand-200 hover:bg-brand-50/30 transition-all"
              >
                <div className="min-w-0">
                  <div className="text-sm font-semibold text-navy-900 truncate">{m.founderName}</div>
                  <div className="text-xs text-slate-500 truncate">
                    {m.designation} at {m.startupName} • {m.startupLocation}
                  </div>
                </div>
                <MatchScoreBadge score={m.totalScore} />
              </Link>
            ))}
          </div>
        </div>

        <div className="card-surface p-5 space-y-4">
          <div className="flex items-center justify-between">
            <h3 className="text-sm font-bold text-navy-900">Recent Outreach Activity</h3>
            <Link to="/outreach" className="text-xs font-semibold text-brand-600 inline-flex items-center gap-1">
              Open Tracker <ArrowRight className="h-3.5 w-3.5" />
            </Link>
          </div>
          {stats.recentActivity?.length > 0 ? (
            <div className="space-y-3">
              {stats.recentActivity.map((o) => (
                <div key={o.id} className="flex items-center justify-between rounded-xl border border-slate-100 p-3">
                  <div className="min-w-0">
                    <div className="text-sm font-semibold text-navy-900 truncate">{o.founderName} ({o.startupName})</div>
                    <div className="text-xs text-slate-500 truncate">{o.subject}</div>
                  </div>
                  <OutreachStatusBadge status={o.status} />
                </div>
              ))}
            </div>
          ) : (
            <div className="py-10 text-center text-xs text-slate-400">
              No outreach history yet. Generate a cold email to start tracking!
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
