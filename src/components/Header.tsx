import React, { useState } from 'react';
import { Bell, Eye, EyeOff, ChevronDown, RefreshCw, Wifi, WifiOff, AlertCircle } from 'lucide-react';
import { ConnectionState, CurrencyCode } from '../types';
import { CURRENCY_RATES } from '../services/cryptoService';

interface HeaderProps {
  title: string;
  isBalanceVisible: boolean;
  onToggleBalanceVisibility: () => void;
  connectionState: ConnectionState;
  onReconnect: () => void;
  selectedCurrency: CurrencyCode;
  onSelectCurrency: (currency: CurrencyCode) => void;
  totalBalance?: number;
  changePercent?: number;
  showBalanceCard?: boolean;
}

export const Header: React.FC<HeaderProps> = ({
  title,
  isBalanceVisible,
  onToggleBalanceVisibility,
  connectionState,
  onReconnect,
  selectedCurrency,
  onSelectCurrency,
  totalBalance = 24983.00,
  changePercent = 12.7,
  showBalanceCard = true,
}) => {
  const [showCurrencyDropdown, setShowCurrencyDropdown] = useState(false);
  const [showNotifications, setShowNotifications] = useState(false);

  const getConnectionStatus = () => {
    switch (connectionState) {
      case 'connected':
        return { color: 'bg-emerald-500', text: 'Live WebSocket', icon: Wifi };
      case 'connecting':
        return { color: 'bg-amber-500 animate-pulse', text: 'Connecting...', icon: RefreshCw };
      case 'reconnecting':
        return { color: 'bg-amber-500 animate-spin', text: 'Reconnecting...', icon: RefreshCw };
      case 'disconnected':
        return { color: 'bg-slate-400', text: 'Offline (tap)', icon: WifiOff };
      case 'error':
        return { color: 'bg-rose-500', text: 'Retry Live', icon: AlertCircle };
    }
  };

  const status = getConnectionStatus();
  const currentRate = CURRENCY_RATES[selectedCurrency];
  const convertedBalance = totalBalance * currentRate.rate;

  const formattedBalance = isBalanceVisible
    ? selectedCurrency === 'VND' || selectedCurrency === 'JPY'
      ? `${currentRate.symbol}${Math.round(convertedBalance).toLocaleString()}`
      : `${currentRate.symbol}${convertedBalance.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`
    : '••••••••';

  return (
    <header className="bg-gradient-to-b from-[#E0F2FE]/70 via-[#F0F9FF]/40 to-[#F8FAFC] pt-4 pb-2 px-5 sticky top-0 z-30 backdrop-blur-md">
      {/* Top Bar */}
      <div className="flex items-center justify-between">
        <div>
          <div className="flex items-center space-x-2">
            <h1 className="text-2xl font-black text-slate-900 tracking-tight">{title}</h1>
          </div>

          {/* Connection Status pill */}
          <button
            onClick={onReconnect}
            title="Click to reconnect live WebSocket stream"
            className="flex items-center space-x-1.5 mt-0.5 group text-left transition-opacity hover:opacity-80"
          >
            <span className={`w-2 h-2 rounded-full ${status.color} shadow-sm`} />
            <span className="text-[11px] font-medium text-slate-500 group-hover:text-slate-700">
              {status.text}
            </span>
          </button>
        </div>

        {/* Action icons */}
        <div className="flex items-center space-x-2.5">
          {/* Notification Button */}
          <div className="relative">
            <button
              onClick={() => setShowNotifications(!showNotifications)}
              className="w-10 h-10 rounded-full bg-white/90 shadow-sm border border-slate-200/80 flex items-center justify-center text-slate-700 hover:bg-slate-50 transition-colors"
              aria-label="Notifications"
            >
              <Bell className="w-5 h-5" />
              <span className="absolute top-2 right-2 w-2 h-2 bg-rose-500 rounded-full ring-2 ring-white" />
            </button>

            {showNotifications && (
              <div className="absolute right-0 mt-2 w-72 bg-white rounded-2xl shadow-xl border border-slate-200 p-3 z-50 animate-in fade-in zoom-in-95">
                <div className="flex items-center justify-between pb-2 border-b border-slate-100">
                  <span className="text-xs font-bold text-slate-800 uppercase tracking-wider">Alerts & News</span>
                  <span className="text-[10px] bg-blue-100 text-blue-700 px-1.5 py-0.5 rounded-full font-semibold">2 New</span>
                </div>
                <div className="space-y-2 mt-2">
                  <div className="p-2 rounded-xl bg-slate-50 hover:bg-blue-50/50 transition cursor-pointer">
                    <p className="text-xs font-semibold text-slate-900">Bitcoin crossed $64,500 🚀</p>
                    <p className="text-[10px] text-slate-500 mt-0.5">24h volume spiked by 14.2%</p>
                  </div>
                  <div className="p-2 rounded-xl bg-slate-50 hover:bg-blue-50/50 transition cursor-pointer">
                    <p className="text-xs font-semibold text-slate-900">Live WebSocket Connected</p>
                    <p className="text-[10px] text-slate-500 mt-0.5">Subscribed to real-time Binance tickers</p>
                  </div>
                </div>
              </div>
            )}
          </div>

          {/* Toggle Balance Visibility Button */}
          <button
            onClick={onToggleBalanceVisibility}
            className="w-10 h-10 rounded-full bg-white/90 shadow-sm border border-slate-200/80 flex items-center justify-center text-slate-700 hover:bg-slate-50 transition-colors"
            aria-label={isBalanceVisible ? "Hide balance" : "Show balance"}
          >
            {isBalanceVisible ? <Eye className="w-5 h-5" /> : <EyeOff className="w-5 h-5 text-slate-400" />}
          </button>

          {/* User Profile Avatar */}
          <div className="w-10 h-10 rounded-full bg-gradient-to-tr from-indigo-600 to-pink-500 flex items-center justify-center text-white font-bold text-sm shadow-md ring-2 ring-white">
            RQ
          </div>
        </div>
      </div>

      {/* Balance & Currency Picker Section */}
      {showBalanceCard && (
        <div className="mt-4 flex items-center justify-between">
          <div>
            <div className="text-3xl font-extrabold text-slate-900 tracking-tight">
              {formattedBalance}
            </div>
            <div className="flex items-center space-x-1.5 mt-0.5">
              <span className={`text-sm font-bold ${changePercent >= 0 ? 'text-emerald-600' : 'text-rose-600'}`}>
                {changePercent >= 0 ? `+${changePercent.toFixed(1)}%` : `${changePercent.toFixed(1)}%`}
              </span>
              <span className="text-sm font-medium text-slate-500">Last 24 hours</span>
            </div>
          </div>

          {/* Currency Dropdown Selector */}
          <div className="relative">
            <button
              onClick={() => setShowCurrencyDropdown(!showCurrencyDropdown)}
              className="flex items-center space-x-1.5 bg-white/90 border border-slate-200/80 rounded-full px-3 py-1.5 shadow-sm text-slate-800 hover:bg-slate-50 transition"
            >
              <span className="text-sm">{currentRate.flag}</span>
              <span className="text-xs font-bold">{selectedCurrency}</span>
              <ChevronDown className="w-3.5 h-3.5 text-slate-400" />
            </button>

            {showCurrencyDropdown && (
              <div className="absolute right-0 mt-2 w-32 bg-white rounded-2xl shadow-xl border border-slate-200 p-1.5 z-50">
                {(['USD', 'EUR', 'GBP', 'JPY', 'VND'] as CurrencyCode[]).map((curr) => (
                  <button
                    key={curr}
                    onClick={() => {
                      onSelectCurrency(curr);
                      setShowCurrencyDropdown(false);
                    }}
                    className={`w-full flex items-center space-x-2 px-3 py-1.5 text-xs font-semibold rounded-xl transition ${
                      selectedCurrency === curr
                        ? 'bg-slate-900 text-white'
                        : 'text-slate-700 hover:bg-slate-100'
                    }`}
                  >
                    <span>{CURRENCY_RATES[curr].flag}</span>
                    <span>{curr}</span>
                  </button>
                ))}
              </div>
            )}
          </div>
        </div>
      )}
    </header>
  );
};
