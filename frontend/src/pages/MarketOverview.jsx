import { useState, useEffect } from 'react';
import { useOutletContext } from 'react-router-dom';
import { motion } from 'framer-motion';
import { stockService } from '@/services/dataService';
import GlassCard from '@/components/common/GlassCard';
import { formatCurrency, formatPercent, formatLargeNumber } from '@/utils/formatters';
import { pageTransition } from '@/animations/variants';
import { TrendingUp, TrendingDown, Search, ArrowUpRight, ArrowDownRight, ArrowUpDown } from 'lucide-react';

const MarketOverview = () => {
  const [stocks, setStocks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState('');
  const [sortBy, setSortBy] = useState('symbol');
  const [sortDir, setSortDir] = useState('asc');
  const { prices } = useOutletContext();

  useEffect(() => {
    const loadStocks = async () => {
      try {
        const res = await stockService.getAll();
        setStocks(res.data.data || []);
      } catch (e) { console.error(e); } finally { setLoading(false); }
    };

    loadStocks();
  }, []);

  const handleSort = (field) => {
    if (sortBy === field) setSortDir(sortDir === 'asc' ? 'desc' : 'asc');
    else { setSortBy(field); setSortDir('desc'); }
  };

  const filtered = stocks
    .filter(s => s.symbol.toLowerCase().includes(searchQuery.toLowerCase()) || s.name.toLowerCase().includes(searchQuery.toLowerCase()))
    .sort((a, b) => {
      const aVal = sortBy === 'symbol' || sortBy === 'name' ? (a[sortBy] || '') : parseFloat(a[sortBy] || 0);
      const bVal = sortBy === 'symbol' || sortBy === 'name' ? (b[sortBy] || '') : parseFloat(b[sortBy] || 0);
      if (typeof aVal === 'string') return sortDir === 'asc' ? aVal.localeCompare(bVal) : bVal.localeCompare(aVal);
      return sortDir === 'asc' ? aVal - bVal : bVal - aVal;
    });

  // Market indices (simulated)
  const indices = [
    { name: 'S&P 500', value: '5,321.45', change: '+0.84%', up: true },
    { name: 'NASDAQ', value: '16,742.39', change: '+1.12%', up: true },
    { name: 'DOW JONES', value: '39,069.11', change: '-0.23%', up: false },
  ];

  if (loading) return <div className="glass-card"><div className="skeleton h-96 w-full" /></div>;

  return (
    <motion.div {...pageTransition} className="space-y-8">
      <div>
        <h1 className="text-3xl font-bold tracking-tight text-white">Market Overview</h1>
        <p className="text-sm text-zinc-500 mt-1">Real-time market data and stock prices</p>
      </div>

      {/* Market Indices */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-5">
        {indices.map((idx) => (
          <GlassCard key={idx.name} tone={idx.up ? 'emerald' : 'red'}>
            <div className="flex items-center justify-between">
              <div>
                <p className="text-xs text-zinc-500 uppercase tracking-wider">{idx.name}</p>
                <p className="text-xl font-bold text-white mt-1">{idx.value}</p>
              </div>
              <div className={idx.up ? 'gain-chip' : 'loss-chip'}>
                {idx.up ? <TrendingUp size={16} /> : <TrendingDown size={16} />}
                {idx.change}
              </div>
            </div>
          </GlassCard>
        ))}
      </div>

      {/* Search */}
      <div className="relative max-w-sm">
        <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-zinc-500" />
        <input type="text" placeholder="Search stocks..." value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)} className="input-glass pl-10 text-sm" />
      </div>

      {/* Stock Table */}
      <GlassCard padding={false}>
        <div className="overflow-x-auto">
          <table className="table-glass">
            <thead>
              <tr>
                <th className="cursor-pointer" onClick={() => handleSort('symbol')}>
                  <span className="flex items-center gap-1">Symbol <ArrowUpDown size={12} /></span>
                </th>
                <th>Name</th>
                <th>Sector</th>
                <th className="cursor-pointer" onClick={() => handleSort('currentPrice')}>
                  <span className="flex items-center gap-1">Price <ArrowUpDown size={12} /></span>
                </th>
                <th className="cursor-pointer" onClick={() => handleSort('changePercent')}>
                  <span className="flex items-center gap-1">Change <ArrowUpDown size={12} /></span>
                </th>
                <th>Day High</th>
                <th>Day Low</th>
                <th className="cursor-pointer" onClick={() => handleSort('volume')}>
                  <span className="flex items-center gap-1">Volume <ArrowUpDown size={12} /></span>
                </th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((stock) => {
                const live = prices[stock.symbol];
                const price = parseFloat(live?.currentPrice || stock.currentPrice);
                const change = parseFloat(live?.changePercent || stock.changePercent);
                const isUp = change >= 0;

                return (
                  <tr key={stock.id}>
                    <td>
                      <div className="flex items-center gap-2">
                        <div className="w-9 h-9 rounded-lg flex items-center justify-center text-xs font-bold"
                          style={{ background: isUp ? 'rgba(16,185,129,0.14)' : 'rgba(239,68,68,0.14)', color: isUp ? '#34d399' : '#f87171' }}>
                          {stock.symbol.slice(0, 2)}
                        </div>
                        <span className="font-medium text-white">{stock.symbol}</span>
                      </div>
                    </td>
                    <td className="text-zinc-400 text-sm">{stock.name}</td>
                    <td>
                      <span className="text-xs px-2 py-1 rounded-md bg-white/5 text-zinc-400">{stock.sector}</span>
                    </td>
                    <td className="font-medium text-white">{formatCurrency(price)}</td>
                    <td>
                      <span className={isUp ? 'gain-chip' : 'loss-chip'}>
                        {isUp ? <ArrowUpRight size={12} /> : <ArrowDownRight size={12} />}
                        {formatPercent(change)}
                      </span>
                    </td>
                    <td className="text-zinc-400">{formatCurrency(live?.dayHigh || stock.dayHigh)}</td>
                    <td className="text-zinc-400">{formatCurrency(live?.dayLow || stock.dayLow)}</td>
                    <td className="text-zinc-400">{formatLargeNumber(live?.volume || stock.volume)}</td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </GlassCard>
    </motion.div>
  );
};

export default MarketOverview;
