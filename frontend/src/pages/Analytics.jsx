import { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import { analyticsService } from '@/services/dataService';
import GlassCard from '@/components/common/GlassCard';
import { formatCurrency, formatNumber, formatPercent } from '@/utils/formatters';
import { pageTransition } from '@/animations/variants';
import { Target, Activity, Award, AlertTriangle } from 'lucide-react';
import {
  AreaChart, Area, BarChart, Bar, Line,
  XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Cell
} from 'recharts';

const ChartTooltip = ({ active, payload, label }) => {
  if (!active || !payload?.length) return null;
  return (
    <div className="rounded-xl px-4 py-3" style={{ background: 'rgba(22, 22, 22, 0.95)', backdropFilter: 'blur(20px)', border: '1px solid rgba(255,255,255,0.1)', boxShadow: '0 8px 32px rgba(0,0,0,0.5)' }}>
      <p className="text-xs text-zinc-500 mb-1">{label}</p>
      {payload.map((entry, i) => (
        <p key={i} className="text-sm font-medium" style={{ color: entry.color }}>{entry.name}: {typeof entry.value === 'number' && Math.abs(entry.value) > 100 ? formatCurrency(entry.value) : formatNumber(entry.value)}</p>
      ))}
    </div>
  );
};

const Analytics = () => {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const loadAnalytics = async () => {
      try {
        const res = await analyticsService.getAnalytics();
        setData(res.data.data);
      } catch (e) { console.error(e); } finally { setLoading(false); }
    };

    loadAnalytics();
  }, []);

  if (loading) return <div className="space-y-6">{[...Array(4)].map((_, i) => <div key={i} className="glass-card"><div className="skeleton h-48 w-full" /></div>)}</div>;

  return (
    <motion.div {...pageTransition} className="space-y-8">
      <div>
        <h1 className="text-3xl font-bold tracking-tight text-white">Analytics</h1>
        <p className="text-sm text-zinc-500 mt-1">Deep-dive into your portfolio performance</p>
      </div>

      {/* Metrics Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-5">
        {[
          { label: 'Sharpe Ratio', value: data?.sharpeRatio || 0, icon: Award, tone: 'blue', color: '#60a5fa', format: 'number' },
          { label: 'Win Rate', value: data?.winRate || 0, icon: Target, tone: 'emerald', color: '#34d399', format: 'percent' },
          { label: 'Total Trades', value: data?.totalTrades || 0, icon: Activity, tone: 'violet', color: '#a78bfa', format: 'integer' },
          { label: 'Max Drawdown', value: data?.maxDrawdown || 0, icon: AlertTriangle, tone: 'red', color: '#f87171', format: 'percent' },
        ].map((m) => (
          <GlassCard key={m.label} tone={m.tone}>
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-xl flex items-center justify-center" style={{ background: `${m.color}18` }}>
                <m.icon size={20} style={{ color: m.color }} />
              </div>
              <div>
                <p className="text-xs text-zinc-500 uppercase tracking-wider">{m.label}</p>
                <p className="text-xl font-bold text-white">
                  {m.format === 'percent' ? `${parseFloat(m.value).toFixed(2)}%` : m.format === 'integer' ? m.value : parseFloat(m.value).toFixed(2)}
                </p>
              </div>
            </div>
          </GlassCard>
        ))}
      </div>

      {/* Portfolio Growth */}
      <GlassCard tone="blue">
        <h2 className="text-lg font-semibold text-white mb-1">Portfolio Growth</h2>
        <p className="text-xs text-zinc-500 mb-6">Portfolio vs Benchmark (90 days)</p>
        <ResponsiveContainer width="100%" height={300}>
          <AreaChart data={data?.portfolioGrowth || []}>
            <defs>
              <linearGradient id="growthGrad" x1="0" y1="0" x2="0" y2="1">
                <stop offset="0%" stopColor="#3b82f6" stopOpacity={0.2} />
                <stop offset="100%" stopColor="#3b82f6" stopOpacity={0} />
              </linearGradient>
            </defs>
            <CartesianGrid strokeDasharray="3 3" stroke="rgba(255,255,255,0.04)" />
            <XAxis dataKey="date" tick={{ fill: '#52525b', fontSize: 10 }} tickLine={false} axisLine={{ stroke: 'rgba(255,255,255,0.06)' }}
              tickFormatter={v => { const d = new Date(v); return `${d.getMonth()+1}/${d.getDate()}`; }} />
            <YAxis tick={{ fill: '#52525b', fontSize: 10 }} tickLine={false} axisLine={false} tickFormatter={v => `$${(v/1000).toFixed(0)}K`} width={55} />
            <Tooltip content={<ChartTooltip />} />
            <Area type="monotone" dataKey="value" name="Portfolio" stroke="#3b82f6" strokeWidth={2} fill="url(#growthGrad)" dot={false} />
            <Line type="monotone" dataKey="benchmark" name="Benchmark" stroke="#8b5cf6" strokeWidth={1.5} strokeDasharray="4 4" dot={false} />
          </AreaChart>
        </ResponsiveContainer>
      </GlassCard>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Daily Returns */}
        <GlassCard tone="emerald">
          <h2 className="text-lg font-semibold text-white mb-1">Daily Returns</h2>
          <p className="text-xs text-zinc-500 mb-6">30-day return distribution</p>
          <ResponsiveContainer width="100%" height={250}>
            <BarChart data={data?.dailyReturns || []}>
              <CartesianGrid strokeDasharray="3 3" stroke="rgba(255,255,255,0.04)" />
              <XAxis dataKey="date" tick={{ fill: '#52525b', fontSize: 9 }} tickLine={false} axisLine={{ stroke: 'rgba(255,255,255,0.06)' }}
                tickFormatter={v => { const d = new Date(v); return `${d.getDate()}`; }} />
              <YAxis tick={{ fill: '#52525b', fontSize: 10 }} tickLine={false} axisLine={false} tickFormatter={v => `${v}%`} width={40} />
              <Tooltip content={<ChartTooltip />} />
              <Bar dataKey="returnPercent" name="Return %" radius={[3, 3, 0, 0]}>
                {(data?.dailyReturns || []).map((entry, i) => (
                  <Cell key={i} fill={parseFloat(entry.returnPercent) >= 0 ? '#10b981' : '#ef4444'} opacity={0.8} />
                ))}
              </Bar>
            </BarChart>
          </ResponsiveContainer>
        </GlassCard>

        {/* Trading Frequency */}
        <GlassCard tone="violet">
          <h2 className="text-lg font-semibold text-white mb-1">Trading Activity</h2>
          <p className="text-xs text-zinc-500 mb-6">Buy/sell frequency (30 days)</p>
          <ResponsiveContainer width="100%" height={250}>
            <BarChart data={data?.tradeFrequency || []}>
              <CartesianGrid strokeDasharray="3 3" stroke="rgba(255,255,255,0.04)" />
              <XAxis dataKey="date" tick={{ fill: '#52525b', fontSize: 9 }} tickLine={false} axisLine={{ stroke: 'rgba(255,255,255,0.06)' }}
                tickFormatter={v => { const d = new Date(v); return `${d.getDate()}`; }} />
              <YAxis tick={{ fill: '#52525b', fontSize: 10 }} tickLine={false} axisLine={false} width={30} />
              <Tooltip content={<ChartTooltip />} />
              <Bar dataKey="buyCount" name="Buy" fill="#10b981" opacity={0.8} radius={[2, 2, 0, 0]} stackId="trades" />
              <Bar dataKey="sellCount" name="Sell" fill="#ef4444" opacity={0.8} radius={[2, 2, 0, 0]} stackId="trades" />
            </BarChart>
          </ResponsiveContainer>
        </GlassCard>
      </div>

      {/* Sector Performance */}
      {data?.sectorPerformance && Object.keys(data.sectorPerformance).length > 0 && (
        <GlassCard>
          <h2 className="text-lg font-semibold text-white mb-4">Sector Performance</h2>
          <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
            {Object.entries(data.sectorPerformance).map(([sector, change]) => (
              <div key={sector} className={`p-4 rounded-xl border ${parseFloat(change) >= 0 ? 'tint-emerald' : 'tint-red'}`}>
                <p className="text-xs text-zinc-500 mb-1">{sector}</p>
                <p className={`text-lg font-bold ${parseFloat(change) >= 0 ? 'text-emerald-400' : 'text-red-400'}`}>
                  {formatPercent(change)}
                </p>
              </div>
            ))}
          </div>
        </GlassCard>
      )}
    </motion.div>
  );
};

export default Analytics;
