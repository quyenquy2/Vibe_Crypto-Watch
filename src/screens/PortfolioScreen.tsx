import React, { useState } from 'react';
import { PortfolioHolding } from '../types';
import { InteractiveChart } from '../components/InteractiveChart';
import { AllocationSection } from '../components/AllocationSection';
import {
  WEEKLY_PRICE_POINTS,
  MONTHLY_PRICE_POINTS,
  YEARLY_PRICE_POINTS,
  formatPrice,
} from '../services/cryptoService';

interface PortfolioScreenProps {
  holdings: PortfolioHolding[];
  onSelectCoinSymbol: (symbol: string) => void;
  currency: string;
  isBalanceVisible: boolean;
}

export const PortfolioScreen: React.FC<PortfolioScreenProps> = ({
  holdings,
  onSelectCoinSymbol,
  currency,
  isBalanceVisible,
}) => {
  const [timeframe, setTimeframe] = useState<'Weekly' | 'Monthly' | 'Yearly'>('Weekly');

  const totalAssets = 24983.0;
  const changePercent = 8.7;

  const getPoints = () => {
    switch (timeframe) {
      case 'Weekly':
        return WEEKLY_PRICE_POINTS;
      case 'Monthly':
        return MONTHLY_PRICE_POINTS;
      case 'Yearly':
        return YEARLY_PRICE_POINTS;
    }
  };

  return (
    <div className="space-y-4 pb-24">
      {/* Portfolio Total Header & Timeframe Tabs */}
      <div className="px-5 pt-2">
        <div className="bg-white rounded-3xl p-5 border border-slate-200/90 shadow-soft">
          <div className="flex items-center justify-between">
            <div>
              <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Total Assets</span>
              <div className="text-2xl font-black text-slate-900 tracking-tight mt-0.5">
                {isBalanceVisible ? formatPrice(totalAssets, currency) : '••••••••'}
              </div>
              <div className="flex items-center space-x-1.5 mt-0.5">
                <span className="text-xs font-bold text-emerald-600">+{changePercent}%</span>
                <span className="text-xs text-slate-400">vs last period</span>
              </div>
            </div>

            {/* Timeframe selector pill */}
            <div className="flex bg-slate-100 p-1 rounded-2xl">
              {(['Weekly', 'Monthly', 'Yearly'] as const).map((tf) => (
                <button
                  key={tf}
                  onClick={() => setTimeframe(tf)}
                  className={`px-3 py-1.5 rounded-xl text-xs font-bold transition ${
                    timeframe === tf
                      ? 'bg-white text-slate-900 shadow-sm'
                      : 'text-slate-500 hover:text-slate-800'
                  }`}
                >
                  {tf}
                </button>
              ))}
            </div>
          </div>

          {/* Interactive Chart */}
          <div className="mt-4 pt-2 border-t border-slate-100">
            <InteractiveChart
              points={getPoints()}
              currency={currency}
              height={170}
              showLabels={true}
            />
          </div>
        </div>
      </div>

      {/* Allocation Breakdown */}
      <AllocationSection
        holdings={holdings}
        currency={currency}
        onSelectCoin={onSelectCoinSymbol}
      />
    </div>
  );
};
