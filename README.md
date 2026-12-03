# Hong Kong Investment Portfolio

A personal investment tracker for a Hong Kong investor, built around the SQLite schema (`Asset`, `Account`, `Transaction`, `Holding`, `Price`).

- Backend: Spring Boot 3 + JPA + SQLite
- Frontend: Vue 3 + Vite + Element Plus + ECharts
- Database: `5003_project.db` in the project root (re-initialise with `init.sql`)
- Amounts are shown as stored in the database. No FX conversion is applied.

## Features

- Overview: market value, unrealised P&L, account / type / sector mix
- Holdings: quantity and average cost rolled from buy/sell trades, then marked to the latest close
- Transactions: create, edit and delete buys, sells, dividends, deposits and withdrawals
- Asset, account and market-price maintenance

## Requirements

- JDK 17+
- Maven 3.8+
- Node.js 18+

## Run

Start the backend from the `backend` folder so it can find `../5003_project.db`:

```bash
cd backend
mvn spring-boot:run
```

Backend: http://localhost:8080

Start the frontend:

```bash
cd frontend
npm install
npm run dev
```

Frontend: http://localhost:5173  
Vite proxies `/api` to port 8080.

To point at another database file:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--app.db-path=E:/2026.9/5003/Project/5003_project.db"
```

The database file is `5003_project.db` in the project root. The app only connects to it; it does not rewrite the original SQL. If the file is empty, load `init.sql` as-is:

```bash
python -c "import sqlite3, pathlib; c=sqlite3.connect('5003_project.db'); c.executescript(pathlib.Path('init.sql').read_text(encoding='utf-8')); c.commit()"
```

## APIs

| Method | Path | Description |
|------|------|------|
| GET | `/api/dashboard` | Portfolio overview |
| GET/POST/PUT/DELETE | `/api/assets` | Assets |
| GET/POST/PUT/DELETE | `/api/accounts` | Accounts |
| GET | `/api/accounts/summaries` | Account market-value summaries |
| GET/POST/PUT/DELETE | `/api/transactions` | Transactions |
| GET | `/api/holdings` | Current holdings |
| POST | `/api/holdings/rebuild` | Rebuild holdings from trades |
| GET/POST/PUT/DELETE | `/api/prices` | Market prices |

If `Holding` is empty at startup, the backend rebuilds it from existing transactions.

## Holding calculation

- Only `BUY` and `SELL` change quantity
- Buy: new average cost = (old qty x old cost + qty x price + fee) / new qty
- Sell: quantity falls, average cost stays the same; cost is cleared when quantity hits zero
- Market value = quantity x latest close
- Unrealised P&L = market value − cost
