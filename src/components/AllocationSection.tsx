import React, { useState } from 'react';
import { ChevronRight, ChevronDown, ChevronUp } from 'lucide-react';
import { PortfolioHolding } from '../types';
import { CoinIconBadge } from './CoinIconBadge';
import { formatPrice } from '../services/cryptoService';

interface AllocationSectionProps {
  holdings: PortfolioHolding[];
  currency?: string;
  onSelectCoin?: (symbol: string) => void;
}

export const AllocationSection: React.FC<AllocationSectionProps> = ({
  holdings,
  currency = 'USD',
  onSelectCoin,
}) => {
  const [isExpanded, setIsExpanded] = useState(false);

  const categories = [
    { title: 'Crypto', count: '12 Assets', percent: 55, color: 'bg-blue-600', textColor: 'text-blue-600' },
    { title: 'Staked', count: '6 Assets', percent: 25, color: 'bg-orange-500', textColor: 'text-orange-500' },
    { title: 'DeFi', count: '4 Assets', percent: 20, color: 'bg-purple-600', textColor: 'text-purple-600' },
  ];

  return (
    <div className="px-5 mt-4">
      <div className="bg-white rounded-2xl p-5 border border-slate-200/90 shadow-soft">
        {/* Header */}
        <div className="flex items-center justify-between">
          <h3 className="text-lg font-bold text-slate-900 tracking-tight">Allocation</h3>
          <ChevronRight className="w-5 h-5 text-slate-400" />
        </div>

        {/* Multi-color Segmented Progress Bar */}
        <div className="flex w-full h-3 rounded-full overflow-hidden gap-1 mt-4">
          <div className="bg-blue-600 h-full rounded-sm" style={{ width: '55%' }} title="Crypto 55%" />
          <div className="bg-orange-500 h-full rounded-sm" style={{ width: '25%' }} title="Staked 25%" />
          <div className="bg-purple-600 h-full rounded-sm" style={{ width: '20%' }} title="DeFi 20%" />
        </div>

        {/* Categories Legend List */}
        <div className="mt-4 space-y-3">
          {categories.map((cat) => (
            <div key={cat.title} className="flex items-center justify-between">
              <div className="flex items-center space-x-2.5">
                <span className={`w-2.5 h-2.5 rounded-sm ${cat.color}`} />
                <span className="text-sm font-semibold text-slate-800">{cat.title}</span>
              </div>
              <span className="text-xs font-medium text-slate-500">{cat.count}</span>
            </div>
          ))}
        </div>

        {/* Expandable Holdings Detail List */}
        {isExpanded && (
          <div className="mt-5 pt-4 border-t border-slate-100 space-y-3 animate-in fade-in duration-200">
            <div className="text-xs font-bold text-slate-400 uppercase tracking-wider mb-2">Your Holdings</div>
            {holdings.map((h) => {
              const isProfit = h.unrealizedProfit >= 0;
              return (
                <div
                  key={h.coin.symbol}
                  onClick={() => onSelectCoin && onSelectCoin(h.coin.symbol)}
                  className="flex items-center justify-between p-2 rounded-xl hover:bg-slate-50 transition cursor-pointer"
                >
                  <div className="flex items-center space-x-3">
                    <CoinIconBadge symbol={h.coin.symbol} size="sm" />
                    <div>
                      <div className="text-sm font-bold text-slate-900">{h.coin.name}</div>
                      <div className="text-xs text-slate-500">
                        {h.amount} {h.coin.symbol}
                      </div>
                    </div>
                  </div>

                  <div className="text-right">
                    <div className="text-sm font-bold text-slate-900">
                      {formatPrice(h.currentValue, currency)}
                    </div>
                    <div className={`text-xs font-semibold ${isProfit ? 'text-emerald-600' : 'text-rose-600'}`}>
                      {isProfit ? '+' : ''}
                      {h.unrealizedProfitPercent.toFixed(1)}%
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        )}

        {/* More / Less Toggle Button */}
        <button
          onClick={() => setIsExpanded(!isExpanded)}
          className="w-full flex items-center justify-center space-x-1 mt-4 text-xs font-bold text-blue-600 hover:text-blue-700 py-1 transition"
        >
          <span>{isExpanded ? 'Less' : 'More'}</span>
          {isExpanded ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
        </button>
      </div>
    </div>
  );
};
