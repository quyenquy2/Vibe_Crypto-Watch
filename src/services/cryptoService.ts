import { Coin, PortfolioHolding, PricePoint, ConnectionState } from '../types';

export const INITIAL_COINS: Coin[] = [
  {
    id: 'bitcoin',
    symbol: 'BTC',
    name: 'Bitcoin',
    price: 64850.25,
    priceChange24h: 3.42,
    volume24h: 28450192800,
    marketCap: 1278900450000,
    high24h: 65420.00,
    low24h: 62800.50,
    allTimeHigh: 73750.07,
    circulatingSupply: '19.7M BTC',
    category: 'Layer 1',
    isFavorite: true,
    history7d: [61200, 62100, 61800, 63400, 64200, 63900, 64850.25],
    description: 'Bitcoin is the first decentralized digital currency, enabling peer-to-peer value transfer without central intermediaries.',
  },
  {
    id: 'ethereum',
    symbol: 'ETH',
    name: 'Ethereum',
    price: 3482.10,
    priceChange24h: 5.18,
    volume24h: 16920800000,
    marketCap: 418290100000,
    high24h: 3510.40,
    low24h: 3310.00,
    allTimeHigh: 4891.70,
    circulatingSupply: '120.1M ETH',
    category: 'Layer 1',
    isFavorite: true,
    history7d: [3250, 3290, 3340, 3380, 3420, 3410, 3482.10],
    description: 'Ethereum is a global decentralized platform for smart contracts and decentralized applications (dApps).',
  },
  {
    id: 'solana',
    symbol: 'SOL',
    name: 'Solana',
    price: 158.45,
    priceChange24h: 8.94,
    volume24h: 4890200000,
    marketCap: 74200300000,
    high24h: 162.00,
    low24h: 144.50,
    allTimeHigh: 260.06,
    circulatingSupply: '468.2M SOL',
    category: 'Layer 1',
    isFavorite: true,
    history7d: [138, 142, 145, 149, 151, 153, 158.45],
    description: 'Solana is a high-speed single-layer blockchain designed to facilitate scalable and decentralized dApps and crypto transactions.',
  },
  {
    id: 'binancecoin',
    symbol: 'BNB',
    name: 'BNB',
    price: 574.80,
    priceChange24h: 1.85,
    volume24h: 1120400000,
    marketCap: 88400000000,
    high24h: 580.00,
    low24h: 562.10,
    allTimeHigh: 720.67,
    circulatingSupply: '153.8M BNB',
    category: 'Layer 1',
    isFavorite: false,
    history7d: [558, 562, 560, 568, 570, 571, 574.80],
    description: 'BNB powers the BNB Chain ecosystem, offering utility on Binance exchange and powering smart contracts.',
  },
  {
    id: 'cardano',
    symbol: 'ADA',
    name: 'Cardano',
    price: 0.482,
    priceChange24h: -1.24,
    volume24h: 412000000,
    marketCap: 17200000000,
    high24h: 0.495,
    low24h: 0.472,
    allTimeHigh: 3.10,
    circulatingSupply: '35.6B ADA',
    category: 'Layer 1',
    isFavorite: false,
    history7d: [0.49, 0.485, 0.492, 0.488, 0.484, 0.480, 0.482],
    description: 'Cardano is a proof-of-stake blockchain platform built on peer-reviewed research and evidence-based development methods.',
  },
  {
    id: 'ripple',
    symbol: 'XRP',
    name: 'XRP',
    price: 0.584,
    priceChange24h: 2.15,
    volume24h: 980000000,
    marketCap: 32800000000,
    high24h: 0.595,
    low24h: 0.568,
    allTimeHigh: 3.84,
    circulatingSupply: '56.1B XRP',
    category: 'Payment',
    isFavorite: false,
    history7d: [0.55, 0.56, 0.57, 0.565, 0.575, 0.58, 0.584],
    description: 'XRP powers RippleNet to enable fast, low-cost cross-border payments for financial institutions worldwide.',
  },
  {
    id: 'dogecoin',
    symbol: 'DOGE',
    name: 'Dogecoin',
    price: 0.1245,
    priceChange24h: 6.78,
    volume24h: 840000000,
    marketCap: 18100000000,
    high24h: 0.129,
    low24h: 0.116,
    allTimeHigh: 0.737,
    circulatingSupply: '145.4B DOGE',
    category: 'Meme',
    isFavorite: false,
    history7d: [0.108, 0.112, 0.115, 0.118, 0.120, 0.122, 0.1245],
    description: 'Dogecoin is an open-source peer-to-peer cryptocurrency favored by online communities worldwide.',
  },
  {
    id: 'tether',
    symbol: 'USDT',
    name: 'Tether USD',
    price: 1.0002,
    priceChange24h: 0.01,
    volume24h: 42000000000,
    marketCap: 114000000000,
    high24h: 1.001,
    low24h: 0.999,
    allTimeHigh: 1.32,
    circulatingSupply: '114.2B USDT',
    category: 'Stablecoin',
    isFavorite: false,
    history7d: [1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0002],
    description: 'Tether converts cash into digital currency to anchor the value to the price of national currencies like the US dollar.',
  },
  {
    id: 'avalanche',
    symbol: 'AVAX',
    name: 'Avalanche',
    price: 28.60,
    priceChange24h: 4.65,
    volume24h: 380000000,
    marketCap: 11300000000,
    high24h: 29.40,
    low24h: 27.10,
    allTimeHigh: 146.22,
    circulatingSupply: '395.4M AVAX',
    category: 'Layer 1',
    isFavorite: false,
    history7d: [25.4, 26.1, 26.8, 27.2, 27.9, 28.1, 28.60],
    description: 'Avalanche is an umbrella platform for launching decentralized finance (DeFi) applications and enterprise blockchain deployments.',
  },
  {
    id: 'chainlink',
    symbol: 'LINK',
    name: 'Chainlink',
    price: 12.35,
    priceChange24h: 3.12,
    volume24h: 210000000,
    marketCap: 7500000000,
    high24h: 12.65,
    low24h: 11.80,
    allTimeHigh: 52.88,
    circulatingSupply: '608.1M LINK',
    category: 'DeFi',
    isFavorite: false,
    history7d: [11.2, 11.5, 11.8, 12.0, 12.1, 12.2, 12.35],
    description: 'Chainlink is a blockchain abstraction layer that enables universally connected smart contracts through decentralized oracle networks.',
  },
  {
    id: 'polkadot',
    symbol: 'DOT',
    name: 'Polkadot',
    price: 4.75,
    priceChange24h: 2.30,
    volume24h: 180000000,
    marketCap: 6800000000,
    high24h: 4.88,
    low24h: 4.58,
    allTimeHigh: 55.00,
    circulatingSupply: '1.4B DOT',
    category: 'Layer 1',
    isFavorite: false,
    history7d: [4.4, 4.5, 4.55, 4.62, 4.68, 4.71, 4.75],
    description: 'Polkadot is an open source sharded multichain protocol that connects and secures a network of specialized blockchains.',
  },
  {
    id: 'uniswap',
    symbol: 'UNI',
    name: 'Uniswap',
    price: 7.20,
    priceChange24h: -0.85,
    volume24h: 145000000,
    marketCap: 4300000000,
    high24h: 7.45,
    low24h: 7.10,
    allTimeHigh: 44.97,
    circulatingSupply: '600M UNI',
    category: 'DeFi',
    isFavorite: false,
    history7d: [7.0, 7.1, 7.3, 7.4, 7.35, 7.28, 7.20],
    description: 'Uniswap is a leading decentralized trading protocol known for its role in facilitating automated trading of DeFi tokens.',
  }
];

export const PORTFOLIO_MOCK_HOLDINGS = (coins: Coin[]): PortfolioHolding[] => {
  const btc = coins.find(c => c.symbol === 'BTC') || INITIAL_COINS[0];
  const eth = coins.find(c => c.symbol === 'ETH') || INITIAL_COINS[1];
  const sol = coins.find(c => c.symbol === 'SOL') || INITIAL_COINS[2];
  const ada = coins.find(c => c.symbol === 'ADA') || INITIAL_COINS[4];
  const link = coins.find(c => c.symbol === 'LINK') || INITIAL_COINS[9];

  const holdings = [
    {
      coin: btc,
      amount: 0.22,
      avgBuyPrice: 58200.00,
      currentValue: 0.22 * btc.price,
      unrealizedProfit: 0.22 * (btc.price - 58200.00),
      unrealizedProfitPercent: ((btc.price - 58200.00) / 58200.00) * 100,
      allocationPercent: 57.1,
      category: 'Crypto' as const,
    },
    {
      coin: eth,
      amount: 1.85,
      avgBuyPrice: 3100.00,
      currentValue: 1.85 * eth.price,
      unrealizedProfit: 1.85 * (eth.price - 3100.00),
      unrealizedProfitPercent: ((eth.price - 3100.00) / 3100.00) * 100,
      allocationPercent: 25.8,
      category: 'Staked' as const,
    },
    {
      coin: sol,
      amount: 14.5,
      avgBuyPrice: 135.00,
      currentValue: 14.5 * sol.price,
      unrealizedProfit: 14.5 * (sol.price - 135.00),
      unrealizedProfitPercent: ((sol.price - 135.00) / 135.00) * 100,
      allocationPercent: 9.2,
      category: 'Crypto' as const,
    },
    {
      coin: link,
      amount: 85.0,
      avgBuyPrice: 10.80,
      currentValue: 85.0 * link.price,
      unrealizedProfit: 85.0 * (link.price - 10.80),
      unrealizedProfitPercent: ((link.price - 10.80) / 10.80) * 100,
      allocationPercent: 4.2,
      category: 'DeFi' as const,
    },
    {
      coin: ada,
      amount: 1850.0,
      avgBuyPrice: 0.42,
      currentValue: 1850.0 * ada.price,
      unrealizedProfit: 1850.0 * (ada.price - 0.42),
      unrealizedProfitPercent: ((ada.price - 0.42) / 0.42) * 100,
      allocationPercent: 3.7,
      category: 'Staked' as const,
    },
  ];

  return holdings;
};

export const WEEKLY_PRICE_POINTS: PricePoint[] = [
  { timestamp: Date.now() - 6 * 86400000, label: 'Mon', price: 21450.00 },
  { timestamp: Date.now() - 5 * 86400000, label: 'Tue', price: 22800.50 },
  { timestamp: Date.now() - 4 * 86400000, label: 'Wed', price: 22100.00 },
  { timestamp: Date.now() - 3 * 86400000, label: 'Thu', price: 23900.20 },
  { timestamp: Date.now() - 2 * 86400000, label: 'Fri', price: 24200.00 },
  { timestamp: Date.now() - 1 * 86400000, label: 'Sat', price: 23850.00 },
  { timestamp: Date.now(), label: 'Sun', price: 24983.00 },
];

export const MONTHLY_PRICE_POINTS: PricePoint[] = [
  { timestamp: Date.now() - 28 * 86400000, label: 'Week 1', price: 19800.00 },
  { timestamp: Date.now() - 21 * 86400000, label: 'Week 2', price: 21200.00 },
  { timestamp: Date.now() - 14 * 86400000, label: 'Week 3', price: 23100.00 },
  { timestamp: Date.now() - 7 * 86400000, label: 'Week 4', price: 24100.00 },
  { timestamp: Date.now(), label: 'Current', price: 24983.00 },
];

export const YEARLY_PRICE_POINTS: PricePoint[] = [
  { timestamp: Date.now() - 365 * 86400000, label: 'Jan', price: 14200.00 },
  { timestamp: Date.now() - 300 * 86400000, label: 'Mar', price: 16800.00 },
  { timestamp: Date.now() - 240 * 86400000, label: 'May', price: 19500.00 },
  { timestamp: Date.now() - 180 * 86400000, label: 'Jul', price: 18200.00 },
  { timestamp: Date.now() - 120 * 86400000, label: 'Sep', price: 21400.00 },
  { timestamp: Date.now() - 60 * 86400000, label: 'Nov', price: 23200.00 },
  { timestamp: Date.now(), label: 'Now', price: 24983.00 },
];

export const CURRENCY_RATES: Record<string, { symbol: string; rate: number; flag: string }> = {
  USD: { symbol: '$', rate: 1.0, flag: '🇺🇸' },
  EUR: { symbol: '€', rate: 0.92, flag: '🇪🇺' },
  GBP: { symbol: '£', rate: 0.78, flag: '🇬🇧' },
  JPY: { symbol: '¥', rate: 154.2, flag: '🇯🇵' },
  VND: { symbol: '₫', rate: 25400, flag: '🇻🇳' },
};

export function formatPrice(price: number, currency: string = 'USD'): string {
  const curr = CURRENCY_RATES[currency] || CURRENCY_RATES.USD;
  const converted = price * curr.rate;

  if (currency === 'VND' || currency === 'JPY') {
    return `${curr.symbol}${Math.round(converted).toLocaleString()}`;
  }

  if (converted >= 1000) {
    return `${curr.symbol}${converted.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
  }
  if (converted >= 1) {
    return `${curr.symbol}${converted.toFixed(2)}`;
  }
  if (converted >= 0.01) {
    return `${curr.symbol}${converted.toFixed(4)}`;
  }
  return `${curr.symbol}${converted.toFixed(6)}`;
}
