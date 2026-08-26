import React from 'react';

interface CoinIconBadgeProps {
  symbol: string;
  size?: 'sm' | 'md' | 'lg';
  className?: string;
}

export const CoinIconBadge: React.FC<CoinIconBadgeProps> = ({ symbol, size = 'md', className = '' }) => {
  const getBadgeConfig = (sym: string) => {
    switch (sym.toUpperCase()) {
      case 'BTC':
        return { bg: 'bg-orange-50 text-orange-600 border-orange-200', symbolChar: '₿' };
      case 'ETH':
        return { bg: 'bg-blue-50 text-blue-600 border-blue-200', symbolChar: 'Ξ' };
      case 'SOL':
        return { bg: 'bg-purple-50 text-purple-600 border-purple-200', symbolChar: '◎' };
      case 'BNB':
        return { bg: 'bg-yellow-50 text-yellow-700 border-yellow-200', symbolChar: '◆' };
      case 'ADA':
        return { bg: 'bg-sky-50 text-sky-600 border-sky-200', symbolChar: '₳' };
      case 'XRP':
        return { bg: 'bg-slate-100 text-slate-700 border-slate-300', symbolChar: '✕' };
      case 'DOGE':
        return { bg: 'bg-amber-50 text-amber-600 border-amber-200', symbolChar: 'Ð' };
      case 'USDT':
        return { bg: 'bg-emerald-50 text-emerald-600 border-emerald-200', symbolChar: '₮' };
      case 'AVAX':
        return { bg: 'bg-red-50 text-red-600 border-red-200', symbolChar: '▲' };
      case 'LINK':
        return { bg: 'bg-indigo-50 text-indigo-600 border-indigo-200', symbolChar: '⬡' };
      case 'DOT':
        return { bg: 'bg-pink-50 text-pink-600 border-pink-200', symbolChar: '●' };
      case 'UNI':
        return { bg: 'bg-rose-50 text-rose-600 border-rose-200', symbolChar: '🦄' };
      default:
        return { bg: 'bg-slate-100 text-slate-800 border-slate-200', symbolChar: sym.slice(0, 1) };
    }
  };

  const config = getBadgeConfig(symbol);
  const sizeClasses = {
    sm: 'w-8 h-8 text-xs',
    md: 'w-10 h-10 text-base',
    lg: 'w-12 h-12 text-xl',
  }[size];

  return (
    <div
      className={`rounded-full flex items-center justify-center font-bold border ${config.bg} ${sizeClasses} ${className} shadow-sm shrink-0`}
    >
      {config.symbolChar}
    </div>
  );
};
