import { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import { portfolioService } from '@/services/dataService';
import GlassCard from '@/components/common/GlassCard';
import { formatCurrency, formatPercent } from '@/utils/formatters';
import { pageTransition, staggerContainer, staggerItem } from '@/animations/variants';
import { Briefcase, TrendingUp, TrendingDown, Plus, DollarSign, PieChart } from 'lucide-react';

const Portfolio = () => {
  const [portfolios, setPortfolios] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const loadPortfolios = async () => {
      try {
        const res = await portfolioService.getAll();
        setPortfolios(res.data.data || []);
      } catch (e) { console.error(e); } finally { setLoading(false); }
    };

    loadPortfolios();
  }, []);

  if (loading) {
    return <div className="space-y-6">{[...Array(3)].map((_, i) => <div key={i} className="glass-card"><div className="skeleton h-40 w-full" /></div>)}</div>;
  }

  const totalValue = portfolios.reduce((sum, p) => sum + parseFloat(p.totalValue || 0), 0);
  const totalInvested = portfolios.reduce((sum, p) => sum + parseFloat(p.investedAmount || 0), 0);
  const totalPL = totalValue - totalInvested;
  const totalPLPercent = totalInvested > 0 ? (totalPL / totalInvested) * 100 : 0;

  return (
    <motion.div {...pageTransition} className="space-y-8">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-3xl font-bold tracking-tight text-white">Portfolio</h1>
          <p className="text-sm text-zinc-500 mt-1">Manage your investment portfolios</p>
        </div>
        <button className="btn-primary flex w-full items-center justify-center gap-2 text-sm sm:w-auto">
          <Plus size={16} /> New Portfolio
        </button>
      </div>

      {/* Summary Cards */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-5">
        <GlassCard tone="blue">
          <div className="flex items-center gap-3 mb-3">
            <div className="w-10 h-10 rounded-xl flex items-center justify-center" style={{ background: 'rgba(59, 130, 246, 0.16)' }}>
              <DollarSign size={20} className="text-blue-400" />
            </div>
            <div>
              <p className="text-xs text-zinc-500 uppercase tracking-wider">Total Value</p>
              <p className="text-xl font-bold text-white">{formatCurrency(totalValue)}</p>
            </div>
          </div>
        </GlassCard>
        <GlassCard tone="violet">
          <div className="flex items-center gap-3 mb-3">
            <div className="w-10 h-10 rounded-xl flex items-center justify-center" style={{ background: 'rgba(139, 92, 246, 0.16)' }}>
              <PieChart size={20} className="text-purple-400" />
            </div>
            <div>
              <p className="text-xs text-zinc-500 uppercase tracking-wider">Total Invested</p>
              <p className="text-xl font-bold text-white">{formatCurrency(totalInvested)}</p>
            </div>
          </div>
        </GlassCard>
        <GlassCard tone={totalPL >= 0 ? 'emerald' : 'red'}>
          <div className="flex items-center gap-3 mb-3">
            <div className="w-10 h-10 rounded-xl flex items-center justify-center"
              style={{ background: totalPL >= 0 ? 'rgba(16, 185, 129, 0.1)' : 'rgba(239, 68, 68, 0.1)' }}>
              {totalPL >= 0 ? <TrendingUp size={20} className="text-emerald-400" /> : <TrendingDown size={20} className="text-red-400" />}
            </div>
            <div>
              <p className="text-xs text-zinc-500 uppercase tracking-wider">Overall P&L</p>
              <p className={`text-xl font-bold ${totalPL >= 0 ? 'text-emerald-400' : 'text-red-400'}`}>{formatCurrency(totalPL)}</p>
              <span className={totalPL >= 0 ? 'gain-chip mt-1' : 'loss-chip mt-1'}>{formatPercent(totalPLPercent)}</span>
            </div>
          </div>
        </GlassCard>
      </div>

      {/* Portfolio Cards */}
      <motion.div variants={staggerContainer} initial="initial" animate="animate" className="space-y-5">
        {portfolios.map((portfolio) => {
          const pl = parseFloat(portfolio.profitLoss || 0);
          const plPercent = parseFloat(portfolio.profitLossPercent || 0);
          const isProfit = pl >= 0;

          return (
            <motion.div key={portfolio.id} variants={staggerItem}>
              <GlassCard tone={isProfit ? 'emerald' : 'red'} className="h-full">
                <div className="flex flex-col gap-4 mb-4 sm:flex-row sm:items-center sm:justify-between">
                  <div className="flex items-center gap-3">
                    <div className="w-10 h-10 rounded-xl flex items-center justify-center" style={{ background: isProfit ? 'rgba(16,185,129,0.14)' : 'rgba(239,68,68,0.14)' }}>
                      <Briefcase size={20} className={isProfit ? 'text-emerald-400' : 'text-red-400'} />
                    </div>
                    <div>
                      <h3 className="text-base font-semibold text-white">{portfolio.name}</h3>
                      <p className="text-xs text-zinc-500">{portfolio.holdingsCount || 0} holdings</p>
                    </div>
                  </div>
                  <div className="text-right">
                    <p className="text-lg font-bold text-white">{formatCurrency(portfolio.totalValue)}</p>
                    <p className={isProfit ? 'gain-chip mt-1' : 'loss-chip mt-1'}>
                      {formatCurrency(pl)} ({formatPercent(plPercent)})
                    </p>
                  </div>
                </div>

                {/* Holdings preview */}
                {portfolio.holdings && portfolio.holdings.length > 0 && (
                  <div className="grid grid-cols-2 md:grid-cols-4 lg:grid-cols-6 gap-3 mt-4 pt-4" style={{ borderTop: '1px solid rgba(255,255,255,0.05)' }}>
                    {portfolio.holdings.slice(0, 6).map((h) => (
                      <div key={h.id} className="text-center px-2 py-2 rounded-lg" style={{ background: parseFloat(h.profitLossPercent) >= 0 ? 'rgba(16,185,129,0.07)' : 'rgba(239,68,68,0.07)' }}>
                        <p className="text-xs font-medium text-white">{h.stockSymbol}</p>
                        <p className={`text-xs mt-0.5 ${parseFloat(h.profitLossPercent) >= 0 ? 'text-emerald-400' : 'text-red-400'}`}>
                          {formatPercent(h.profitLossPercent)}
                        </p>
                      </div>
                    ))}
                  </div>
                )}
              </GlassCard>
            </motion.div>
          );
        })}
      </motion.div>
    </motion.div>
  );
};

export default Portfolio;
