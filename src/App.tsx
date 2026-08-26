import React, { useState, useEffect, useCallback, useRef } from 'react';
import { TabType, Coin, ConnectionState, CurrencyCode } from './types';
import { INITIAL_COINS, PORTFOLIO_MOCK_HOLDINGS } from './services/cryptoService';
import { Header } from './components/Header';
import { BottomNav } from './components/BottomNav';
import { HomeScreen } from './screens/HomeScreen';
import { PortfolioScreen } from './screens/PortfolioScreen';
import { MarketScreen } from './screens/MarketScreen';
import { FavoritesScreen } from './screens/FavoritesScreen';
import { CoinDetailModal } from './components/CoinDetailModal';
import { DepositModal, SendModal, SwapModal } from './components/ActionModals';

export const App: React.FC = () => {
  const [currentTab, setCurrentTab] = useState<TabType>('home');
  const [isBalanceVisible, setIsBalanceVisible] = useState<boolean>(true);
  const [selectedCurrency, setSelectedCurrency] = useState<CurrencyCode>('USD');
  const [connectionState, setConnectionState] = useState<ConnectionState>('connecting');
  const [toastMessage, setToastMessage] = useState<string | null>(null);

  // Coins State
  const [coins, setCoins] = useState<Coin[]>(() => {
    const savedFavorites = localStorage.getItem('crypto_favorites');
    if (savedFavorites) {
      try {
        const favs: string[] = JSON.parse(savedFavorites);
        return INITIAL_COINS.map((c) => ({
          ...c,
          isFavorite: favs.includes(c.symbol),
        }));
      } catch {
        return INITIAL_COINS;
      }
    }
    return INITIAL_COINS;
  });

  // Modal States
  const [selectedCoin, setSelectedCoin] = useState<Coin | null>(null);
  const [isDepositOpen, setIsDepositOpen] = useState(false);
  const [isSendOpen, setIsSendOpen] = useState(false);
  const [isSwapOpen, setIsSwapOpen] = useState(false);

  const wsRef = useRef<WebSocket | null>(null);
  const reconnectTimeoutRef = useRef<number | null>(null);

  // Show Toast Helper
  const showToast = (msg: string) => {
    setToastMessage(msg);
    setTimeout(() => {
      setToastMessage((current) => (current === msg ? null : current));
    }, 3000);
  };

  // Toggle Favorite
  const handleToggleFavorite = useCallback((symbol: string) => {
    setCoins((prev) => {
      const updated = prev.map((c) =>
        c.symbol === symbol ? { ...c, isFavorite: !c.isFavorite } : c
      );
      const favSymbols = updated.filter((c) => c.isFavorite).map((c) => c.symbol);
      localStorage.setItem('crypto_favorites', JSON.stringify(favSymbols));
      return updated;
    });

    setSelectedCoin((prev) =>
      prev && prev.symbol === symbol ? { ...prev, isFavorite: !prev.isFavorite } : prev
    );
  }, []);

  // WebSocket Connection
  const connectWebSocket = useCallback(() => {
    if (wsRef.current) {
      try {
        wsRef.current.close();
      } catch {}
    }

    setConnectionState('connecting');

    try {
      // Binance miniTicker websocket
      const ws = new WebSocket('wss://stream.binance.com:9443/ws/!miniTicker@arr');
      wsRef.current = ws;

      ws.onopen = () => {
        setConnectionState('connected');
      };

      ws.onmessage = (event) => {
        try {
          const tickers = JSON.parse(event.data);
          if (Array.isArray(tickers)) {
            setCoins((prevCoins) => {
              const tickerMap = new Map<string, { close: number; open: number; high: number; low: number; vol: number }>();
              for (const t of tickers) {
                if (t.s && t.s.endsWith('USDT')) {
                  const sym = t.s.replace('USDT', '');
                  tickerMap.set(sym, {
                    close: parseFloat(t.c),
                    open: parseFloat(t.o),
                    high: parseFloat(t.h),
                    low: parseFloat(t.l),
                    vol: parseFloat(t.q),
                  });
                }
              }

              return prevCoins.map((coin) => {
                const live = tickerMap.get(coin.symbol.toUpperCase());
                if (live && live.close > 0) {
                  const newPrice = live.close;
                  const priceChange = live.open > 0 ? ((newPrice - live.open) / live.open) * 100 : coin.priceChange24h;

                  return {
                    ...coin,
                    price: newPrice,
                    priceChange24h: Number(priceChange.toFixed(2)),
                    high24h: live.high > 0 ? live.high : coin.high24h,
                    low24h: live.low > 0 ? live.low : coin.low24h,
                    volume24h: live.vol > 0 ? live.vol : coin.volume24h,
                  };
                }
                return coin;
              });
            });
          }
        } catch {}
      };

      ws.onerror = () => {
        setConnectionState('error');
      };

      ws.onclose = () => {
        setConnectionState('disconnected');
        // Auto reconnect after 4s
        reconnectTimeoutRef.current = window.setTimeout(() => {
          setConnectionState('reconnecting');
          connectWebSocket();
        }, 4000);
      };
    } catch {
      setConnectionState('error');
    }
  }, []);

  useEffect(() => {
    connectWebSocket();

    // Fallback periodic price fluctuation simulator if network blocks external WS
    const interval = setInterval(() => {
      setCoins((prev) =>
        prev.map((coin) => {
          if (coin.symbol === 'USDT') return coin;
          const randomFactor = (Math.random() - 0.49) * 0.0015;
          const newPrice = Number((coin.price * (1 + randomFactor)).toFixed(coin.price < 1 ? 4 : 2));
          return {
            ...coin,
            price: newPrice,
          };
        })
      );
    }, 2500);

    return () => {
      clearInterval(interval);
      if (wsRef.current) wsRef.current.close();
      if (reconnectTimeoutRef.current) clearTimeout(reconnectTimeoutRef.current);
    };
  }, [connectWebSocket]);

  // Keep selectedCoin up to date with live price
  useEffect(() => {
    if (selectedCoin) {
      const updated = coins.find((c) => c.symbol === selectedCoin.symbol);
      if (updated && updated.price !== selectedCoin.price) {
        setSelectedCoin(updated);
      }
    }
  }, [coins, selectedCoin]);

  const holdings = PORTFOLIO_MOCK_HOLDINGS(coins);
  const favoritesCount = coins.filter((c) => c.isFavorite).length;

  const getTabTitle = () => {
    switch (currentTab) {
      case 'home':
        return 'BitFunds';
      case 'portfolio':
        return 'Portfolio';
      case 'market':
        return 'Market';
      case 'favorites':
        return 'Favorites';
    }
  };

  return (
    <div className="min-h-screen bg-[#F8FAFC] flex justify-center selection:bg-blue-500 selection:text-white">
      {/* Mobile container constraint */}
      <div className="w-full max-w-lg bg-[#F8FAFC] min-h-screen shadow-2xl relative flex flex-col">
        {/* Header */}
        <Header
          title={getTabTitle()}
          isBalanceVisible={isBalanceVisible}
          onToggleBalanceVisibility={() => setIsBalanceVisible(!isBalanceVisible)}
          connectionState={connectionState}
          onReconnect={connectWebSocket}
          selectedCurrency={selectedCurrency}
          onSelectCurrency={setSelectedCurrency}
          totalBalance={24983.00}
          changePercent={12.7}
          showBalanceCard={currentTab === 'home'}
        />

        {/* Main Content View */}
        <main className="flex-1 overflow-x-hidden">
          {currentTab === 'home' && (
            <HomeScreen
              coins={coins}
              holdings={holdings}
              onSelectCoin={(c) => setSelectedCoin(c)}
              onToggleFavorite={handleToggleFavorite}
              onDeposit={() => setIsDepositOpen(true)}
              onSend={() => setIsSendOpen(true)}
              onSwap={() => setIsSwapOpen(true)}
              onMore={() => setCurrentTab('market')}
              currency={selectedCurrency}
              isBalanceVisible={isBalanceVisible}
            />
          )}

          {currentTab === 'portfolio' && (
            <PortfolioScreen
              holdings={holdings}
              onSelectCoinSymbol={(sym) => {
                const c = coins.find((x) => x.symbol === sym);
                if (c) setSelectedCoin(c);
              }}
              currency={selectedCurrency}
              isBalanceVisible={isBalanceVisible}
            />
          )}

          {currentTab === 'market' && (
            <MarketScreen
              coins={coins}
              onSelectCoin={(c) => setSelectedCoin(c)}
              onToggleFavorite={handleToggleFavorite}
              currency={selectedCurrency}
            />
          )}

          {currentTab === 'favorites' && (
            <FavoritesScreen
              coins={coins}
              onSelectCoin={(c) => setSelectedCoin(c)}
              onToggleFavorite={handleToggleFavorite}
              onGoToMarket={() => setCurrentTab('market')}
              currency={selectedCurrency}
            />
          )}
        </main>

        {/* Bottom Navigation */}
        <BottomNav
          currentTab={currentTab}
          onSelectTab={setCurrentTab}
          favoritesCount={favoritesCount}
        />

        {/* Modals */}
        <CoinDetailModal
          coin={selectedCoin}
          onClose={() => setSelectedCoin(null)}
          onToggleFavorite={handleToggleFavorite}
          onBuy={(c) => {
            setSelectedCoin(null);
            setIsDepositOpen(true);
          }}
          onSell={(c) => {
            setSelectedCoin(null);
            setIsSendOpen(true);
          }}
          currency={selectedCurrency}
        />

        <DepositModal
          isOpen={isDepositOpen}
          onClose={() => setIsDepositOpen(false)}
          coins={coins}
          currency={selectedCurrency}
          onSuccessTransaction={showToast}
        />

        <SendModal
          isOpen={isSendOpen}
          onClose={() => setIsSendOpen(false)}
          coins={coins}
          currency={selectedCurrency}
          onSuccessTransaction={showToast}
        />

        <SwapModal
          isOpen={isSwapOpen}
          onClose={() => setIsSwapOpen(false)}
          coins={coins}
          currency={selectedCurrency}
          onSuccessTransaction={showToast}
        />

        {/* Toast Notification */}
        {toastMessage && (
          <div className="fixed top-5 left-1/2 -translate-x-1/2 z-50 bg-slate-900 text-white text-xs font-bold px-4 py-2.5 rounded-full shadow-2xl animate-in fade-in slide-in-from-top-2 flex items-center space-x-2">
            <span>✨</span>
            <span>{toastMessage}</span>
          </div>
        )}
      </div>
    </div>
  );
};
