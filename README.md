# 🚀 TradeSphere

**Real-Time Portfolio Analytics & Trading Simulation Platform**

A production-grade fintech SaaS platform for portfolio management, stock trading simulation, and real-time market analytics. Built with enterprise-grade architecture inspired by Zerodha, Robinhood, TradingView, and Bloomberg Terminal.

---

## ✨ Features

### 📊 Dashboard
- Real-time portfolio value tracking with animated counters
- 30-day performance chart with portfolio vs invested comparison
- Asset allocation donut chart by sector
- Market movers — top gainers and losers
- Recent transactions with status badges

### 💼 Portfolio Management
- Multiple portfolio support
- Portfolio-level P&L tracking
- Investment vs current value analysis
- Holdings preview grid

### 📈 Holdings
- Sortable data table with live price updates
- Per-stock P&L and daily change indicators
- Search and filter capabilities
- Real-time WebSocket price sync

### 💱 Trading Simulation
- Buy/sell execution with real-time pricing
- Balance management and validation
- Complete transaction history with pagination
- Type filtering (BUY/SELL/ALL)

### 👁️ Watchlist
- Stock watchlist with live price updates
- Target price indicators
- Add/remove stocks with search modal
- Multiple watchlist support

### 📉 Analytics
- Portfolio growth vs benchmark
- Daily returns bar chart (green/red)
- Trading frequency visualization
- Risk metrics (Sharpe Ratio, Max Drawdown, Win Rate)
- Sector performance grid

### 🌐 Real-Time Features
- WebSocket-based live price updates
- STOMP over SockJS protocol
- Simulated market data engine with realistic random walks
- Pluggable MarketDataProvider interface (ready for Flattrade API)

---

## 🏗️ Architecture

```
TradeSphere/
├── backend/                    # Spring Boot 3 (Java 17)
│   ├── src/main/java/com/tradesphere/
│   │   ├── config/             # Security, WebSocket, CORS, Swagger
│   │   ├── controller/         # REST API endpoints
│   │   ├── dto/                # Request/Response DTOs
│   │   ├── entity/             # JPA entities
│   │   ├── exception/          # Global error handling
│   │   ├── repository/         # Spring Data JPA repos
│   │   ├── security/           # JWT auth filter + service
│   │   ├── seed/               # Database seeder
│   │   └── service/            # Business logic layer
│   └── src/main/resources/
│       └── application.yml
│
└── frontend/                   # React + Vite
    └── src/
        ├── animations/         # Framer Motion variants
        ├── components/         # UI components
        │   ├── cards/          # StatCard, GlassCard
        │   ├── charts/         # Recharts components
        │   ├── common/         # Shared components
        │   └── layout/         # Sidebar, Navbar, AppLayout
        ├── context/            # React Context (Auth)
        ├── hooks/              # Custom hooks (WebSocket, Counter)
        ├── pages/              # Route pages
        ├── services/           # API service modules
        └── utils/              # Formatters, constants
```

---

## 🛠️ Tech Stack

### Backend
| Technology | Purpose |
|-----------|---------|
| Java 17 | Language |
| Spring Boot 3.2 | Framework |
| Spring Security | Authentication |
| JWT (JJWT) | Token-based auth |
| Spring Data JPA | Data access |
| Hibernate | ORM |
| MySQL | Database |
| WebSocket (STOMP) | Real-time updates |
| SpringDoc OpenAPI | API documentation |
| Lombok | Code reduction |
| Maven | Build tool |

### Frontend
| Technology | Purpose |
|-----------|---------|
| React 19 | UI framework |
| Vite | Build tool |
| Tailwind CSS v4 | Styling |
| Framer Motion | Animations |
| React Router v6 | Routing |
| Recharts | Data visualization |
| Axios | HTTP client |
| Lucide React | Icons |
| STOMP.js | WebSocket client |

---

## 🚀 Getting Started

### Prerequisites
- Java 17+
- Node.js 18+
- MySQL 8.0+
- Maven 3.8+

### Backend Setup

```bash
# 1. Create MySQL database
mysql -u root -p -e "CREATE DATABASE tradesphere;"

# 2. Configure database credentials
# Edit backend/src/main/resources/application.yml

# 3. Build and run
cd backend
mvn clean install
mvn spring-boot:run
```

The backend starts at `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Demo user: `demo@tradesphere.com` / `demo123`

### Frontend Setup

```bash
cd frontend
npm install
npm run dev
```

The frontend starts at `http://localhost:5173`

---

## 📡 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/signup` | Register user |
| POST | `/api/auth/login` | Login & get JWT |
| GET | `/api/dashboard` | Dashboard stats |
| GET | `/api/portfolios` | List portfolios |
| POST | `/api/portfolios` | Create portfolio |
| GET | `/api/holdings` | List holdings |
| POST | `/api/transactions/trade` | Execute trade |
| GET | `/api/transactions` | Trade history |
| GET | `/api/stocks` | All stocks |
| GET | `/api/stocks/search?q=` | Search stocks |
| GET | `/api/watchlists` | List watchlists |
| GET | `/api/analytics` | Analytics data |

WebSocket: `ws://localhost:8080/ws` → Subscribe to `/topic/prices`

---

## 🎨 Design System

- **Theme**: Dark fintech with glassmorphism
- **Colors**: #050505 background, subtle blue/cyan accents
- **Typography**: Inter (Google Fonts)
- **Effects**: Frosted glass, glow borders, gradient fills
- **Animations**: Page transitions, counter animations, chart reveals

---

## 🔮 Future Improvements

- [ ] Flattrade API integration for live market data
- [ ] Advanced charting with TradingView widgets
- [ ] Options trading simulation
- [ ] Portfolio sharing and social features
- [ ] Mobile responsive PWA
- [ ] Email/SMS price alerts
- [ ] AI-powered trade suggestions
- [ ] Multi-currency support
- [ ] Tax lot tracking
- [ ] Performance benchmarking

---

## 📄 License

This project is built for educational and portfolio purposes.

---

<p align="center">
  Built with ❤️ by TradeSphere
</p>
