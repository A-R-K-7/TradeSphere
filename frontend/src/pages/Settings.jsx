import { useState } from 'react';
import { motion } from 'framer-motion';
import { useAuth } from '@/context/AuthContext';
import GlassCard from '@/components/common/GlassCard';
import { formatCurrency } from '@/utils/formatters';
import { pageTransition } from '@/animations/variants';
import { User, Bell, Shield, AlertTriangle } from 'lucide-react';

const Settings = () => {
  const { user } = useAuth();
  const [notifications, setNotifications] = useState({ priceAlerts: true, tradeConfirmations: true, portfolioUpdates: false, marketNews: true });

  return (
    <motion.div {...pageTransition} className="space-y-8 max-w-4xl">
      <div>
        <h1 className="text-3xl font-bold tracking-tight text-white">Settings</h1>
        <p className="text-sm text-zinc-500 mt-1">Manage your account preferences</p>
      </div>

      {/* Profile */}
      <GlassCard tone="blue">
        <div className="flex items-center gap-3 mb-6">
          <User size={20} className="text-blue-400" />
          <h2 className="text-lg font-semibold text-white">Profile</h2>
        </div>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label className="block text-sm text-zinc-500 mb-2">Full Name</label>
            <input type="text" defaultValue={user?.fullName} className="input-glass text-sm" />
          </div>
          <div>
            <label className="block text-sm text-zinc-500 mb-2">Email</label>
            <input type="email" defaultValue={user?.email} className="input-glass text-sm" disabled style={{ opacity: 0.5 }} />
          </div>
          <div>
            <label className="block text-sm text-zinc-500 mb-2">Account Balance</label>
            <input type="text" value={formatCurrency(user?.balance || 0)} className="input-glass text-sm" disabled style={{ opacity: 0.5 }} />
          </div>
        </div>
        <div className="mt-4 pt-4" style={{ borderTop: '1px solid rgba(255,255,255,0.05)' }}>
          <button className="btn-primary text-sm">Save Changes</button>
        </div>
      </GlassCard>

      {/* Notifications */}
      <GlassCard tone="violet">
        <div className="flex items-center gap-3 mb-6">
          <Bell size={20} className="text-purple-400" />
          <h2 className="text-lg font-semibold text-white">Notifications</h2>
        </div>
        <div className="space-y-4">
          {[
            { key: 'priceAlerts', label: 'Price Alerts', desc: 'Get notified when stocks hit target prices' },
            { key: 'tradeConfirmations', label: 'Trade Confirmations', desc: 'Receive confirmations for executed trades' },
            { key: 'portfolioUpdates', label: 'Portfolio Updates', desc: 'Daily portfolio performance summaries' },
            { key: 'marketNews', label: 'Market News', desc: 'Important market news and events' },
          ].map(({ key, label, desc }) => (
            <div key={key} className="flex items-center justify-between py-2">
              <div>
                <p className="text-sm font-medium text-white">{label}</p>
                <p className="text-xs text-zinc-500">{desc}</p>
              </div>
              <button
                onClick={() => setNotifications({ ...notifications, [key]: !notifications[key] })}
                className={`w-10 h-6 rounded-full transition-all ${notifications[key] ? 'bg-emerald-500' : 'bg-zinc-700'}`}
              >
                <div className={`w-4 h-4 bg-white rounded-full transition-transform mx-1 ${notifications[key] ? 'translate-x-4' : ''}`} />
              </button>
            </div>
          ))}
        </div>
      </GlassCard>

      {/* Security */}
      <GlassCard>
        <div className="flex items-center gap-3 mb-6">
          <Shield size={20} className="text-white" />
          <h2 className="text-lg font-semibold text-white">Security</h2>
        </div>
        <div className="space-y-4">
          <div>
            <label className="block text-sm text-zinc-500 mb-2">Current Password</label>
            <input type="password" placeholder="••••••••" className="input-glass text-sm" />
          </div>
          <div>
            <label className="block text-sm text-zinc-500 mb-2">New Password</label>
            <input type="password" placeholder="••••••••" className="input-glass text-sm" />
          </div>
          <button className="btn-ghost text-sm">Update Password</button>
        </div>
      </GlassCard>

      {/* Danger Zone */}
      <GlassCard tone="red">
        <div className="flex items-center gap-3 mb-4">
          <AlertTriangle size={20} className="text-red-400" />
          <h2 className="text-lg font-semibold text-red-300">Danger Zone</h2>
        </div>
        <p className="text-sm text-zinc-500 mb-4">Once you delete your account, there is no going back.</p>
        <button className="px-4 py-2 rounded-lg text-sm font-medium text-red-400 border border-red-500/20 hover:bg-red-500/10 transition-all">
          Delete Account
        </button>
      </GlassCard>
    </motion.div>
  );
};

export default Settings;
