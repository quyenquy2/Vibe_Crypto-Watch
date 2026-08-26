import React from 'react';
import { Wallet, Shield, ChevronRight } from 'lucide-react';
import { formatPrice } from '../services/cryptoService';

interface AccountCardsProps {
  onViewAccounts?: () => void;
  currency?: string;
  isBalanceVisible?: boolean;
}

export const AccountCards: React.FC<AccountCardsProps> = ({
  onViewAccounts,
  currency = 'USD',
  isBalanceVisible = true,
}) => {
  const mainWalletBalance = 269847.09;
  const defiVaultBalance = 12732.09;

  return (
    <div className="px-5 mt-2">
      {/* Section Title */}
      <div
        onClick={onViewAccounts}
        className="flex items-center justify-between cursor-pointer group mb-3"
      >
        <h2 className="text-lg font-bold text-slate-900 tracking-tight">Account</h2>
        <ChevronRight className="w-5 h-5 text-slate-400 group-hover:text-slate-700 transition" />
      </div>

      {/* 2 Cards Grid */}
      <div className="grid grid-cols-2 gap-3.5">
        {/* Main Wallet Card */}
        <div className="bg-white rounded-2xl p-4 border border-slate-200/90 shadow-soft hover:shadow-md transition">
          <div className="w-10 h-10 rounded-full bg-slate-100 flex items-center justify-center text-slate-800 mb-3.5">
            <Wallet className="w-5 h-5" />
          </div>
          <div className="text-xs font-medium text-slate-500">Main Wallet</div>
          <div className="text-base font-bold text-slate-900 mt-1 tracking-tight truncate">
            {isBalanceVisible ? formatPrice(mainWalletBalance, currency) : '••••••••'}
          </div>
        </div>

        {/* DeFi Vault Card */}
        <div className="bg-white rounded-2xl p-4 border border-slate-200/90 shadow-soft hover:shadow-md transition">
          <div className="w-10 h-10 rounded-full bg-blue-50 flex items-center justify-center text-blue-600 mb-3.5">
            <Shield className="w-5 h-5" />
          </div>
          <div className="text-xs font-medium text-slate-500">DeFi Vault</div>
          <div className="text-base font-bold text-slate-900 mt-1 tracking-tight truncate">
            {isBalanceVisible ? formatPrice(defiVaultBalance, currency) : '••••••••'}
          </div>
        </div>
      </div>
    </div>
  );
};
