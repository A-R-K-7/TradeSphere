import { useState, useEffect } from 'react';
import { useOutletContext } from 'react-router-dom';
import { motion } from 'framer-motion';
import { holdingService } from '@/services/dataService';
import GlassCard from '@/components/common/GlassCard';
import { formatCurrency, formatPercent } from '@/utils/formatters';
import { pageTransition, staggerItem } from '@/animations/variants';
import { Search, ArrowUpDown, ArrowUpRight, ArrowDownRight } from 'lucide-react';

const Holdings = () => {
  const [holdings, setHoldings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState('');
  const [sortBy, setSortBy] = useState('profitLossPercent');
  const [sortDir, setSortDir] = useState('desc');
  const { prices } = useOutletContext();

  useEffect(() => {
    const loadHoldings = async () => {
      try {
        const res = await holdingService.getAll();
        setHoldings(res.data.data || []);
      } catch (e) { console.error(e); } finally { setLoading(false); }
    };

    loadHoldings();
  }, []);

  const handleSort = (field) => {
    if (sortBy === field) setSortDir(sortDir === 'asc' ? 'desc' : 'asc');
    else { setSortBy(field); setSortDir('desc'); }
  };

  const filtered = holdings
    .filter(h => h.stockSymbol?.toLowerCase().includes(searchQuery.toLowerCase()) || h.stockName?.toLowerCase().includes(searchQuery.toLowerCase()))
    .sort((a, b) => {
      const aVal = parseFloat(a[sortBy] || 0);
      const bVal = parseFloat(b[sortBy] || 0);
      return sortDir === 'asc' ? aVal - bVal : bVal - aVal;
    });

  if (loading) return <div className="glass-card"><div className="skeleton h-96 w-full" /></div>;

  return (
    <motion.div {...pageTransition} className="space-y-8">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold tracking-tight text-white">Holdings</h1>
          <p className="text-sm text-zinc-500 mt-1">{holdings.length} active positions across your portfolios</p>
        </div>
      </div>

      {/* Search & Filter */}
      <div className="flex items-center gap-4">
        <div className="relative flex-1 max-w-sm">
          <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-zinc-500" />
          <input type="text" placeholder="Search holdings..." value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)} className="input-glass pl-10 text-sm" />
        </div>
      </div>

      {/* Holdings Table */}
      <GlassCard padding={false} tone="blue">
        <div className="overflow-x-auto">
          <table className="table-glass">
            <thead>
              <tr>
                <th>Stock</th>
                <th className="cursor-pointer" onClick={() => handleSort('quantity')}>
                  <span className="flex items-center gap-1">Qty <ArrowUpDown size={12} /></span>
                </th>
                <th className="cursor-pointer" onClick={() => handleSort('avgBuyPrice')}>
                  <span className="flex items-center gap-1">Avg Price <ArrowUpDown size={12} /></span>
                </th>
                <th>Current Price</th>
                <th className="cursor-pointer" onClick={() => handleSort('currentValue')}>
                  <span className="flex items-center gap-1">Value <ArrowUpDown size={12} /></span>
                </th>
                <th className="cursor-pointer" onClick={() => handleSort('profitLoss')}>
                  <span className="flex items-center gap-1">P&L <ArrowUpDown size={12} /></span>
                </th>
                <th className="cursor-pointer" onClick={() => handleSort('profitLossPercent')}>
                  <span className="flex items-center gap-1">Change <ArrowUpDown size={12} /></span>
                </th>
                <th>Day</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((h, i) => {
                const pl = parseFloat(h.profitLoss || 0);
                const plPct = parseFloat(h.profitLossPercent || 0);
                const dayPct = parseFloat(h.dayChangePercent || 0);
                const livePrice = prices[h.stockSymbol]?.currentPrice;

                return (
                  <motion.tr key={h.id} variants={staggerItem} initial="initial" animate="animate"
                    transition={{ delay: i * 0.03 }}>
                    <td>
                      <div className="flex items-center gap-3">
                        <div className="w-9 h-9 rounded-lg flex items-center justify-center text-xs font-bold"
                          style={{ background: pl >= 0 ? 'rgba(16,185,129,0.14)' : 'rgba(239,68,68,0.14)', color: pl >= 0 ? '#34d399' : '#f87171' }}>
                          {h.stockSymbol?.slice(0, 2)}
                        </div>
                        <div>
                          <p className="font-medium text-white text-sm">{h.stockSymbol}</p>
                          <p className="text-xs text-zinc-500">{h.stockName}</p>
                        </div>
                      </div>
                    </td>
                    <td className="text-zinc-300 font-medium">{h.quantity}</td>
                    <td className="text-zinc-400">{formatCurrency(h.avgBuyPrice)}</td>
                    <td className="text-white font-medium">{formatCurrency(livePrice || h.currentPrice)}</td>
                    <td className="text-white font-medium">{formatCurrency(h.currentValue)}</td>
                    <td className={`font-medium ${pl >= 0 ? 'text-emerald-400' : 'text-red-400'}`}>
                      {formatCurrency(pl)}
                    </td>
                    <td>
                      <span className={plPct >= 0 ? 'gain-chip' : 'loss-chip'}>
                        {plPct >= 0 ? <ArrowUpRight size={12} /> : <ArrowDownRight size={12} />}
                        {formatPercent(plPct)}
                      </span>
                    </td>
                    <td>
                      <span className={`text-xs ${dayPct >= 0 ? 'text-emerald-400' : 'text-red-400'}`}>
                        {formatPercent(dayPct)}
                      </span>
                    </td>
                  </motion.tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </GlassCard>
    </motion.div>
  );
};

export default Holdings;
