import React from 'react';
import { Star, PlusCircle } from 'lucide-react';
import { Coin } from '../types';
import { CoinListItem } from '../components/CoinListItem';

interface FavoritesScreenProps {
  coins: Coin[];
  onSelectCoin: (coin: Coin) => void;
  onToggleFavorite: (symbol: string) => void;
  onGoToMarket: () => void;
  currency: string;
}

export const FavoritesScreen: React.FC<FavoritesScreenProps> = ({
  coins,
  onSelectCoin,
  onToggleFavorite,
  onGoToMarket,
  currency,
}) => {
  const favoriteCoins = coins.filter((c) => c.isFavorite);

  return (
    <div className="space-y-4 pb-24 px-1 pt-2">
      {favoriteCoins.length > 0 ? (
        <div className="divide-y divide-slate-100/60">
          <div className="px-5 py-2 flex items-center justify-between">
            <span className="text-xs font-bold text-slate-400 uppercase tracking-wider">
              {favoriteCoins.length} Tracked Assets
            </span>
            <button
              onClick={onGoToMarket}
              className="text-xs font-bold text-blue-600 hover:text-blue-700 flex items-center space-x-1"
            >
              <PlusCircle className="w-3.5 h-3.5" />
              <span>Add More</span>
            </button>
          </div>

          {favoriteCoins.map((coin) => (
            <CoinListItem
              key={coin.symbol}
              coin={coin}
              currency={currency}
              onClick={() => onSelectCoin(coin)}
              onToggleFavorite={() => onToggleFavorite(coin.symbol)}
            />
          ))}
        </div>
      ) : (
        <div className="px-5 py-16 flex flex-col items-center justify-center text-center space-y-3">
          <div className="w-16 h-16 rounded-full bg-amber-50 text-amber-500 flex items-center justify-center">
            <Star className="w-8 h-8 fill-amber-400" />
          </div>
          <h3 className="text-lg font-bold text-slate-900">No Favorites Yet</h3>
          <p className="text-xs text-slate-500 max-w-xs">
            Star your favorite crypto assets on the Home or Market screens to track them easily in one place.
          </p>
          <button
            onClick={onGoToMarket}
            className="px-5 py-2.5 bg-slate-900 text-white rounded-2xl text-xs font-bold hover:bg-slate-800 transition shadow-md shadow-slate-900/10"
          >
            Explore Market
          </button>
        </div>
      )}
    </div>
  );
};
