import React, { useState } from 'react';
import { X, ArrowDownLeft, ArrowUpRight, ArrowLeftRight, CheckCircle2, Copy, QrCode } from 'lucide-react';
import { Coin } from '../types';
import { CoinIconBadge } from './CoinIconBadge';
import { formatPrice } from '../services/cryptoService';

interface ModalBaseProps {
  isOpen: boolean;
  onClose: () => void;
  coins: Coin[];
  currency?: string;
  onSuccessTransaction?: (msg: string) => void;
}

export const DepositModal: React.FC<ModalBaseProps> = ({ isOpen, onClose, coins }) => {
  const [selectedCoin, setSelectedCoin] = useState<Coin>(coins[0]);
  const [copied, setCopied] = useState(false);

  if (!isOpen) return null;

  const mockAddress = `0x71C...894bF_${selectedCoin.symbol}`;

  const handleCopy = () => {
    navigator.clipboard.writeText(mockAddress);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  return (
    <div className="fixed inset-0 z-50 bg-slate-900/60 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="bg-white w-full max-w-md rounded-3xl p-6 shadow-2xl space-y-5 animate-in zoom-in-95">
        <div className="flex items-center justify-between">
          <div className="flex items-center space-x-2">
            <div className="w-9 h-9 rounded-full bg-slate-900 text-white flex items-center justify-center">
              <ArrowDownLeft className="w-5 h-5" />
            </div>
            <h3 className="text-lg font-bold text-slate-900">Deposit Crypto</h3>
          </div>
          <button onClick={onClose} className="p-1.5 rounded-full hover:bg-slate-100 text-slate-400">
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Select Coin */}
        <div>
          <label className="text-xs font-bold text-slate-400 uppercase tracking-wider block mb-1.5">
            Select Asset
          </label>
          <div className="flex space-x-2 overflow-x-auto py-1">
            {coins.slice(0, 5).map((c) => (
              <button
                key={c.symbol}
                onClick={() => setSelectedCoin(c)}
                className={`flex items-center space-x-1.5 px-3 py-2 rounded-xl text-xs font-bold transition shrink-0 ${
                  selectedCoin.symbol === c.symbol
                    ? 'bg-slate-900 text-white'
                    : 'bg-slate-100 text-slate-700 hover:bg-slate-200'
                }`}
              >
                <CoinIconBadge symbol={c.symbol} size="sm" />
                <span>{c.symbol}</span>
              </button>
            ))}
          </div>
        </div>

        {/* QR Code Placeholder */}
        <div className="bg-slate-50 border border-slate-200/80 rounded-2xl p-6 flex flex-col items-center justify-center">
          <div className="w-36 h-36 bg-white p-3 rounded-2xl shadow-inner border border-slate-200 flex items-center justify-center">
            <QrCode className="w-28 h-28 text-slate-800" />
          </div>
          <p className="text-xs text-slate-500 font-medium mt-3 text-center">
            Only send <span className="font-bold text-slate-800">{selectedCoin.name} ({selectedCoin.symbol})</span> to this address
          </p>
        </div>

        {/* Address & Copy */}
        <div>
          <label className="text-xs font-bold text-slate-400 uppercase tracking-wider block mb-1">
            Deposit Address ({selectedCoin.symbol})
          </label>
          <div className="flex items-center justify-between bg-slate-100 px-3.5 py-2.5 rounded-xl text-xs font-mono text-slate-800">
            <span className="truncate mr-2 font-medium">{mockAddress}</span>
            <button
              onClick={handleCopy}
              className="flex items-center space-x-1 text-blue-600 font-bold hover:text-blue-700 shrink-0"
            >
              {copied ? <CheckCircle2 className="w-4 h-4 text-emerald-600" /> : <Copy className="w-4 h-4" />}
              <span>{copied ? 'Copied' : 'Copy'}</span>
            </button>
          </div>
        </div>

        <button
          onClick={onClose}
          className="w-full py-3 bg-slate-900 text-white rounded-2xl font-bold text-sm hover:bg-slate-800 transition"
        >
          Done
        </button>
      </div>
    </div>
  );
};

export const SendModal: React.FC<ModalBaseProps> = ({ isOpen, onClose, coins, currency = 'USD', onSuccessTransaction }) => {
  const [selectedCoin, setSelectedCoin] = useState<Coin>(coins[0]);
  const [recipient, setRecipient] = useState('');
  const [amount, setAmount] = useState('');
  const [isSuccess, setIsSuccess] = useState(false);

  if (!isOpen) return null;

  const handleSend = () => {
    if (!amount || parseFloat(amount) <= 0) return;
    setIsSuccess(true);
    if (onSuccessTransaction) {
      onSuccessTransaction(`Sent ${amount} ${selectedCoin.symbol} successfully!`);
    }
    setTimeout(() => {
      setIsSuccess(false);
      onClose();
    }, 1500);
  };

  return (
    <div className="fixed inset-0 z-50 bg-slate-900/60 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="bg-white w-full max-w-md rounded-3xl p-6 shadow-2xl space-y-4 animate-in zoom-in-95">
        <div className="flex items-center justify-between">
          <div className="flex items-center space-x-2">
            <div className="w-9 h-9 rounded-full bg-slate-100 text-slate-800 flex items-center justify-center">
              <ArrowUpRight className="w-5 h-5" />
            </div>
            <h3 className="text-lg font-bold text-slate-900">Send Crypto</h3>
          </div>
          <button onClick={onClose} className="p-1.5 rounded-full hover:bg-slate-100 text-slate-400">
            <X className="w-5 h-5" />
          </button>
        </div>

        {isSuccess ? (
          <div className="py-8 flex flex-col items-center justify-center text-center space-y-2">
            <CheckCircle2 className="w-12 h-12 text-emerald-500 animate-bounce" />
            <h4 className="text-base font-bold text-slate-900">Transaction Broadcasted</h4>
            <p className="text-xs text-slate-500">Sent {amount} {selectedCoin.symbol} to network</p>
          </div>
        ) : (
          <>
            <div>
              <label className="text-xs font-bold text-slate-400 uppercase tracking-wider block mb-1">Asset</label>
              <select
                value={selectedCoin.symbol}
                onChange={(e) => {
                  const c = coins.find((x) => x.symbol === e.target.value);
                  if (c) setSelectedCoin(c);
                }}
                className="w-full bg-slate-100 border-none rounded-xl px-3 py-2.5 text-xs font-bold text-slate-800"
              >
                {coins.map((c) => (
                  <option key={c.symbol} value={c.symbol}>
                    {c.name} ({c.symbol}) - {formatPrice(c.price, currency)}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="text-xs font-bold text-slate-400 uppercase tracking-wider block mb-1">Recipient Address</label>
              <input
                type="text"
                placeholder="Paste wallet address or ENS domain"
                value={recipient}
                onChange={(e) => setRecipient(e.target.value)}
                className="w-full bg-slate-100 border-none rounded-xl px-3 py-2.5 text-xs font-medium text-slate-800 focus:ring-2 focus:ring-slate-900"
              />
            </div>

            <div>
              <label className="text-xs font-bold text-slate-400 uppercase tracking-wider block mb-1">Amount ({selectedCoin.symbol})</label>
              <input
                type="number"
                placeholder="0.00"
                value={amount}
                onChange={(e) => setAmount(e.target.value)}
                className="w-full bg-slate-100 border-none rounded-xl px-3 py-2.5 text-base font-bold text-slate-800 focus:ring-2 focus:ring-slate-900"
              />
            </div>

            <button
              onClick={handleSend}
              disabled={!amount || parseFloat(amount) <= 0}
              className="w-full py-3 bg-slate-900 text-white rounded-2xl font-bold text-sm hover:bg-slate-800 disabled:opacity-50 transition mt-2"
            >
              Confirm Send
            </button>
          </>
        )}
      </div>
    </div>
  );
};

export const SwapModal: React.FC<ModalBaseProps> = ({ isOpen, onClose, coins, currency = 'USD', onSuccessTransaction }) => {
  const [fromCoin, setFromCoin] = useState<Coin>(coins[0]);
  const [toCoin, setToCoin] = useState<Coin>(coins[1]);
  const [fromAmount, setFromAmount] = useState('1');
  const [isSwapped, setIsSwapped] = useState(false);

  if (!isOpen) return null;

  const rate = (fromCoin.price / toCoin.price) || 1;
  const toAmount = (parseFloat(fromAmount || '0') * rate).toFixed(4);

  const handleInvert = () => {
    setFromCoin(toCoin);
    setToCoin(fromCoin);
  };

  const handleExecuteSwap = () => {
    setIsSwapped(true);
    if (onSuccessTransaction) {
      onSuccessTransaction(`Swapped ${fromAmount} ${fromCoin.symbol} for ${toAmount} ${toCoin.symbol}!`);
    }
    setTimeout(() => {
      setIsSwapped(false);
      onClose();
    }, 1500);
  };

  return (
    <div className="fixed inset-0 z-50 bg-slate-900/60 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="bg-white w-full max-w-md rounded-3xl p-6 shadow-2xl space-y-4 animate-in zoom-in-95">
        <div className="flex items-center justify-between">
          <div className="flex items-center space-x-2">
            <div className="w-9 h-9 rounded-full bg-slate-100 text-slate-800 flex items-center justify-center">
              <ArrowLeftRight className="w-5 h-5" />
            </div>
            <h3 className="text-lg font-bold text-slate-900">Instant Swap</h3>
          </div>
          <button onClick={onClose} className="p-1.5 rounded-full hover:bg-slate-100 text-slate-400">
            <X className="w-5 h-5" />
          </button>
        </div>

        {isSwapped ? (
          <div className="py-8 flex flex-col items-center justify-center text-center space-y-2">
            <CheckCircle2 className="w-12 h-12 text-emerald-500 animate-bounce" />
            <h4 className="text-base font-bold text-slate-900">Swap Executed</h4>
            <p className="text-xs text-slate-500">Converted at best market rate</p>
          </div>
        ) : (
          <>
            {/* Pay From */}
            <div className="bg-slate-50 p-3.5 rounded-2xl border border-slate-200/80 space-y-1.5">
              <span className="text-[11px] font-bold text-slate-400 uppercase">You Pay</span>
              <div className="flex items-center justify-between">
                <input
                  type="number"
                  value={fromAmount}
                  onChange={(e) => setFromAmount(e.target.value)}
                  className="w-1/2 bg-transparent text-xl font-black text-slate-900 focus:outline-none"
                />
                <select
                  value={fromCoin.symbol}
                  onChange={(e) => {
                    const c = coins.find((x) => x.symbol === e.target.value);
                    if (c) setFromCoin(c);
                  }}
                  className="bg-white border border-slate-200 rounded-xl px-2.5 py-1.5 text-xs font-bold text-slate-800 shadow-sm"
                >
                  {coins.map((c) => (
                    <option key={c.symbol} value={c.symbol}>{c.symbol}</option>
                  ))}
                </select>
              </div>
            </div>

            {/* Invert Button */}
            <div className="flex justify-center -my-2">
              <button
                onClick={handleInvert}
                className="w-8 h-8 rounded-full bg-slate-900 text-white flex items-center justify-center hover:scale-110 active:scale-95 transition shadow-md"
              >
                <ArrowLeftRight className="w-4 h-4 rotate-90" />
              </button>
            </div>

            {/* Receive To */}
            <div className="bg-slate-50 p-3.5 rounded-2xl border border-slate-200/80 space-y-1.5">
              <span className="text-[11px] font-bold text-slate-400 uppercase">You Receive (Est.)</span>
              <div className="flex items-center justify-between">
                <div className="text-xl font-black text-slate-900 truncate">{toAmount}</div>
                <select
                  value={toCoin.symbol}
                  onChange={(e) => {
                    const c = coins.find((x) => x.symbol === e.target.value);
                    if (c) setToCoin(c);
                  }}
                  className="bg-white border border-slate-200 rounded-xl px-2.5 py-1.5 text-xs font-bold text-slate-800 shadow-sm"
                >
                  {coins.map((c) => (
                    <option key={c.symbol} value={c.symbol}>{c.symbol}</option>
                  ))}
                </select>
              </div>
            </div>

            <div className="text-[11px] text-slate-400 text-center font-medium">
              1 {fromCoin.symbol} ≈ {rate.toFixed(4)} {toCoin.symbol}
            </div>

            <button
              onClick={handleExecuteSwap}
              className="w-full py-3 bg-slate-900 text-white rounded-2xl font-bold text-sm hover:bg-slate-800 transition"
            >
              Confirm Swap
            </button>
          </>
        )}
      </div>
    </div>
  );
};
