import { useState, useEffect } from 'react';
import { useOutletContext } from 'react-router-dom';
import { motion } from 'framer-motion';
import { watchlistService, stockService } from '@/services/dataService';
import GlassCard from '@/components/common/GlassCard';
import { formatCurrency, formatPercent } from '@/utils/formatters';
import { pageTransition, staggerContainer, staggerItem } from '@/animations/variants';
import { Eye, Plus, X, TrendingUp, TrendingDown, Target, Search } from 'lucide-react';

const Watchlist = () => {
  const [watchlists, setWatchlists] = useState([]);
  const [items, setItems] = useState([]);
  const [activeWatchlist, setActiveWatchlist] = useState(null);
  const [loading, setLoading] = useState(true);
  const [showAddModal, setShowAddModal] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [searchResults, setSearchResults] = useState([]);
  const [actionError, setActionError] = useState('');
  const [searching, setSearching] = useState(false);
  const [addingSymbol, setAddingSymbol] = useState('');
  const { prices } = useOutletContext();

  useEffect(() => {
    const loadWatchlists = async () => {
      try {
        const res = await watchlistService.getAll();
        const wls = res.data.data || [];
        setWatchlists(wls);
        if (wls.length > 0) {
          setActiveWatchlist(wls[0]);
          const itemsRes = await watchlistService.getItems(wls[0].id);
          setItems(itemsRes.data.data || []);
        }
      } catch (e) {
        console.error(e);
        setActionError('Unable to load your watchlist. Make sure the backend is running.');
      } finally { setLoading(false); }
    };

    loadWatchlists();
  }, []);

  const loadItems = async (watchlistId) => {
    try {
      const res = await watchlistService.getItems(watchlistId);
      setItems(res.data.data || []);
    } catch (e) { console.error(e); }
  };

  const handleSearch = async (q) => {
    setSearchQuery(q);
    setActionError('');
    if (q.trim().length < 1) { setSearchResults([]); return; }
    setSearching(true);
    try {
      const res = await stockService.search(q.trim());
      setSearchResults(res.data.data || []);
    } catch (e) {
      console.error(e);
      setActionError('Could not search stocks right now.');
    } finally {
      setSearching(false);
    }
  };

  const handleAddStock = async (symbol) => {
    if (!activeWatchlist) return;
    setAddingSymbol(symbol);
    setActionError('');
    try {
      await watchlistService.addStock(activeWatchlist.id, symbol);
      await loadItems(activeWatchlist.id);
      setShowAddModal(false);
      setSearchQuery('');
      setSearchResults([]);
    } catch (e) {
      console.error(e);
      setActionError(e.response?.data?.message || 'Could not add this stock to your watchlist.');
    } finally {
      setAddingSymbol('');
    }
  };

  const handleRemoveStock = async (stockId) => {
    if (!activeWatchlist) return;
    try {
      await watchlistService.removeStock(activeWatchlist.id, stockId);
      setItems((currentItems) => currentItems.filter(i => i.stock.id !== stockId));
    } catch (e) {
      console.error(e);
      setActionError(e.response?.data?.message || 'Could not remove this stock.');
    }
  };

  if (loading) return <div className="glass-card"><div className="skeleton h-96 w-full" /></div>;

  const itemSymbols = new Set(items.map((item) => item.stock.symbol));
  const closeAddModal = () => {
    setShowAddModal(false);
    setSearchQuery('');
    setSearchResults([]);
    setActionError('');
  };

  return (
    <motion.div {...pageTransition} className="space-y-8">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-3xl font-bold tracking-tight text-white">Watchlist</h1>
          <p className="text-sm text-zinc-500 mt-1">Track your favorite stocks</p>
        </div>
        <button
          onClick={() => { setActionError(''); setShowAddModal(true); }}
          disabled={!activeWatchlist}
          className="btn-primary flex w-full items-center justify-center gap-2 text-sm disabled:cursor-not-allowed disabled:opacity-50 sm:w-auto"
        >
          <Plus size={16} /> Add Stock
        </button>
      </div>

      {/* Watchlist Tabs */}
      {watchlists.length > 1 && (
        <div className="flex gap-2 overflow-x-auto pb-1">
          {watchlists.map(wl => (
            <button key={wl.id} onClick={() => { setActiveWatchlist(wl); loadItems(wl.id); }}
              className={`px-4 py-2 rounded-lg text-sm font-medium transition-all ${
                activeWatchlist?.id === wl.id ? 'bg-white/10 text-white border border-white/20' : 'text-zinc-500 hover:text-zinc-300 hover:bg-white/[0.02]'
              }`}>{wl.name}</button>
          ))}
        </div>
      )}

      {/* Watchlist Items */}
      <motion.div variants={staggerContainer} initial="initial" animate="animate"
        className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
        {items.map((item) => {
          const stock = item.stock;
          const live = prices[stock.symbol];
          const price = parseFloat(live?.currentPrice || stock.currentPrice);
          const change = parseFloat(live?.changePercent || stock.changePercent);
          const isUp = change >= 0;

          return (
            <motion.div key={item.id} variants={staggerItem}>
              <GlassCard tone={isUp ? 'emerald' : 'red'} className="relative group min-w-0">
                <button onClick={() => handleRemoveStock(stock.id)}
                  className="absolute top-3 right-3 w-6 h-6 rounded-md flex items-center justify-center text-zinc-600 hover:text-zinc-500 hover:bg-zinc-500/10 opacity-0 group-hover:opacity-100 transition-all">
                  <X size={14} />
                </button>

                <div className="flex items-center gap-3 mb-4">
                  <div className="w-10 h-10 rounded-xl flex items-center justify-center text-xs font-bold"
                    style={{ background: isUp ? 'rgba(16,185,129,0.14)' : 'rgba(239,68,68,0.14)', color: isUp ? '#34d399' : '#f87171' }}>
                    {stock.symbol.slice(0, 2)}
                  </div>
                  <div className="min-w-0 pr-7">
                    <p className="font-semibold text-white">{stock.symbol}</p>
                    <p className="text-xs text-zinc-500 truncate max-w-32">{stock.name}</p>
                  </div>
                </div>

                <div className="flex flex-wrap items-end justify-between gap-4">
                  <div>
                    <p className="text-xl font-bold text-white">{formatCurrency(price)}</p>
                    <div className={isUp ? 'gain-chip mt-2' : 'loss-chip mt-2'}>
                      {isUp ? <TrendingUp size={14} className="text-emerald-400" /> : <TrendingDown size={14} className="text-red-400" />}
                      <span>
                        {formatPercent(change)}
                      </span>
                    </div>
                  </div>

                  {item.targetPrice && (
                    <div className="text-right">
                      <div className="flex items-center gap-1 text-xs text-zinc-500">
                        <Target size={12} /> Target
                      </div>
                      <p className="text-sm font-medium text-zinc-400">{formatCurrency(item.targetPrice)}</p>
                    </div>
                  )}
                </div>
              </GlassCard>
            </motion.div>
          );
        })}
      </motion.div>

      {actionError && !showAddModal && (
        <div className="loss-chip">{actionError}</div>
      )}

      {items.length === 0 && (
        <div className="text-center py-16">
          <Eye size={48} className="mx-auto text-zinc-700 mb-4" />
          <p className="text-zinc-500">Your watchlist is empty</p>
          <p className="text-xs text-zinc-600 mt-1">Add stocks to start tracking</p>
        </div>
      )}

      {/* Add Stock Modal */}
      {showAddModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4" onClick={closeAddModal}>
          <div className="absolute inset-0 bg-black/60 backdrop-blur-sm" />
          <motion.div
            initial={{ opacity: 0, scale: 0.95 }}
            animate={{ opacity: 1, scale: 1 }}
            role="dialog"
            aria-modal="true"
            aria-label="Add Stock to Watchlist"
            className="relative flex max-h-[min(90vh,36rem)] w-full max-w-md flex-col rounded-2xl p-5 sm:p-6"
            style={{ background: 'rgba(22, 22, 22, 0.95)', border: '1px solid rgba(255,255,255,0.08)' }}
            onClick={e => e.stopPropagation()}>
            <div className="mb-4 flex items-center justify-between gap-3">
              <h3 className="text-lg font-semibold text-white">Add Stock to Watchlist</h3>
              <button type="button" aria-label="Close" onClick={closeAddModal}
                className="rounded-lg p-2 text-zinc-500 hover:bg-white/[0.05] hover:text-white">
                <X size={16} />
              </button>
            </div>
            <div className="relative mb-4">
              <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-zinc-500" />
              <input type="text" placeholder="Search by symbol or name..." value={searchQuery}
                onChange={(e) => handleSearch(e.target.value)} className="input-glass pl-10 text-sm" autoFocus />
            </div>
            {actionError && (
              <div className="loss-chip mb-3 max-w-full">{actionError}</div>
            )}
            <div className="min-h-0 flex-1 overflow-y-auto space-y-1">
              {searching && <p className="px-3 py-4 text-center text-sm text-zinc-500">Searching...</p>}
              {!searching && searchQuery && searchResults.length === 0 && (
                <p className="px-3 py-4 text-center text-sm text-zinc-500">No stocks found</p>
              )}
              {!searching && searchResults.map(stock => {
                const alreadyAdded = itemSymbols.has(stock.symbol);
                return (
                <button key={stock.id} onClick={() => handleAddStock(stock.symbol)}
                  disabled={alreadyAdded || addingSymbol === stock.symbol}
                  className="flex items-center justify-between gap-3 w-full px-3 py-2.5 rounded-lg hover:bg-white/[0.03] disabled:cursor-not-allowed disabled:opacity-60 transition-all text-left">
                  <div className="min-w-0">
                    <span className="text-sm font-medium text-white">{stock.symbol}</span>
                    <span className="block truncate text-xs text-zinc-500 sm:inline sm:ml-2">{stock.name}</span>
                  </div>
                  <span className="flex-shrink-0 text-sm text-zinc-300">
                    {alreadyAdded ? 'Added' : addingSymbol === stock.symbol ? 'Adding...' : formatCurrency(stock.currentPrice)}
                  </span>
                </button>
              );})}
            </div>
          </motion.div>
        </div>
      )}
    </motion.div>
  );
};

export default Watchlist;
