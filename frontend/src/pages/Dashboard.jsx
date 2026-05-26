import { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import { dashboardService, transactionService } from '@/services/dataService';
import StatCard from '@/components/cards/StatCard';
import PerformanceChart from '@/components/charts/PerformanceChart';
import AllocationChart from '@/components/charts/AllocationChart';
import GlassCard from '@/components/common/GlassCard';
import { formatCurrency, formatPercent, formatDateTime } from '@/utils/formatters';
import { staggerContainer, pageTransition } from '@/animations/variants';
import {
  Wallet, TrendingUp, TrendingDown, BarChart3,
  ArrowUpRight, ArrowDownRight, Activity
} from 'lucide-react';

const Dashboard = () => {
  const [stats, setStats] = useState(null);
  const [recentTx, setRecentTx] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const loadDashboard = async () => {
      try {
        const [statsRes, txRes] = await Promise.all([
          dashboardService.getStats(),
          transactionService.getRecent(5),
        ]);
        setStats(statsRes.data.data);
        setRecentTx(txRes.data.data || []);
      } catch (error) {
        console.error('Error loading dashboard:', error);
      } finally {
        setLoading(false);
      }
    };

    loadDashboard();
  }, []);

  if (loading) {
    return (
      <div className="space-y-6">
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
          {[...Array(4)].map((_, i) => (
            <div key={i} className="glass-card">
              <div className="skeleton h-4 w-24 mb-4" />
              <div className="skeleton h-8 w-36 mb-2" />
              <div className="skeleton h-3 w-20" />
            </div>
          ))}
        </div>
        <div className="glass-card"><div className="skeleton h-80 w-full" /></div>
      </div>
    );
  }

  return (
    <motion.div {...pageTransition} className="space-y-8">
      {/* Header */}
      <div className="pt-1">
        <h1 className="text-3xl font-bold tracking-tight text-white">Dashboard</h1>
        <p className="text-sm text-zinc-500 mt-1">Real-time portfolio overview and market insights</p>
      </div>

      {/* Stat Cards */}
      <motion.div
        variants={staggerContainer}
        initial="initial"
        animate="animate"
        className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-5"
      >
        <StatCard
          title="Portfolio Value"
          value={stats?.totalPortfolioValue || 0}
          changePercent={stats?.overallProfitLossPercent}
          icon={Wallet}
          color="blue"
          delay={0}
        />
        <StatCard
          title="Daily P&L"
          value={stats?.dailyProfitLoss || 0}
          changePercent={stats?.dailyProfitLossPercent}
          icon={stats?.dailyProfitLoss >= 0 ? TrendingUp : TrendingDown}
          color={stats?.dailyProfitLoss >= 0 ? 'green' : 'red'}
          delay={0.05}
        />
        <StatCard
          title="Active Holdings"
          value={stats?.activeHoldings || 0}
          prefix=""
          icon={BarChart3}
          color="purple"
          delay={0.1}
        />
        <StatCard
          title="Today's Trades"
          value={stats?.todaysTrades || 0}
          prefix=""
          icon={Activity}
          color="cyan"
          delay={0.15}
        />
      </motion.div>

      {/* Performance Chart */}
      <GlassCard tone="blue">
        <div className="flex flex-col gap-4 mb-6 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <h2 className="text-lg font-semibold text-white">Portfolio Performance</h2>
            <p className="text-xs text-zinc-500 mt-0.5">30-day portfolio value trend</p>
          </div>
          <div className="flex items-center gap-4 text-xs">
            <div className="flex items-center gap-1.5">
              <div className="w-3 h-0.5 bg-blue-400 rounded-full" />
              <span className="text-zinc-500">Portfolio</span>
            </div>
            <div className="flex items-center gap-1.5">
              <div className="w-3 h-0.5 bg-purple-400 rounded-full" style={{ borderStyle: 'dashed' }} />
              <span className="text-zinc-500">Invested</span>
            </div>
          </div>
        </div>
        <PerformanceChart data={stats?.performanceHistory || []} />
      </GlassCard>

      {/* Two Column Section */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Asset Allocation */}
        <GlassCard tone="violet">
          <h2 className="text-lg font-semibold text-white mb-6">Asset Allocation</h2>
          <AllocationChart data={stats?.sectorAllocations || []} />
        </GlassCard>

        {/* Market Movers */}
        <GlassCard>
          <h2 className="text-lg font-semibold text-white mb-4">Market Movers</h2>

          {/* Gainers */}
          <div className="mb-4">
            <p className="text-xs font-medium text-emerald-400 uppercase tracking-wider mb-3 flex items-center gap-1.5">
              <ArrowUpRight size={12} /> Top Gainers
            </p>
            <div className="space-y-2">
              {(stats?.topGainers || []).slice(0, 4).map((stock) => (
                <div key={stock.symbol} className="movement-row movement-row-up flex items-center justify-between gap-3 py-2.5 px-3 rounded-xl">
                  <div className="min-w-0">
                    <span className="text-sm font-medium text-white">{stock.symbol}</span>
                    <span className="block truncate text-xs text-zinc-500 sm:inline sm:ml-2">{stock.name}</span>
                  </div>
                  <div className="flex-shrink-0 text-right">
                    <span className="text-sm font-medium text-white">{formatCurrency(stock.price)}</span>
                    <span className="gain-chip ml-2">{formatPercent(stock.changePercent)}</span>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Losers */}
          <div>
            <p className="text-xs font-medium text-red-400 uppercase tracking-wider mb-3 flex items-center gap-1.5">
              <ArrowDownRight size={12} /> Top Losers
            </p>
            <div className="space-y-2">
              {(stats?.topLosers || []).slice(0, 4).map((stock) => (
                <div key={stock.symbol} className="movement-row movement-row-down flex items-center justify-between gap-3 py-2.5 px-3 rounded-xl">
                  <div className="min-w-0">
                    <span className="text-sm font-medium text-white">{stock.symbol}</span>
                    <span className="block truncate text-xs text-zinc-500 sm:inline sm:ml-2">{stock.name}</span>
                  </div>
                  <div className="flex-shrink-0 text-right">
                    <span className="text-sm font-medium text-white">{formatCurrency(stock.price)}</span>
                    <span className="loss-chip ml-2">{formatPercent(stock.changePercent)}</span>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </GlassCard>
      </div>

      {/* Recent Transactions */}
      <GlassCard padding={false}>
        <div className="p-6 pb-0">
          <h2 className="text-lg font-semibold text-white mb-1">Recent Transactions</h2>
          <p className="text-xs text-zinc-500">Latest trading activity</p>
        </div>
        <div className="overflow-x-auto mt-4">
          <table className="table-glass">
            <thead>
              <tr>
                <th>Stock</th>
                <th>Type</th>
                <th>Quantity</th>
                <th>Price</th>
                <th>Total</th>
                <th>Status</th>
                <th>Date</th>
              </tr>
            </thead>
            <tbody>
              {recentTx.length > 0 ? recentTx.map((tx, i) => (
                <motion.tr
                  key={tx.id}
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: i * 0.05 }}
                >
                  <td>
                    <div>
                      <span className="font-medium text-white">{tx.stockSymbol}</span>
                      <span className="text-xs text-zinc-500 ml-2">{tx.stockName}</span>
                    </div>
                  </td>
                  <td>
                    <span className={`${
                      tx.type === 'BUY'
                        ? 'gain-chip'
                        : 'loss-chip'
                    }`}>
                      {tx.type === 'BUY' ? <ArrowUpRight size={12} /> : <ArrowDownRight size={12} />}
                      {tx.type}
                    </span>
                  </td>
                  <td className="text-zinc-300">{tx.quantity}</td>
                  <td className="text-zinc-300">{formatCurrency(tx.price)}</td>
                  <td className="font-medium text-white">{formatCurrency(tx.totalAmount)}</td>
                  <td>
                    <span className={`${
                      tx.status === 'COMPLETED' ? 'gain-chip' :
                      tx.status === 'PENDING' ? 'warning-chip' :
                      'loss-chip'
                    }`}>
                      {tx.status}
                    </span>
                  </td>
                  <td className="text-zinc-500 text-xs">{formatDateTime(tx.timestamp)}</td>
                </motion.tr>
              )) : (
                <tr>
                  <td colSpan={7} className="text-center py-8 text-zinc-500">No recent transactions</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </GlassCard>
    </motion.div>
  );
};

export default Dashboard;
