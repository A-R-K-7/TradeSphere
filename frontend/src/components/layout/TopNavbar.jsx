import { useState } from 'react';
import { useAuth } from '@/context/AuthContext';
import { Search, Bell, ChevronDown, LogOut, User, Settings, Menu } from 'lucide-react';
import { useNavigate } from 'react-router-dom';

const TopNavbar = ({ connected, onMenuClick }) => {
  const { user, logout } = useAuth();
  const [showDropdown, setShowDropdown] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const navigate = useNavigate();

  return (
    <header
      className="sticky top-0 z-30 flex items-center justify-between h-[72px] px-4 md:px-7 gap-4"
      style={{
        background: 'rgba(5, 5, 5, 0.8)',
        backdropFilter: 'blur(20px)',
        borderBottom: '1px solid rgba(255, 255, 255, 0.06)',
      }}
    >
      {/* Left - Search */}
      <div className="flex items-center gap-3 flex-1 min-w-0">
        <button
          type="button"
          aria-label="Open navigation"
          onClick={onMenuClick}
          className="flex-shrink-0 p-2 rounded-lg text-zinc-400 hover:text-white hover:bg-white/[0.05] transition-all md:hidden"
        >
          <Menu size={20} />
        </button>
        <button
          type="button"
          aria-label="Search stocks and portfolios"
          className="p-2 rounded-lg text-zinc-400 hover:text-white hover:bg-white/[0.05] transition-all sm:hidden"
        >
          <Search size={18} />
        </button>
        <div className="relative hidden max-w-md w-full sm:block">
          <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-zinc-500" />
          <input
            type="text"
            placeholder="Search stocks, portfolios..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="input-glass pl-10 py-2.5 text-sm"
            style={{ maxWidth: '400px' }}
          />
          <kbd className="absolute right-3 top-1/2 -translate-y-1/2 hidden sm:block text-[10px] text-zinc-500 bg-white/5 px-1.5 py-0.5 rounded border border-white/10">
            Ctrl K
          </kbd>
        </div>
      </div>

      {/* Right - Actions */}
      <div className="flex items-center gap-1 sm:gap-2 md:gap-4 flex-shrink-0">
        {/* Market Status */}
        <div className={`hidden sm:flex items-center gap-2 ${connected ? 'gain-chip' : 'neutral-chip'}`}>
          <span className={`status-dot ${connected ? 'status-dot-live' : ''}`}
            style={{ background: connected ? '#10b981' : '#71717a' }} />
          <span>
            {connected ? 'Market Live' : 'Connecting...'}
          </span>
        </div>

        {/* Notifications */}
        <button className="relative p-2 rounded-lg text-zinc-500 hover:text-zinc-300 hover:bg-white/[0.03] transition-all">
          <Bell size={18} />
          <span className="absolute top-1.5 right-1.5 w-2 h-2 bg-sky-400 rounded-full" />
        </button>

        {/* User Dropdown */}
        <div className="relative">
          <button
            onClick={() => setShowDropdown(!showDropdown)}
            className="flex items-center gap-1 sm:gap-2 px-2 sm:px-3 py-1.5 rounded-lg hover:bg-white/[0.03] transition-all"
          >
            <div className="w-8 h-8 rounded-full flex items-center justify-center text-xs font-semibold"
              style={{ background: 'linear-gradient(135deg, rgba(59,130,246,0.85), rgba(167,139,250,0.75))' }}>
              {user?.fullName?.charAt(0) || 'U'}
            </div>
            <span className="text-sm font-medium text-zinc-300 hidden md:block">{user?.fullName || 'User'}</span>
            <ChevronDown size={14} className="hidden text-zinc-500 sm:block" />
          </button>

          {showDropdown && (
            <>
              <div className="fixed inset-0 z-40" onClick={() => setShowDropdown(false)} />
              <div
                className="absolute right-0 top-12 w-56 py-2 rounded-xl z-50"
                style={{
                  background: 'rgba(22, 22, 22, 0.95)',
                  backdropFilter: 'blur(20px)',
                  border: '1px solid rgba(255,255,255,0.08)',
                  boxShadow: '0 20px 60px rgba(0,0,0,0.5)',
                }}
              >
                <div className="px-4 py-3 border-b border-white/5">
                  <p className="text-sm font-medium text-white">{user?.fullName}</p>
                  <p className="text-xs text-zinc-500">{user?.email}</p>
                </div>
                <button onClick={() => { navigate('/settings'); setShowDropdown(false); }}
                  className="flex items-center gap-3 w-full px-4 py-2.5 text-sm text-zinc-400 hover:text-white hover:bg-white/[0.03] transition-all">
                  <User size={16} /> Profile
                </button>
                <button onClick={() => { navigate('/settings'); setShowDropdown(false); }}
                  className="flex items-center gap-3 w-full px-4 py-2.5 text-sm text-zinc-400 hover:text-white hover:bg-white/[0.03] transition-all">
                  <Settings size={16} /> Settings
                </button>
                <div className="border-t border-white/5 mt-1 pt-1">
                  <button onClick={() => { logout(); setShowDropdown(false); }}
                    className="flex items-center gap-3 w-full px-4 py-2.5 text-sm text-zinc-500 hover:text-red-300 hover:bg-zinc-500/5 transition-all">
                    <LogOut size={16} /> Sign out
                  </button>
                </div>
              </div>
            </>
          )}
        </div>
      </div>
    </header>
  );
};

export default TopNavbar;
