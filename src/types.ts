export interface Coin {
  id: string;
  symbol: string;
  name: string;
  price: number;
  previousPrice?: number;
  priceChange24h: number;
  volume24h: number;
  marketCap: number;
  high24h: number;
  low24h: number;
  allTimeHigh: number;
  circulatingSupply: string;
  category: string;
  isFavorite: boolean;
  history7d: number[];
  description?: string;
  sparkline?: number[];
}

export interface PortfolioHolding {
  coin: Coin;
  amount: number;
  avgBuyPrice: number;
  currentValue: number;
  unrealizedProfit: number;
  unrealizedProfitPercent: number;
  allocationPercent: number;
  category: 'Crypto' | 'Staked' | 'DeFi';
}

export interface PricePoint {
  timestamp: number;
  label: string;
  price: number;
}

export type ConnectionState = 'connected' | 'connecting' | 'reconnecting' | 'disconnected' | 'error';
export type TimeFrame = '1H' | '24H' | '1W' | '1M' | '1Y' | 'ALL';
export type TabType = 'home' | 'portfolio' | 'market' | 'favorites';
export type CurrencyCode = 'USD' | 'EUR' | 'GBP' | 'JPY' | 'VND';
