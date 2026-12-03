-- =============================================
-- Personal Investment Portfolio System
-- SQLite Database Schema (No small test data)
-- Realistic personal-scale sample data
-- =============================================
PRAGMA foreign_keys = ON;
-- 1. Asset table
CREATE TABLE Asset (
    asset_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    symbol      TEXT NOT NULL UNIQUE,
    name        TEXT NOT NULL,
    asset_type  TEXT NOT NULL CHECK(asset_type IN ('STOCK','ETF','FUND','BOND','CASH','CRYPTO','OTHER')),
    currency    TEXT NOT NULL DEFAULT 'CNY',
    exchange    TEXT,
    sector      TEXT,
    created_at  TEXT DEFAULT (datetime('now'))
);
-- 2. Account table
CREATE TABLE Account (
    account_id  INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT NOT NULL UNIQUE,
    type        TEXT NOT NULL CHECK(type IN ('BROKER','BANK','CASH','CRYPTO_WALLET')),
    currency    TEXT NOT NULL DEFAULT 'CNY',
    broker      TEXT,
    created_at  TEXT DEFAULT (datetime('now'))
);
-- 3. Transaction table
CREATE TABLE "Transaction" (
    transaction_id INTEGER PRIMARY KEY AUTOINCREMENT,
    account_id     INTEGER NOT NULL,
    asset_id       INTEGER,
    type           TEXT NOT NULL CHECK(type IN ('BUY','SELL','DIVIDEND','INTEREST','DEPOSIT','WITHDRAW','TRANSFER','FEE')),
    trade_date     TEXT NOT NULL,
    quantity       REAL,
    price          REAL,
    fee            REAL DEFAULT 0,
    amount         REAL NOT NULL,
    notes          TEXT,
    created_at     TEXT DEFAULT (datetime('now')),
    FOREIGN KEY (account_id) REFERENCES Account(account_id) ON DELETE RESTRICT,
    FOREIGN KEY (asset_id)   REFERENCES Asset(asset_id)   ON DELETE RESTRICT
);
-- 4. Holding table
CREATE TABLE Holding (
    holding_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    account_id   INTEGER NOT NULL,
    asset_id     INTEGER NOT NULL,
    quantity     REAL NOT NULL DEFAULT 0,
    avg_cost     REAL NOT NULL DEFAULT 0,
    last_updated TEXT DEFAULT (datetime('now')),
    UNIQUE(account_id, asset_id),
    FOREIGN KEY (account_id) REFERENCES Account(account_id) ON DELETE CASCADE,
    FOREIGN KEY (asset_id)   REFERENCES Asset(asset_id)   ON DELETE RESTRICT
);
-- 5. Price table
CREATE TABLE Price (
    price_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    asset_id    INTEGER NOT NULL,
    price_date  TEXT NOT NULL,
    close_price REAL NOT NULL,
    UNIQUE(asset_id, price_date),
    FOREIGN KEY (asset_id) REFERENCES Asset(asset_id) ON DELETE CASCADE
);
-- Indexes
CREATE INDEX idx_transaction_account_date ON "Transaction"(account_id, trade_date);
CREATE INDEX idx_transaction_asset ON "Transaction"(asset_id);
CREATE INDEX idx_holding_account ON Holding(account_id);
CREATE INDEX idx_price_asset_date ON Price(asset_id, price_date);
CREATE INDEX idx_asset_symbol ON Asset(symbol);
-- =============================================
-- Realistic Personal-Scale Data
-- =============================================
-- Accounts (typical personal setup)
INSERT INTO Account (name, type, currency, broker) VALUES
('Huatai Securities Main', 'BROKER', 'CNY', 'Huatai'),
('Futu Securities US', 'BROKER', 'USD', 'Futu'),
('ICBC Bank Savings', 'BANK', 'CNY', 'ICBC'),
('Alipay Yuebao', 'CASH', 'CNY', 'Alipay'),
('Binance Spot', 'CRYPTO_WALLET', 'USDT', 'Binance');
-- Assets (mixed A-shares, US stocks, ETFs, funds, crypto)
INSERT INTO Asset (symbol, name, asset_type, currency, exchange, sector) VALUES
-- A-shares & ETFs
('600519.SH', 'Kweichow Moutai', 'STOCK', 'CNY', 'SSE', 'Consumer Staples'),
('000858.SZ', 'Wuliangye', 'STOCK', 'CNY', 'SZSE', 'Consumer Staples'),
('601318.SH', 'Ping An Insurance', 'STOCK', 'CNY', 'SSE', 'Finance'),
('000001.SZ', 'Ping An Bank', 'STOCK', 'CNY', 'SZSE', 'Finance'),
('300750.SZ', 'CATL', 'STOCK', 'CNY', 'SZSE', 'New Energy'),
('002594.SZ', 'BYD', 'STOCK', 'CNY', 'SZSE', 'New Energy'),
('510300', 'CSI 300 ETF', 'ETF', 'CNY', 'SSE', 'Index'),
('510500', 'CSI 500 ETF', 'ETF', 'CNY', 'SSE', 'Index'),
('159915', 'ChiNext ETF', 'ETF', 'CNY', 'SZSE', 'Index'),
('518880', 'Gold ETF', 'ETF', 'CNY', 'SSE', 'Commodity'),
-- US stocks & ETFs
('AAPL', 'Apple Inc.', 'STOCK', 'USD', 'NASDAQ', 'Technology'),
('MSFT', 'Microsoft', 'STOCK', 'USD', 'NASDAQ', 'Technology'),
('NVDA', 'NVIDIA', 'STOCK', 'USD', 'NASDAQ', 'Technology'),
('TSLA', 'Tesla', 'STOCK', 'USD', 'NASDAQ', 'Consumer Discretionary'),
('AMZN', 'Amazon', 'STOCK', 'USD', 'NASDAQ', 'Consumer Discretionary'),
('VOO', 'Vanguard S&P 500 ETF', 'ETF', 'USD', 'NYSE', 'Index'),
('QQQ', 'Invesco QQQ Trust', 'ETF', 'USD', 'NASDAQ', 'Index'),
-- Funds & Others
('110022', 'Yi Fang Da Consumer Fund', 'FUND', 'CNY', NULL, 'Consumer'),
('CASH_CNY', 'CNY Cash', 'CASH', 'CNY', NULL, NULL),
('CASH_USD', 'USD Cash', 'CASH', 'USD', NULL, NULL),
-- Crypto
('BTC', 'Bitcoin', 'CRYPTO', 'USDT', 'Binance', 'Cryptocurrency'),
('ETH', 'Ethereum', 'CRYPTO', 'USDT', 'Binance', 'Cryptocurrency');
-- =============================================
-- Transactions (realistic personal trading history)
-- Covering roughly 2024-01 to 2026-11
-- =============================================
INSERT INTO "Transaction" (account_id, asset_id, type, trade_date, quantity, price, fee, amount, notes) VALUES
-- 2024 Initial funding and positions
(3, 19, 'DEPOSIT', '2024-01-08', NULL, NULL, 0, 350000.00, 'Salary savings transfer'),
(1, 19, 'DEPOSIT', '2024-01-10', NULL, NULL, 0, 280000.00, 'Transfer from bank'),
(1, 7, 'BUY', '2024-01-12', 20000, 3.85, 15.00, -77015.00, 'Core CSI 300 position'),
(1, 1, 'BUY', '2024-01-15', 50, 1680.00, 25.00, -84025.00, 'Moutai long-term hold'),
(1, 5, 'BUY', '2024-02-05', 200, 185.50, 12.00, -37112.00, 'CATL'),
(1, 3, 'BUY', '2024-02-20', 800, 42.80, 10.00, -34250.00, 'Ping An Insurance'),
-- 2024 US account setup
(2, 20, 'DEPOSIT', '2024-03-01', NULL, NULL, 0, 25000.00, 'Initial USD funding'),
(2, 11, 'BUY', '2024-03-05', 40, 172.50, 1.50, -6901.50, 'AAPL'),
(2, 16, 'BUY', '2024-03-08', 25, 450.20, 1.20, -11256.20, 'VOO core holding'),
(2, 12, 'BUY', '2024-03-15', 20, 415.80, 1.00, -8317.00, 'MSFT'),
-- 2024 Mid-year adjustments
(1, 8, 'BUY', '2024-04-10', 15000, 5.62, 18.00, -84318.00, 'CSI 500 for mid-cap exposure'),
(1, 6, 'BUY', '2024-05-08', 150, 220.00, 10.00, -33010.00, 'BYD'),
(1, 2, 'BUY', '2024-05-20', 100, 145.60, 8.00, -14568.00, 'Wuliangye'),
(4, 19, 'DEPOSIT', '2024-06-01', NULL, NULL, 0, 50000.00, 'Emergency fund'),
-- 2024 Crypto start
(5, NULL, 'DEPOSIT', '2024-06-15', NULL, NULL, 0, 15000.00, 'USDT deposit'),
(5, 21, 'BUY', '2024-06-18', 0.15, 66500.00, 25.00, -10000.00, 'BTC initial'),
(5, 22, 'BUY', '2024-06-20', 1.20, 3500.00, 12.00, -4212.00, 'ETH'),
-- 2024 Second half
(1, 9, 'BUY', '2024-07-12', 12000, 2.15, 10.00, -25810.00, 'ChiNext ETF'),
(1, 10, 'BUY', '2024-08-05', 3000, 4.85, 6.00, -14556.00, 'Gold allocation'),
(2, 13, 'BUY', '2024-08-20', 15, 118.50, 0.80, -1778.30, 'NVDA'),
(2, 17, 'BUY', '2024-09-10', 20, 475.00, 1.00, -9501.00, 'QQQ'),
(1, 7, 'BUY', '2024-10-15', 10000, 3.92, 12.00, -39212.00, 'Add CSI 300'),
(1, 4, 'BUY', '2024-11-05', 2000, 11.25, 8.00, -22508.00, 'Ping An Bank'),
-- 2025 Activity
(1, 1, 'BUY', '2025-01-10', 20, 1520.00, 12.00, -30412.00, 'Add Moutai on dip'),
(2, 11, 'BUY', '2025-01-20', 25, 225.80, 1.20, -5646.20, 'Add AAPL'),
(1, 5, 'SELL', '2025-02-18', 80, 265.00, 15.00, 21185.00, 'Partial CATL profit taking'),
(2, 13, 'BUY', '2025-03-05', 10, 95.20, 0.60, -952.60, 'Add NVDA'),
(1, 18, 'BUY', '2025-03-15', 5000, 2.85, 5.00, -14255.00, 'Consumer fund'),
(5, 21, 'BUY', '2025-04-02', 0.08, 68500.00, 18.00, -5498.00, 'Add BTC'),
(1, 3, 'BUY', '2025-04-20', 500, 48.50, 8.00, -24258.00, 'Add Ping An Insurance'),
(2, 14, 'BUY', '2025-05-12', 30, 178.40, 1.50, -5353.50, 'TSLA'),
(1, 8, 'BUY', '2025-06-08', 8000, 5.95, 12.00, -47612.00, 'Add CSI 500'),
(1, 6, 'SELL', '2025-07-15', 50, 285.00, 10.00, 14240.00, 'Partial BYD'),
(2, 16, 'BUY', '2025-08-01', 15, 510.00, 0.90, -7650.90, 'Add VOO'),
(1, 10, 'BUY', '2025-08-20', 2000, 5.20, 5.00, -10405.00, 'Add Gold ETF'),
(5, 22, 'BUY', '2025-09-05', 0.80, 2650.00, 10.00, -2130.00, 'Add ETH'),
(1, 9, 'BUY', '2025-09-18', 8000, 2.38, 8.00, -19048.00, 'Add ChiNext'),
(2, 12, 'BUY', '2025-10-10', 12, 428.00, 0.80, -5136.80, 'Add MSFT'),
(1, 7, 'BUY', '2025-11-05', 15000, 4.15, 15.00, -62265.00, 'Year-end CSI 300 add'),
(1, 2, 'BUY', '2025-12-12', 80, 138.50, 6.00, -11086.00, 'Add Wuliangye'),
-- 2026 Activity
(1, 5, 'BUY', '2026-01-15', 100, 198.00, 8.00, -19808.00, 'Re-enter CATL'),
(2, 13, 'BUY', '2026-02-10', 8, 125.60, 0.50, -1005.30, 'Add NVDA'),
(1, 1, 'SELL', '2026-03-05', 15, 1785.00, 18.00, 26757.00, 'Partial Moutai take profit'),
(5, 21, 'SELL', '2026-03-20', 0.05, 87500.00, 20.00, 4355.00, 'Partial BTC profit'),
(1, 4, 'BUY', '2026-04-08', 1500, 12.80, 6.00, -19206.00, 'Add Ping An Bank'),
(2, 17, 'BUY', '2026-05-15', 10, 512.00, 0.70, -5120.70, 'Add QQQ'),
(1, 8, 'BUY', '2026-06-20', 10000, 6.25, 14.00, -62514.00, 'Add CSI 500'),
(1, 10, 'BUY', '2026-07-10', 2500, 5.45, 6.00, -13631.00, 'Add Gold'),
(2, 11, 'BUY', '2026-08-05', 15, 228.50, 0.90, -3428.40, 'Add AAPL'),
(1, 18, 'BUY', '2026-08-22', 3000, 3.05, 4.00, -9154.00, 'Add Consumer Fund'),
(5, 22, 'BUY', '2026-09-10', 0.50, 3420.00, 8.00, -1718.00, 'Add ETH'),
(1, 9, 'BUY', '2026-09-25', 10000, 2.55, 10.00, -25510.00, 'Add ChiNext'),
(2, 14, 'SELL', '2026-10-15', 10, 245.00, 1.20, 2448.80, 'Partial TSLA'),
(1, 7, 'BUY', '2026-11-05', 12000, 4.38, 12.00, -52572.00, 'Recent CSI 300'),
(1, 3, 'BUY', '2026-11-12', 400, 52.30, 7.00, -20927.00, 'Add Ping An Insurance'),
(3, 19, 'DEPOSIT', '2026-11-20', NULL, NULL, 0, 45000.00, 'Year-end bonus');
-- =============================================
-- Recent Prices (as of 2026-11-26)
-- =============================================
INSERT INTO Price (asset_id, price_date, close_price) VALUES
(1, '2026-11-26', 1725.00),   -- Moutai
(2, '2026-11-26', 142.80),    -- Wuliangye
(3, '2026-11-26', 54.60),     -- Ping An Insurance
(4, '2026-11-26', 13.25),     -- Ping An Bank
(5, '2026-11-26', 215.40),    -- CATL
(6, '2026-11-26', 268.50),    -- BYD
(7, '2026-11-26', 4.42),      -- CSI 300 ETF
(8, '2026-11-26', 6.38),      -- CSI 500 ETF
(9, '2026-11-26', 2.61),      -- ChiNext ETF
(10, '2026-11-26', 5.58),     -- Gold ETF
(11, '2026-11-26', 231.20),   -- AAPL
(12, '2026-11-26', 445.60),   -- MSFT
(13, '2026-11-26', 138.90),   -- NVDA
(14, '2026-11-26', 268.40),   -- TSLA
(15, '2026-11-26', 198.50),   -- AMZN
(16, '2026-11-26', 548.30),   -- VOO
(17, '2026-11-26', 525.80),   -- QQQ
(18, '2026-11-26', 3.18),     -- Consumer Fund
(21, '2026-11-26', 91200.00), -- BTC
(22, '2026-11-26', 3180.00);  -- ETH
-- =============================================
-- Views
-- =============================================
CREATE VIEW v_current_holding AS
SELECT 
    h.holding_id,
    a.name AS account_name,
    ast.symbol,
    ast.name AS asset_name,
    ast.asset_type,
    h.quantity,
    h.avg_cost,
    p.close_price AS current_price,
    ROUND(h.quantity * h.avg_cost, 2) AS cost_value,
    ROUND(h.quantity * p.close_price, 2) AS market_value,
    ROUND(h.quantity * (p.close_price - h.avg_cost), 2) AS unrealized_pnl,
    ROUND((p.close_price - h.avg_cost) / NULLIF(h.avg_cost, 0) * 100, 2) AS pnl_percent
FROM Holding h
JOIN Account a ON h.account_id = a.account_id
JOIN Asset ast ON h.asset_id = ast.asset_id
LEFT JOIN (
    SELECT asset_id, close_price
    FROM Price
    WHERE (asset_id, price_date) IN (
        SELECT asset_id, MAX(price_date) FROM Price GROUP BY asset_id
    )
) p ON h.asset_id = p.asset_id;
CREATE VIEW v_portfolio_summary AS
SELECT 
    SUM(market_value) AS total_market_value,
    SUM(cost_value) AS total_cost,
    SUM(unrealized_pnl) AS total_unrealized_pnl
FROM v_current_holding;
