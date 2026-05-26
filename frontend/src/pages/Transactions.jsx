import { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import { transactionService } from '@/services/dataService';
import GlassCard from '@/components/common/GlassCard';
import { formatCurrency, formatDateTime } from '@/utils/formatters';
import { pageTransition } from '@/animations/variants';
import { ArrowUpRight, ArrowDownRight, ChevronLeft, ChevronRight } from 'lucide-react';

const Transactions = () => {
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [filter, setFilter] = useState('ALL');

  useEffect(() => {
    const loadTransactions = async () => {
      setLoading(true);
      try {
        const res = await transactionService.getAll(page, 15, filter === 'ALL' ? null : filter);
        const data = res.data.data;
        setTransactions(data?.content || []);
        setTotalPages(data?.totalPages || 0);
      } catch (e) { console.error(e); } finally { setLoading(false); }
    };

    loadTransactions();
  }, [page, filter]);

  return (
    <motion.div {...pageTransition} className="space-y-8">
      <div>
        <h1 className="text-3xl font-bold tracking-tight text-white">Transactions</h1>
        <p className="text-sm text-zinc-500 mt-1">Complete trade history</p>
      </div>

      {/* Filters */}
      <div className="flex items-center gap-2">
        {['ALL', 'BUY', 'SELL'].map((type) => (
          <button key={type} onClick={() => { setFilter(type); setPage(0); }}
            className={`px-4 py-2 rounded-lg text-sm font-medium transition-all ${
              filter === type
                ? type === 'BUY' ? 'gain-chip' : type === 'SELL' ? 'loss-chip' : 'neutral-chip'
                : 'text-zinc-500 hover:text-zinc-300 border border-transparent hover:border-white/5 hover:bg-white/[0.02]'
            }`}>
            {type}
          </button>
        ))}
      </div>

      {/* Table */}
      <GlassCard padding={false}>
        <div className="overflow-x-auto">
          <table className="table-glass">
            <thead>
              <tr>
                <th>Stock</th>
                <th>Type</th>
                <th>Quantity</th>
                <th>Price</th>
                <th>Total</th>
                <th>Status</th>
                <th>Portfolio</th>
                <th>Date</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                [...Array(5)].map((_, i) => (
                  <tr key={i}>
                    {[...Array(8)].map((_, j) => (
                      <td key={j}><div className="skeleton h-4 w-20" /></td>
                    ))}
                  </tr>
                ))
              ) : transactions.length > 0 ? transactions.map((tx) => (
                <tr key={tx.id} className="hover:bg-white/[0.02]">
                  <td>
                    <div>
                      <span className="font-medium text-white">{tx.stockSymbol}</span>
                      <p className="text-xs text-zinc-500">{tx.stockName}</p>
                    </div>
                  </td>
                  <td>
                    <span className={tx.type === 'BUY' ? 'gain-chip' : 'loss-chip'}>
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
                    }`}>{tx.status}</span>
                  </td>
                  <td className="text-zinc-400 text-sm">{tx.portfolioName}</td>
                  <td className="text-zinc-500 text-xs">{formatDateTime(tx.timestamp)}</td>
                </tr>
              )) : (
                <tr><td colSpan={8} className="text-center py-12 text-zinc-500">No transactions found</td></tr>
              )}
            </tbody>
          </table>
        </div>

        {/* Pagination */}
        {totalPages > 1 && (
          <div className="flex items-center justify-between px-6 py-4" style={{ borderTop: '1px solid rgba(255,255,255,0.05)' }}>
            <p className="text-xs text-zinc-500">Page {page + 1} of {totalPages}</p>
            <div className="flex gap-2">
              <button onClick={() => setPage(Math.max(0, page - 1))} disabled={page === 0}
                className="btn-ghost text-xs px-3 py-1.5 disabled:opacity-30">
                <ChevronLeft size={14} />
              </button>
              <button onClick={() => setPage(Math.min(totalPages - 1, page + 1))} disabled={page >= totalPages - 1}
                className="btn-ghost text-xs px-3 py-1.5 disabled:opacity-30">
                <ChevronRight size={14} />
              </button>
            </div>
          </div>
        )}
      </GlassCard>
    </motion.div>
  );
};

export default Transactions;
