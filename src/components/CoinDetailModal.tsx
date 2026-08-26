import React, { useState } from 'react';
import { X, Star, TrendingUp, TrendingDown, ArrowDownLeft, ArrowUpRight, ShieldCheck, Activity } from 'lucide-react';
import { Coin, PricePoint, TimeFrame } from '../types';
import { CoinIconBadge } from './CoinIconBadge';
import { InteractiveChart } from './InteractiveChart';
import { formatPrice } from '../services/cryptoService';

interface CoinDetailModalProps {
  coin: Coin | null;
  onClose: () => void;
  onToggleFavorite: (symbol: string) => void;
  onBuy?: (coin: Coin) => void;
  onSell?: (coin: Coin) => void;
  currency?: string;
}

export const CoinDetailModal: React.FC<CoinDetailModalProps> = ({
  coin,
  onClose,
  onToggleFavorite,
  onBuy,
  onSell,
  currency = 'USD',
}) => {
  const [selectedTimeframe, setSelectedTimeframe] = useState<TimeFrame>('1W');

  if (!coin) return null;

  const isPositive = coin.priceChange24h >= 0;

  // Generate dynamic chart points based on timeframe
  const generateChartPoints = (tf: TimeFrame): PricePoint[] => {
    const base = coin.price;
    switch (tf) {
      case '1H':
        return [
          { timestamp: 1, label: '00m', price: base * 0.996 },
          { timestamp: 2, label: '15m', price: base * 0.998 },
          { timestamp: 3, label: '30m', price: base * 1.002 },
          { timestamp: 4, label: '45m', price: base * 0.999 },
          { timestamp: 5, label: 'Now', price: base },
        ];
      case '24H':
        return [
          { timestamp: 1, label: '00:00', price: coin.low24h },
          { timestamp: 2, label: '06:00', price: base * 0.98 },
          { timestamp: 3, label: '12:00', price: coin.high24h },
          { timestamp: 4, label: '18:00', price: base * 0.995 },
          { timestamp: 5, label: 'Now', price: base },
        ];
      case '1W':
        return [
          { timestamp: 1, label: 'Mon', price: coin.history7d[0] || base * 0.94 },
          { timestamp: 2, label: 'Tue', price: coin.history7d[1] || base * 0.96 },
          { timestamp: 3, label: 'Wed', price: coin.history7d[2] || base * 0.95 },
          { timestamp: 4, label: 'Thu', price: coin.history7d[3] || base * 0.98 },
          { timestamp: 5, label: 'Fri', price: coin.history7d[4] || base * 0.99 },
          { timestamp: 6, label: 'Sat', price: coin.history7d[5] || base * 0.97 },
          { timestamp: 7, label: 'Sun', price: base },
        ];
      case '1M':
        return [
          { timestamp: 1, label: 'W1', price: base * 0.88 },
          { timestamp: 2, label: 'W2', price: base * 0.92 },
          { timestamp: 3, label: 'W3', price: base * 0.96 },
          { timestamp: 4, label: 'W4', price: base * 0.99 },
          { timestamp: 5, label: 'Now', price: base },
        ];
      case '1Y':
        return [
          { timestamp: 1, label: 'Q1', price: base * 0.65 },
          { timestamp: 2, label: 'Q2', price: base * 0.78 },
          { timestamp: 3, label: 'Q3', price: base * 0.85 },
          { timestamp: 4, label: 'Q4', price: base * 0.94 },
          { timestamp: 5, label: 'Now', price: base },
        ];
      case 'ALL':
        return [
          { timestamp: 1, label: '2020', price: base * 0.15 },
          { timestamp: 2, label: '2022', price: base * 0.45 },
          { timestamp: 3, label: '2023', price: base * 0.70 },
          { timestamp: 4, label: '2024', price: coin.allTimeHigh },
          { timestamp: 5, label: 'Now', price: base },
        ];
    }
  };

  const chartPoints = generateChartPoints(selectedTimeframe);

  return (
    <div className="fixed inset-0 z-50 bg-slate-900/60 backdrop-blur-sm flex items-end sm:items-center justify-center p-0 sm:p-4 animate-in fade-in">
      <div
        className="bg-white w-full max-w-lg rounded-t-3xl sm:rounded-3xl max-h-[92vh] flex flex-col shadow-2xl overflow-hidden animate-in slide-in-from-bottom sm:zoom-in-95 duration-200"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Top Header */}
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100 bg-slate-50/50">
          <div className="flex items-center space-x-3">
            <CoinIconBadge symbol={coin.symbol} size="md" />
            <div>
              <h3 className="text-lg font-black text-slate-900 leading-tight">{coin.name}</h3>
              <span className="text-xs font-bold text-slate-400">{coin.symbol} • {coin.category}</span>
            </div>
          </div>

          <div className="flex items-center space-x-1.5">
            <button
              onClick={() => onToggleFavorite(coin.symbol)}
              className="p-2 rounded-full hover:bg-slate-100 text-slate-400 hover:text-amber-400 transition"
              aria-label="Favorite"
            >
              <Star className={`w-5 h-5 ${coin.isFavorite ? 'fill-amber-400 text-amber-400' : ''}`} />
            </button>
            <button
              onClick={onClose}
              className="p-2 rounded-full hover:bg-slate-100 text-slate-500 hover:text-slate-900 transition"
              aria-label="Close"
            >
              <X className="w-5 h-5" />
            </button>
          </div>
        </div>

        {/* Scrollable Content */}
        <div className="overflow-y-auto p-6 space-y-6 flex-1">
          {/* Price Overview */}
          <div>
            <div className="text-3xl font-black text-slate-900 tracking-tight">
              {formatPrice(coin.price, currency)}
            </div>
            <div className="flex items-center space-x-2 mt-1">
              <span
                className={`inline-flex items-center text-xs font-bold px-2 py-0.5 rounded-full ${
                  isPositive ? 'bg-emerald-50 text-emerald-600' : 'bg-rose-50 text-rose-600'
                }`}
              >
                {isPositive ? <TrendingUp className="w-3.5 h-3.5 mr-1" /> : <TrendingDown className="w-3.5 h-3.5 mr-1" />}
                {isPositive ? '+' : ''}{coin.priceChange24h.toFixed(2)}% (24h)
              </span>
              <span className="text-xs text-slate-400 font-medium">Real-time Binance feed</span>
            </div>
          </div>

          {/* Timeframe Chips */}
          <div className="flex items-center justify-between bg-slate-100 p-1 rounded-2xl">
            {(['1H', '24H', '1W', '1M', '1Y', 'ALL'] as TimeFrame[]).map((tf) => (
              <button
                key={tf}
                onClick={() => setSelectedTimeframe(tf)}
                className={`px-3 py-1.5 text-xs font-bold rounded-xl transition ${
                  selectedTimeframe === tf
                    ? 'bg-white text-slate-900 shadow-sm'
                    : 'text-slate-500 hover:text-slate-900'
                }`}
              >
                {tf}
              </button>
            ))}
          </div>

          {/* Interactive Chart */}
          <div className="bg-slate-50/50 rounded-2xl p-3 border border-slate-100">
            <InteractiveChart points={chartPoints} currency={currency} height={180} />
          </div>

          {/* Key Statistics Grid */}
          <div>
            <h4 className="text-xs font-bold uppercase tracking-wider text-slate-400 mb-3 flex items-center">
              <Activity className="w-3.5 h-3.5 mr-1 text-slate-500" /> Market Statistics
            </h4>
            <div className="grid grid-cols-2 gap-3">
              <div className="bg-slate-50 p-3.5 rounded-2xl border border-slate-100">
                <div className="text-xs text-slate-500 font-medium">Market Cap</div>
                <div className="text-sm font-bold text-slate-900 mt-0.5">
                  ${(coin.marketCap / 1e9).toFixed(2)}B
                </div>
              </div>
              <div className="bg-slate-50 p-3.5 rounded-2xl border border-slate-100">
                <div className="text-xs text-slate-500 font-medium">24h Volume</div>
                <div className="text-sm font-bold text-slate-900 mt-0.5">
                  ${(coin.volume24h / 1e6).toFixed(1)}M
                </div>
              </div>
              <div className="bg-slate-50 p-3.5 rounded-2xl border border-slate-100">
                <div className="text-xs text-slate-500 font-medium">24h High / Low</div>
                <div className="text-sm font-bold text-slate-900 mt-0.5">
                  {formatPrice(coin.high24h, currency)} / {formatPrice(coin.low24h, currency)}
                </div>
              </div>
              <div className="bg-slate-50 p-3.5 rounded-2xl border border-slate-100">
                <div className="text-xs text-slate-500 font-medium">All-Time High (ATH)</div>
                <div className="text-sm font-bold text-slate-900 mt-0.5">
                  {formatPrice(coin.allTimeHigh, currency)}
                </div>
              </div>
            </div>
          </div>

          {/* About section */}
          {coin.description && (
            <div>
              <h4 className="text-xs font-bold uppercase tracking-wider text-slate-400 mb-2 flex items-center">
                <ShieldCheck className="w-3.5 h-3.5 mr-1 text-slate-500" /> About {coin.name}
              </h4>
              <p className="text-xs leading-relaxed text-slate-600 bg-slate-50 p-4 rounded-2xl border border-slate-100">
                {coin.description}
              </p>
            </div>
          )}
        </div>

        {/* Action Bottom Bar */}
        <div className="p-4 border-t border-slate-100 bg-white grid grid-cols-2 gap-3">
          <button
            onClick={() => onSell && onSell(coin)}
            className="flex items-center justify-center space-x-2 py-3 rounded-2xl border border-slate-200 text-slate-800 font-bold text-sm hover:bg-slate-50 active:scale-[0.98] transition"
          >
            <ArrowUpRight className="w-4 h-4 text-rose-500" />
            <span>Sell {coin.symbol}</span>
          </button>
          <button
            onClick={() => onBuy && onBuy(coin)}
            className="flex items-center justify-center space-x-2 py-3 rounded-2xl bg-slate-900 text-white font-bold text-sm hover:bg-slate-800 shadow-md shadow-slate-900/10 active:scale-[0.98] transition"
          >
            <ArrowDownLeft className="w-4 h-4 text-emerald-400" />
            <span>Buy {coin.symbol}</span>
          </button>
        </div>
      </div>
    </div>
  );
};
