import React, { useEffect, useState, useRef } from 'react';
import { Star } from 'lucide-react';
import { Coin } from '../types';
import { CoinIconBadge } from './CoinIconBadge';
import { formatPrice } from '../services/cryptoService';

interface CoinListItemProps {
  coin: Coin;
  onClick: () => void;
  onToggleFavorite: (e: React.MouseEvent) => void;
  currency?: string;
}

export const CoinListItem: React.FC<CoinListItemProps> = ({
  coin,
  onClick,
  onToggleFavorite,
  currency = 'USD',
}) => {
  const [flashClass, setFlashClass] = useState<string>('');
  const prevPriceRef = useRef<number>(coin.price);

  useEffect(() => {
    if (prevPriceRef.current !== coin.price) {
      if (coin.price > prevPriceRef.current) {
        setFlashClass('animate-flash-green');
      } else if (coin.price < prevPriceRef.current) {
        setFlashClass('animate-flash-red');
      }
      prevPriceRef.current = coin.price;

      const timer = setTimeout(() => {
        setFlashClass('');
      }, 800);
      return () => clearTimeout(timer);
    }
  }, [coin.price]);

  const isPositive = coin.priceChange24h >= 0;

  return (
    <div
      onClick={onClick}
      className={`flex items-center justify-between px-5 py-3.5 hover:bg-slate-100/60 rounded-2xl cursor-pointer transition-colors ${flashClass}`}
    >
      {/* Left info */}
      <div className="flex items-center space-x-3.5 min-w-0">
        <CoinIconBadge symbol={coin.symbol} size="md" />
        <div className="min-w-0">
          <div className="text-base font-bold text-slate-900 truncate tracking-tight">
            {coin.name}
          </div>
          <div className="text-xs font-semibold text-slate-400">
            {coin.symbol}
          </div>
        </div>
      </div>

      {/* Right pricing & actions */}
      <div className="flex items-center space-x-3">
        <div className="text-right">
          <div className="text-base font-extrabold text-slate-900 tracking-tight">
            {formatPrice(coin.price, currency)}
          </div>
          <div
            className={`text-xs font-bold ${
              isPositive ? 'text-emerald-600' : 'text-rose-600'
            }`}
          >
            {isPositive ? '+' : ''}
            {coin.priceChange24h.toFixed(1)}%
          </div>
        </div>

        {/* Favorite Star Button */}
        <button
          onClick={(e) => {
            e.stopPropagation();
            onToggleFavorite(e);
          }}
          className="p-1.5 rounded-full hover:bg-slate-200/50 text-slate-300 hover:text-amber-400 transition"
          aria-label={coin.isFavorite ? 'Remove favorite' : 'Add to favorites'}
        >
          <Star
            className={`w-4 h-4 ${
              coin.isFavorite
                ? 'fill-amber-400 text-amber-400'
                : 'text-slate-300'
            }`}
          />
        </button>
      </div>
    </div>
  );
};
