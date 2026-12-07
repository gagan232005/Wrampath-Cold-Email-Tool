import React, { useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  LayoutDashboard,
  UserCircle,
  Compass,
  Users,
  Sparkles,
  Send,
  Settings,
  Database,
  LogOut,
  Menu,
  X,
  ShieldCheck,
} from 'lucide-react';
import Logo from '../components/Logo';
import { useAuth } from '../context/AuthContext';

const NAV_ITEMS = [
  { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/profile', label: 'My Profile', icon: UserCircle },
  { to: '/discover', label: 'Discover Startups', icon: Compass },
  { to: '/matches', label: 'Founder Matches', icon: Users },
  { to: '/emails', label: 'Email Generator', icon: Sparkles },
  { to: '/outreach', label: 'Outreach Tracker', icon: Send },
  { to: '/manage', label: 'Dataset Manager', icon: Database },
  { to: '/settings', label: 'Settings', icon: Settings },
];

export default function AppLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [mobileOpen, setMobileOpen] = useState(false);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const SidebarContent = () => (
    <div className="flex h-full flex-col justify-between p-4 bg-white border-r border-slate-200/80">
      <div className="space-y-6">
        <div className="px-2 pt-1 flex items-center justify-between">
          <Logo />
          <button
            className="lg:hidden p-1.5 rounded-lg text-slate-500 hover:bg-slate-100"
            onClick={() => setMobileOpen(false)}
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <nav className="space-y-1">
          {NAV_ITEMS.map((item) => {
            const Icon = item.icon;
            return (
              <NavLink
                key={item.to}
                to={item.to}
                onClick={() => setMobileOpen(false)}
                className={({ isActive }) =>
                  `flex items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-medium transition-all ${
                    isActive
                      ? 'bg-brand-50 text-brand-600 font-semibold shadow-sm'
                      : 'text-slate-600 hover:bg-slate-50 hover:text-navy-900'
                  }`
                }
              >
                <Icon className="h-4.5 w-4.5 shrink-0" />
                <span>{item.label}</span>
              </NavLink>
            );
          })}
        </nav>
      </div>

      <div className="space-y-3 border-t border-slate-100 pt-4">
        <div className="rounded-xl bg-brand-50/70 border border-brand-100 p-3 text-xs text-brand-800 flex items-start gap-2">
          <ShieldCheck className="h-4 w-4 text-brand-500 shrink-0 mt-0.5" />
          <div>
            <div className="font-semibold">Safe Test Mode Active</div>
            <div className="text-[11px] text-brand-700/80 mt-0.5">
              Emails only send to your own verified inbox.
            </div>
          </div>
        </div>

        <div className="flex items-center justify-between px-2">
          <div className="min-w-0">
            <div className="text-sm font-semibold text-navy-900 truncate">{user?.fullName || 'User'}</div>
            <div className="text-xs text-slate-500 truncate">{user?.email}</div>
          </div>
          <button
            onClick={handleLogout}
            title="Sign out"
            className="p-2 rounded-lg text-slate-400 hover:text-rose-600 hover:bg-rose-50 transition-colors"
          >
            <LogOut className="h-4 w-4" />
          </button>
        </div>
      </div>
    </div>
  );

  return (
    <div className="min-h-screen flex bg-surface">
      {/* Desktop Sidebar */}
      <aside className="hidden lg:block w-64 shrink-0 sticky top-0 h-screen">
        {SidebarContent()}
      </aside>

      {/* Mobile Drawer */}
      {mobileOpen && (
        <div className="fixed inset-0 z-50 lg:hidden flex">
          <div className="fixed inset-0 bg-navy-900/40 backdrop-blur-xs" onClick={() => setMobileOpen(false)} />
          <div className="relative w-72 max-w-full h-full z-10">
            {SidebarContent()}
          </div>
        </div>
      )}

      {/* Main Content Area */}
      <div className="flex-1 flex flex-col min-w-0">
        <header className="lg:hidden sticky top-0 z-30 flex items-center justify-between bg-white/95 backdrop-blur border-b border-slate-200 px-4 py-3">
          <Logo />
          <button
            onClick={() => setMobileOpen(true)}
            className="p-2 rounded-xl border border-slate-200 text-navy-800 hover:bg-slate-50"
          >
            <Menu className="h-5 w-5" />
          </button>
        </header>

        <main className="flex-1 p-4 sm:p-6 lg:p-8 max-w-7xl w-full mx-auto">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
