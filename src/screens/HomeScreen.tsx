import React, { useState } from 'react';
import { Coin, PortfolioHolding } from '../types';
import { QuickActions } from '../components/QuickActions';
import { AccountCards } from '../components/AccountCards';
import { CoinListItem } from '../components/CoinListItem';

interface HomeScreenProps {
  coins: Coin[];
  holdings: PortfolioHolding[];
  onSelectCoin: (coin: Coin) => void;
  onToggleFavorite: (symbol: string) => void;
  onDeposit: () => void;
  onSend: () => void;
  onSwap: () => void;
  onMore: () => void;
  currency: string;
  isBalanceVisible: boolean;
}

export const HomeScreen: React.FC<HomeScreenProps> = ({
  coins,
  onSelectCoin,
  onToggleFavorite,
  onDeposit,
  onSend,
  onSwap,
  onMore,
  currency,
  isBalanceVisible,
}) => {
  const [selectedFilter, setSelectedFilter] = useState<string>('All');

  const filterCategories = ['All', 'Top Gainers', 'Favorite', 'New Listing', '24h Volume'];

  // Filter coins based on category
  const filteredCoins = coins.filter((coin) => {
    switch (selectedFilter) {
      case 'Top Gainers':
        return coin.priceChange24h > 3.0;
      case 'Favorite':
        return coin.isFavorite;
      case 'New Listing':
        return ['SOL', 'AVAX', 'LINK', 'UNI'].includes(coin.symbol);
      case '24h Volume':
        return coin.volume24h > 1e9;
      default:
        return true;
    }
  });

  return (
    <div className="space-y-4 pb-24">
      {/* Quick Action Buttons */}
      <QuickActions
        onDeposit={onDeposit}
        onSend={onSend}
        onSwap={onSwap}
        onMore={onMore}
      />

      {/* Account Section */}
      <AccountCards currency={currency} isBalanceVisible={isBalanceVisible} />

      {/* Watchlist / Market Section */}
      <div className="pt-2">
        {/* Filter Chips Horizontal Scroll */}
        <div className="flex items-center space-x-2 px-5 overflow-x-auto no-scrollbar py-1">
          {filterCategories.map((cat) => {
            const isSelected = selectedFilter === cat;
            return (
              <button
                key={cat}
                onClick={() => setSelectedFilter(cat)}
                className={`px-4 py-1.5 rounded-full text-xs font-semibold whitespace-nowrap transition-all shadow-sm ${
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

        {/* Live Coin List */}
        <div className="mt-2 divide-y divide-slate-100/60 px-1">
          {filteredCoins.length > 0 ? (
            filteredCoins.map((coin) => (
              <CoinListItem
                key={coin.symbol}
                coin={coin}
                currency={currency}
                onClick={() => onSelectCoin(coin)}
                onToggleFavorite={() => onToggleFavorite(coin.symbol)}
              />
            ))
          ) : (
            <div className="py-12 text-center text-slate-400 text-sm">
              No assets found for {selectedFilter}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
