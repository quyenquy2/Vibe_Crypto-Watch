import React, { useState } from 'react';
import { Search, ArrowUpDown, TrendingUp } from 'lucide-react';
import { Coin } from '../types';
import { CoinIconBadge } from '../components/CoinIconBadge';
import { CoinListItem } from '../components/CoinListItem';
import { formatPrice } from '../services/cryptoService';

interface MarketScreenProps {
  coins: Coin[];
  onSelectCoin: (coin: Coin) => void;
  onToggleFavorite: (symbol: string) => void;
  currency: string;
}

export const MarketScreen: React.FC<MarketScreenProps> = ({
  coins,
  onSelectCoin,
  onToggleFavorite,
  currency,
}) => {
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('All');
  const [sortBy, setSortBy] = useState<'marketCap' | 'priceChange' | 'priceDesc' | 'priceAsc'>('marketCap');

  const categories = ['All', 'Layer 1', 'DeFi', 'Payment', 'Meme', 'Stablecoin'];

  // Top Movers: sorted by absolute 24h change
  const topMovers = [...coins].sort((a, b) => Math.abs(b.priceChange24h) - Math.abs(a.priceChange24h)).slice(0, 5);

  const filteredCoins = coins
    .filter((c) => {
      const matchesSearch = c.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
        c.symbol.toLowerCase().includes(searchQuery.toLowerCase());
      const matchesCategory = selectedCategory === 'All' || c.category === selectedCategory;
      return matchesSearch && matchesCategory;
    })
    .sort((a, b) => {
      if (sortBy === 'marketCap') return b.marketCap - a.marketCap;
      if (sortBy === 'priceChange') return b.priceChange24h - a.priceChange24h;
      if (sortBy === 'priceDesc') return b.price - a.price;
      if (sortBy === 'priceAsc') return a.price - b.price;
      return 0;
    });

  return (
    <div className="space-y-4 pb-24">
      {/* Search & Sort Bar */}
      <div className="px-5 pt-2 space-y-3">
        <div className="relative">
          <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-3.5" />
          <input
            type="text"
            placeholder="Search coin, token, symbol..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="w-full bg-white border border-slate-200/90 rounded-2xl pl-10 pr-4 py-2.5 text-xs font-semibold text-slate-900 placeholder:text-slate-400 shadow-soft focus:outline-none focus:ring-2 focus:ring-slate-900"
          />
        </div>

        {/* Categories */}
        <div className="flex items-center space-x-2 overflow-x-auto no-scrollbar py-1">
          {categories.map((cat) => {
            const isSelected = selectedCategory === cat;
            return (
              <button
                key={cat}
                onClick={() => setSelectedCategory(cat)}
                className={`px-3.5 py-1.5 rounded-full text-xs font-bold whitespace-nowrap transition-all shadow-sm ${
                  isSelected
                    ? 'bg-slate-900 text-white'
                    : 'bg-white text-slate-600 border border-slate-200/80 hover:bg-slate-50'
                }`}
              >
                {cat}
              </button>
            );
          })}
        </div>
      </div>

      {/* Top Movers Section */}
      <div className="pt-1">
        <div className="px-5 flex items-center justify-between mb-2.5">
          <div className="flex items-center space-x-1.5">
            <TrendingUp className="w-4 h-4 text-orange-500" />
            <h3 className="text-base font-bold text-slate-900">Top Movers</h3>
          </div>
          <span className="text-xs text-slate-400 font-medium">Live volatility</span>
        </div>

        <div className="flex space-x-3 px-5 overflow-x-auto no-scrollbar py-1">
          {topMovers.map((coin) => {
            const isPositive = coin.priceChange24h >= 0;
            return (
              <div
                key={coin.symbol}
                onClick={() => onSelectCoin(coin)}
                className="bg-white border border-slate-200/80 rounded-2xl p-3.5 w-36 shrink-0 shadow-soft hover:shadow-md cursor-pointer transition"
              >
                <CoinIconBadge symbol={coin.symbol} size="sm" />
                <div className="text-xs font-bold text-slate-900 truncate mt-2">{coin.name}</div>
                <div className="text-sm font-extrabold text-slate-900 mt-1">
                  {formatPrice(coin.price, currency)}
                </div>
                <div className={`text-xs font-bold mt-0.5 ${isPositive ? 'text-emerald-600' : 'text-rose-600'}`}>
                  {isPositive ? '+' : ''}{coin.priceChange24h.toFixed(1)}%
                </div>
              </div>
            );
          })}
        </div>
      </div>

      {/* Market Tokens List Header */}
      <div className="px-5 pt-2 flex items-center justify-between">
        <h3 className="text-base font-bold text-slate-900">All Cryptocurrencies</h3>

        <div className="flex items-center space-x-1 bg-white border border-slate-200/80 rounded-xl px-2.5 py-1 shadow-sm">
          <ArrowUpDown className="w-3.5 h-3.5 text-slate-400" />
          <select
            value={sortBy}
            onChange={(e) => setSortBy(e.target.value as any)}
            className="bg-transparent text-xs font-bold text-slate-700 border-none focus:outline-none cursor-pointer"
          >
            <option value="marketCap">Market Cap</option>
            <option value="priceChange">24h Gainers</option>
            <option value="priceDesc">Price: High to Low</option>
            <option value="priceAsc">Price: Low to High</option>
          </select>
        </div>
      </div>

      {/* Coins List */}
      <div className="divide-y divide-slate-100/60 px-1">
        {filteredCoins.map((coin) => (
          <CoinListItem
            key={coin.symbol}
            coin={coin}
            currency={currency}
            onClick={() => onSelectCoin(coin)}
            onToggleFavorite={() => onToggleFavorite(coin.symbol)}
          />
        ))}
      </div>
    </div>
  );
};
