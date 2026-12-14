# Crypto Watch (BitFunds)

**A mobile-first crypto market & portfolio tracker, built for web and Android**

![Status](https://img.shields.io/badge/status-prototype-F59E0B)
![Platform](https://img.shields.io/badge/platform-Web%20%7C%20Android-0F172A)
![React](https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=white)
![TypeScript](https://img.shields.io/badge/TypeScript-5.7-3178C6?logo=typescript&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=android&logoColor=white)

Crypto Watch — branded **BitFunds** in the UI — is a crypto market and portfolio tracker focused on a clean, mobile-first experience. It streams live prices from Binance, lets users explore the market, follow a watchlist, inspect coin details, and review a demo portfolio through interactive charts.

The repository contains two implementations of the same product concept:

| | Web prototype | Native Android app |
|---|---|---|
| **Source** | [`src/`](src) | [`app/`](app) |
| **Stack** | React 18, TypeScript, Vite, Tailwind CSS | Kotlin, Jetpack Compose, Material 3 |
| **Architecture** | React hooks + central app state | Clean Architecture + MVI |
| **Data** | Binance WebSocket + seeded market data | Binance REST/WebSocket + CoinCap fallback |
| **Persistence** | `localStorage` for favorites | In-memory state |

> This is a portfolio/demo project, not a production trading platform. Portfolio balances and wallet actions are simulated, and no real funds are handled.

## Highlights

- **Live market data** — prices, 24h change, high/low and volume streamed from Binance's public WebSocket API, with a visible connection state and reconnect action.
- **Market explorer** — search by coin name or symbol, filter by category, browse top movers, and sort by market cap, 24h performance or price.
- **Portfolio overview** — demo holdings, total value, allocation breakdown and an interactive price chart with multiple timeframes.
- **Watchlist** — star assets from the Home or Market screen; the web app persists the list in `localStorage`.
- **Coin detail** — live price, market statistics, project description and an interactive chart. This is a bottom-sheet modal on web and a dedicated screen on Android.
- **Multi-currency display (web)** — switch between USD, EUR, GBP, JPY and VND using built-in conversion rates.
- **Demo wallet flows (web)** — deposit address modal with copy-to-clipboard, plus send and swap flows that simulate transactions and show success feedback.
- **Resilient data layer** — the Android app tries Binance first, falls back to CoinCap, then to a curated local dataset. Historical charts fall back to deterministic simulated data when candlestick data is unavailable.

## Architecture

### Android: Clean Architecture + MVI

The Android app follows a unidirectional data flow. UI events are expressed as intents, the ViewModel coordinates use cases, and the resulting UI state is rendered by Compose.

```mermaid
flowchart LR
    UI["Compose UI<br/>Screens, components, theme"] -->|Intent| VM["ViewModel<br/>MVI + StateFlow"]
    VM --> UC["Use cases"]
    UC --> Repo["CryptoRepository"]
    Repo --> REST["Retrofit<br/>Binance REST + CoinCap"]
    Repo --> WS["OkHttp WebSocket<br/>Binance streams"]
    Repo --> Cache[("In-memory cache<br/>coins + favorites")]
    WS -->|"Flow of PriceUpdate"| VM
    VM -->|"StateFlow of UiState"| UI
```

- **Data layer** — Retrofit services, Moshi DTOs, a WebSocket data source, mappers, and `CryptoRepositoryImpl` with an in-memory coin cache.
- **Domain layer** — pure models, repository contract, and focused use cases such as `GetCoinsUseCase`, `GetHistoricalPricesUseCase`, and `ObserveRealtimePricesUseCase`.
- **Presentation layer** — one contract (`Intent` + `UiState`) and ViewModel per screen, Compose UI, Navigation Compose, and a shared theme/component library.
- **Dependency injection** — manual `AppContainer` wiring, keeping the module lightweight and easy to follow.

### Web: React with centralized state

`App.tsx` owns the market data, selected tab, WebSocket lifecycle, favorites and modal state. Screens and components are presentational and receive props. `src/services/cryptoService.ts` provides the seed data, mock portfolio, currency rates and formatting helpers. There is no router — the four main tabs are switched with local state.

## Tech stack

| Area | Web | Android |
|---|---|---|
| Language | TypeScript | Kotlin |
| UI | React 18, Tailwind CSS 3.4, lucide-react | Jetpack Compose, Material 3 |
| Build | Vite 6 | Gradle (Kotlin DSL), Android SDK 36 |
| State | React hooks | MVI, `StateFlow`, Coroutines |
| Networking | Browser WebSocket | Retrofit, OkHttp, Moshi, OkHttp WebSocket |
| Charts | Custom SVG | Compose Canvas |
| Navigation | Local tab state | Navigation Compose |
| DI | Props / local state | Manual `AppContainer` |
| Storage | `localStorage` | In-memory |

## Data sources

| Provider | Used for | Authentication |
|---|---|---|
| [Binance REST](https://binance-docs.github.io/apidocs/spot/en/) | 24h ticker snapshots and klines | None |
| [Binance WebSocket](https://binance-docs.github.io/apidocs/spot/en/#websocket-market-streams) | Real-time ticker updates | None |
| [CoinCap API v2](https://docs.coincap.io/) | Fallback market list on Android | None |

Both apps rely only on public endpoints — no API key or `.env` file is required for the current demo.

### Failure handling

- **Android market list:** Binance REST → CoinCap → curated defaults, so the screen still renders when a provider is rate-limited or unavailable.
- **Android history:** Binance klines with timeframe-specific intervals; if the request fails or returns no data, a deterministic simulated curve is generated from the current price.
- **Web realtime feed:** automatic reconnect after 4 seconds when the socket closes. A small random-walk timer also runs alongside the feed so the UI keeps moving when external sockets are blocked.
- **WebSocket parsing:** the Android data source accepts Binance's wrapped stream format, single ticker objects, and mini-ticker arrays.

## Project structure

```text
Vibe_Crypto-Watch/
├── src/                          # React web prototype
│   ├── components/               # Cards, charts, modals, navigation
│   ├── screens/                  # Home, Portfolio, Market, Favorites
│   ├── services/cryptoService.ts # Seed data, mock portfolio, formatting
│   ├── types.ts
│   ├── App.tsx                   # App state, WebSocket, modal orchestration
│   └── main.tsx
├── app/                          # Native Android app
│   ├── build.gradle.kts
│   └── src/main/java/com/example/cryptowatch/
│       ├── data/                 # API, DTOs, WebSocket, repository, mapper
│       ├── domain/               # Models, repository contract, use cases
│       ├── presentation/         # MVI screens, components, navigation, theme
│       └── di/AppContainer.kt
├── index.html
├── package.json
├── tailwind.config.js
└── vite.config.ts
```

## Getting started

### Web

**Requirements:** Node.js 20+ and npm.

```bash
git clone https://github.com/quyenquy2/Vibe_Crypto-Watch.git
cd Vibe_Crypto-Watch
npm install
npm run dev
```

Open <http://localhost:3000>. The dev server is configured to listen on `0.0.0.0` at port `3000`.

```bash
npm run build    # type-check and build to dist/
npm run preview  # preview the production build on port 3000
```

### Android

**Requirements:** Android Studio, JDK 17, and Android SDK 36. The app targets `minSdk 24` and asks for the `INTERNET` permission.

> **Build note:** this repository snapshot includes the `app/` module source and its module-level `build.gradle.kts`, but not the root Gradle wrapper, `settings.gradle.kts`, or version catalog referenced by that file. Add the standard Gradle configuration (or import the module into a new Compose project) before syncing and running it.

## Known limitations

- The project is a UI/product prototype: there is no authentication, backend, database or real wallet integration.
- Portfolio holdings are seeded demo data; deposit, send and swap flows on web are simulations only.
- Android favorites are held in memory and reset when the process is recreated. Web favorites persist in `localStorage`.
- Web market-cap and supply figures are static, its coin-detail charts are generated from illustrative data, and prices combine the Binance stream with a small random-walk simulation timer. Android uses Binance klines when available.
- The Android module is a development snapshot and does not yet include a complete Gradle project setup or release configuration.
- There are no automated tests or CI workflows yet.

## Roadmap

- Persist the Android watchlist and portfolio with DataStore or Room.
- Add offline caching, pagination and pull-to-refresh states across both clients.
- Replace remaining illustrative data with API-backed history and fundamentals.
- Add unit tests for repositories/use cases, Compose UI tests, web component tests, and a CI pipeline.
- Deploy the web demo and add screenshots or a short demo video to this README.
- If the product moves beyond a demo: authentication, a backend, and a properly audited wallet integration.

## Disclaimer

Crypto Watch is an educational and portfolio project. It is not financial advice, and the prices or portfolio values shown may be delayed, incomplete or simulated. Do not use it to make real trading decisions.

## Author

**Nguyen Van Quyen** — Android developer

- GitHub: [@quyenquy2](https://github.com/quyenquy2)
- Project: [Vibe_Crypto-Watch](https://github.com/quyenquy2/Vibe_Crypto-Watch)

## License

No license has been added to this repository yet. The source is shared for portfolio and demonstration purposes; please contact the author before reusing it.
