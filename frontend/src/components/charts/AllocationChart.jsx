import { PieChart, Pie, Cell, ResponsiveContainer, Tooltip } from 'recharts';
import { formatCurrency, formatPercent } from '@/utils/formatters';

const COLORS = ['#60a5fa', '#34d399', '#a78bfa', '#22d3ee', '#fbbf24', '#f87171', '#818cf8', '#2dd4bf'];

const CustomTooltip = ({ active, payload }) => {
  if (!active || !payload?.length) return null;
  const data = payload[0].payload;
  return (
    <div className="rounded-xl px-4 py-3" style={{
      background: 'rgba(22, 22, 22, 0.95)',
      backdropFilter: 'blur(20px)',
      border: '1px solid rgba(255,255,255,0.1)',
      boxShadow: '0 8px 32px rgba(0,0,0,0.5)',
    }}>
      <p className="text-sm font-medium text-white">{data.sector}</p>
      <p className="text-xs text-zinc-400">{formatCurrency(data.value)}</p>
      <p className="text-xs text-zinc-500">{formatPercent(data.percentage, 1).replace('+', '')}</p>
    </div>
  );
};

const AllocationChart = ({ data = [], height = 280 }) => {
  return (
    <div className="flex flex-col items-center gap-6 sm:flex-row">
      <div className="w-full max-w-[250px] flex-shrink-0 sm:w-[250px]" style={{ height: Math.min(height, 250) }}>
        <ResponsiveContainer width="100%" height="100%">
          <PieChart>
            <Pie
              data={data}
              cx="50%"
              cy="50%"
              innerRadius="60%"
              outerRadius="85%"
              paddingAngle={3}
              dataKey="value"
              stroke="none"
            >
              {data.map((entry, index) => (
                <Cell key={entry.sector} fill={entry.color || COLORS[index % COLORS.length]} />
              ))}
            </Pie>
            <Tooltip content={<CustomTooltip />} />
          </PieChart>
        </ResponsiveContainer>
      </div>

      {/* Legend */}
      <div className="flex-1 space-y-2">
        {data.map((item, index) => (
          <div key={item.sector} className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <div className="w-2.5 h-2.5 rounded-full" style={{ background: item.color || COLORS[index % COLORS.length] }} />
              <span className="text-xs text-zinc-400">{item.sector}</span>
            </div>
            <span className="text-xs font-medium text-zinc-300">
              {parseFloat(item.percentage || 0).toFixed(1)}%
            </span>
          </div>
        ))}
      </div>
    </div>
  );
};

export default AllocationChart;
