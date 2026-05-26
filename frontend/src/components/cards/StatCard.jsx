import { motion } from 'framer-motion';
import { useAnimatedCounter } from '@/hooks/useAnimatedCounter';
import { formatCurrency, formatPercent } from '@/utils/formatters';
import { ArrowUpRight, ArrowDownRight } from 'lucide-react';

const StatCard = ({ title, value, change, changePercent, prefix = '$', icon: Icon, color = 'blue', delay = 0 }) => {
  const animatedValue = useAnimatedCounter(value, 1200, 2);
  const isPositive = (changePercent || change || 0) >= 0;

  const iconColorMap = {
    blue: '#60a5fa',
    green: '#34d399',
    purple: '#a78bfa',
    cyan: '#22d3ee',
    amber: '#fbbf24',
    red: '#f87171',
  };

  const iconColor = iconColorMap[color] || iconColorMap.blue;
  const shouldColorValue = title.includes('P&L');
  const valueColorClass = shouldColorValue 
    ? (isPositive ? 'text-emerald-400' : 'text-red-400')
    : 'text-white';

  return (
    <motion.div
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.4, delay, ease: [0.25, 0.46, 0.45, 0.94] }}
      className={`glass-card tint-${color} glass-hover group cursor-default`}
    >
      <div className="flex items-start justify-between mb-5">
        <div>
          <p className="text-xs font-medium text-zinc-500 uppercase tracking-wider">{title}</p>
        </div>
        {Icon && (
          <div className="w-10 h-10 rounded-xl flex items-center justify-center" style={{ background: `${iconColor}18` }}>
            <Icon size={19} style={{ color: iconColor }} />
          </div>
        )}
      </div>

      <div className="mb-2">
        <span className={`text-2xl font-bold tracking-tight ${valueColorClass}`}>
          {prefix === '$' ? formatCurrency(animatedValue) : animatedValue}
        </span>
      </div>

      {(change !== undefined || changePercent !== undefined) && (
        <div className={isPositive ? 'gain-chip' : 'loss-chip'}>
          {isPositive ? (
            <ArrowUpRight size={14} className="text-emerald-400" />
          ) : (
            <ArrowDownRight size={14} className="text-red-400" />
          )}
          <span>
            {changePercent !== undefined ? formatPercent(changePercent) : formatCurrency(Math.abs(change || 0))}
          </span>
          <span className="opacity-70">vs yesterday</span>
        </div>
      )}
    </motion.div>
  );
};

export default StatCard;
