// Portfolio Dashboard - Main Application
const API_BASE = (!window.location.origin || window.location.origin === 'null' || window.location.protocol === 'file:')
    ? 'http://localhost:8080' : window.location.origin;
const API = `${API_BASE}/api`;

let performanceChart, diversificationChart, dividendBarChart, dividendCumulativeChart, stockHistoryChart;
let useDemoData = false;

// New app-level state for currency and theme
let currency = localStorage.getItem('currency') || 'USD';
let theme = localStorage.getItem('theme') || 'dark';

// Demo data - used when backend is unavailable
const DEMO = {
    summary: { investedAmount: 45000, currentValue: 52150, profitLoss: 7150 },
    diversification: [
        { sector: 'TECHNOLOGY', percentage: 28.5 },
        { sector: 'HEALTHCARE', percentage: 18.9 },
        { sector: 'FINANCIALS', percentage: 15.2 },
        { sector: 'CONSUMER_DISCRETIONARY', percentage: 12.4 },
        { sector: 'INDUSTRIALS', percentage: 10.1 },
        { sector: 'OTHER', percentage: 14.9 }
    ],
    dividends: [
        { year: 2020, amount: 1200, cumulativeAmount: 1200 },
        { year: 2021, amount: 1850, cumulativeAmount: 3050 },
        { year: 2022, amount: 2100, cumulativeAmount: 5150 },
        { year: 2023, amount: 2480, cumulativeAmount: 7630 },
        { year: 2024, amount: 2890, cumulativeAmount: 10520 }
    ],
    trending: [
        { symbol: 'AAPL', name: 'Apple Inc', price: 189.84, change: 2.15, changePercent: 1.15 },
        { symbol: 'MSFT', name: 'Microsoft', price: 378.91, change: -1.23, changePercent: -0.32 },
        { symbol: 'GOOGL', name: 'Alphabet', price: 141.80, change: 3.45, changePercent: 2.49 },
        { symbol: 'AMZN', name: 'Amazon', price: 178.25, change: 1.89, changePercent: 1.07 },
        { symbol: 'NVDA', name: 'NVIDIA', price: 495.22, change: 12.50, changePercent: 2.59 },
        { symbol: 'META', name: 'Meta Platforms', price: 485.10, change: -2.30, changePercent: -0.47 },
        { symbol: 'TSLA', name: 'Tesla', price: 248.50, change: 5.20, changePercent: 2.14 },
        { symbol: 'JPM', name: 'JPMorgan Chase', price: 195.40, change: 0.85, changePercent: 0.44 },
        { symbol: 'V', name: 'Visa', price: 278.90, change: -0.95, changePercent: -0.34 },
        { symbol: 'JNJ', name: 'Johnson & Johnson', price: 158.20, change: 1.20, changePercent: 0.76 }
    ],
    performanceHistory: Array.from({ length: 90 }, (_, i) => 45000 + (i * 80) + Math.sin(i / 10) * 2000),
    transactions: [
        { date: '2024-02-01', stockSymbol: 'AAPL', type: 'BUY', price: 185.50, quantity: 10, profitLoss: null },
        { date: '2024-01-28', stockSymbol: 'MSFT', type: 'BUY', price: 405.20, quantity: 5, profitLoss: null },
        { date: '2024-01-25', stockSymbol: 'GOOGL', type: 'SELL', price: 148.30, quantity: 8, profitLoss: 185.20 },
        { date: '2024-01-20', stockSymbol: 'NVDA', type: 'BUY', price: 612.00, quantity: 3, profitLoss: null },
        { date: '2024-01-15', stockSymbol: 'AAPL', type: 'DIVIDEND', price: 24.00, quantity: 10, profitLoss: 24.00 }
    ],
    crypto: [
        { symbol: 'BTC-USD', name: 'Bitcoin', price: 43250, changePercent: 2.1 },
        { symbol: 'ETH-USD', name: 'Ethereum', price: 2285, changePercent: 1.8 },
        { symbol: 'SOL-USD', name: 'Solana', price: 98.50, changePercent: -0.5 }
    ],
    news: [
        { title: 'Market Update: Stocks Rally on Fed Hints', publisher: 'Financial Times', publishedAt: new Date().toISOString(), summary: 'Markets gain amid dovish Fed signals.' },
        { title: 'Tech Sector Leads Gains', publisher: 'Reuters', publishedAt: new Date().toISOString(), summary: 'Major tech stocks outperform broad market.' }
    ]
};

// Chart.js default theme for dark mode
if (typeof Chart !== 'undefined') {
    Chart.defaults.color = '#a1a1aa';
    Chart.defaults.borderColor = '#2d2d35';
    Chart.defaults.backgroundColor = 'rgba(59, 130, 246, 0.1)';
}
let refreshIntervalId = null;

// ============ NAVIGATION ============
document.querySelectorAll('.nav-item').forEach(item => {
    item.addEventListener('click', (e) => {
        e.preventDefault();
        const section = item.dataset.section;
        document.querySelectorAll('.nav-item').forEach(i => i.classList.remove('active'));
        document.querySelectorAll('.section').forEach(s => s.classList.remove('active'));
        item.classList.add('active');
        document.getElementById(section).classList.add('active');
        if (section === 'dashboard') loadDashboard();
        if (section === 'stock') loadStockSection();
        if (section === 'mutual-fund') loadMutualFunds();
        if (section === 'news') loadNews();
        if (section === 'crypto') loadCrypto();
    });
});

// ============ UTILITIES ============
// Simple client-side FX conversion relative to USD
const FX_RATES = {
    USD: 1,
    EUR: 0.92,
    GBP: 0.79,
    INR: 83
};

function convertNumberFromUsd(n) {
    if (n == null) return 0;
    const num = Number(n);
    if (Number.isNaN(num)) return 0;
    const rate = FX_RATES[currency] || 1;
    return num * rate;
}

function formatMoney(n) {
    if (n == null) return '-';
    let symbol = '$';
    if (currency === 'EUR') symbol = '€';
    if (currency === 'GBP') symbol = '£';
    if (currency === 'INR') symbol = '₹';
    const converted = convertNumberFromUsd(n);
    return symbol + converted.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

async function fetchJson(url, options) {
    const res = await fetch(url, options);
    if (!res.ok) throw new Error(res.statusText || 'Request failed');
    return res.json();
}

async function fetchWithDemo(url, demoData, useDemoIfEmpty = true) {
    try {
        const data = await fetchJson(url);
        const isEmpty = Array.isArray(data) ? data.length === 0 : (data == null || Object.keys(data || {}).length === 0);
        if (useDemoIfEmpty && isEmpty) {
            useDemoData = true;
            return demoData;
        }
        useDemoData = false;
        return data;
    } catch (e) {
        useDemoData = true;
        return demoData;
    }
}

// ============ DASHBOARD ============
async function loadSummary() {
    const userId = document.getElementById('userId').value;
    const data = await fetchWithDemo(`${API}/portfolio/${userId}/summary`, DEMO.summary, false);
    document.getElementById('invested').textContent = formatMoney(data?.investedAmount);
    document.getElementById('currentValue').textContent = formatMoney(data?.currentValue);
    const plEl = document.getElementById('profitLoss');
    plEl.textContent = formatMoney(data?.profitLoss);
    plEl.className = 'stat-value ' + ((data?.profitLoss ?? 0) >= 0 ? 'positive' : 'negative');
}

async function loadDiversification() {
    const userId = document.getElementById('userId').value;
    const data = await fetchWithDemo(`${API}/portfolio/${userId}/diversification`, DEMO.diversification);
    const ctx = document.getElementById('diversificationChart')?.getContext('2d');
    if (!ctx) return;
    if (diversificationChart) diversificationChart.destroy();
    if (!data?.length) { initEmptyDiversification(); return; }
    const labels = data.map(d => (d.sector || d.sectorName)?.replace(/_/g, ' ') || 'Other');
    const values = data.map(d => d.percentage ?? 0);
    const colors = ['#3b82f6', '#22c55e', '#f59e0b', '#ef4444', '#8b5cf6', '#ec4899', '#06b6d4', '#84cc16', '#64748b'];
    diversificationChart = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels,
            datasets: [{ data: values, backgroundColor: colors.slice(0, data.length) }]
        },
        options: { responsive: true, plugins: { legend: { position: 'right' } } }
    });
}

function initEmptyDiversification() {
    const ctx = document.getElementById('diversificationChart')?.getContext('2d');
    if (!ctx) return;
    if (diversificationChart) diversificationChart.destroy();
    diversificationChart = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: ['No data'],
            datasets: [{ data: [1], backgroundColor: ['#2d2d35'] }]
        },
        options: { responsive: true, plugins: { legend: { display: false } } }
    });
}

async function loadDividends() {
    const userId = document.getElementById('userId').value;
    const data = await fetchWithDemo(`${API}/portfolio/${userId}/dividends`, DEMO.dividends);
    const ctxBar = document.getElementById('dividendBarChart')?.getContext('2d');
    const ctxCum = document.getElementById('dividendCumulativeChart')?.getContext('2d');
    if (ctxBar && data?.length) {
        if (dividendBarChart) dividendBarChart.destroy();
        dividendBarChart = new Chart(ctxBar, {
            type: 'bar',
            data: {
                labels: data.map(d => d.year),
                datasets: [{ label: 'Dividend', data: data.map(d => convertNumberFromUsd(d.amount)), backgroundColor: '#3b82f6' }]
            },
            options: { responsive: true, scales: { y: { beginAtZero: true } } }
        });
    }
    if (ctxCum && data?.length) {
        if (dividendCumulativeChart) dividendCumulativeChart.destroy();
        dividendCumulativeChart = new Chart(ctxCum, {
            type: 'line',
            data: {
                labels: data.map(d => d.year),
                datasets: [{ label: 'Cumulative', data: data.map(d => convertNumberFromUsd(d.cumulativeAmount)), borderColor: '#22c55e', fill: true, tension: 0.3 }]
            },
            options: { responsive: true, scales: { y: { beginAtZero: true } } }
        });
    }
}

async function loadPerformanceChart() {
    const userId = document.getElementById('userId').value;
    let history = [];
    try {
        history = await fetchJson(`${API}/portfolio/${userId}/performance?days=90`);
    } catch (e) {
        history = DEMO.performanceHistory.map((v, i) => ({
            date: new Date(Date.now() - (90 - i) * 86400000).toISOString().slice(0, 10),
            investedAmount: v * 0.8,
            currentValue: v
        }));
    }
    const ctx = document.getElementById('performanceChart')?.getContext('2d');
    if (!ctx || !history?.length) return;
    const labels = history.map(h => h.date || h).slice(-90);
    const invested = history.map(h => convertNumberFromUsd((typeof h === 'object' && h.investedAmount != null) ? h.investedAmount : h)).slice(-90);
    const values = history.map(h => convertNumberFromUsd((typeof h === 'object' && h.currentValue != null) ? h.currentValue : h)).slice(-90);
    if (performanceChart) performanceChart.destroy();
    performanceChart = new Chart(ctx, {
        type: 'line',
        data: {
            labels,
            datasets: [
                { label: 'Portfolio Value', data: values, borderColor: '#3b82f6', fill: true, tension: 0.3 },
                { label: 'Invested', data: invested, borderColor: '#ef4444', borderDash: [5, 5], fill: false }
            ]
        },
        options: { responsive: true, scales: { y: { beginAtZero: false } }, plugins: { legend: { position: 'top' } } }
    });
}

async function loadTrendingStocks() {
    const el = document.getElementById('trendingStocks');
    const data = await fetchWithDemo(`${API}/market/trending`, DEMO.trending);
    if (!data?.length) {
        el.innerHTML = '<div class="loading">No trending data available.</div>';
        return;
    }
    el.innerHTML = (useDemoData ? '<div class="demo-badge">Demo Data</div>' : '') + data.slice(0, 12).map(s => `
        <div class="trending-card">
            <div class="symbol">${s.symbol}</div>
            <div class="name">${s.name || s.symbol}</div>
            <div class="price">${formatMoney(s.price)}</div>
            <div class="change ${(s.changePercent ?? 0) >= 0 ? 'positive' : 'negative'}">
                ${(s.changePercent ?? 0) >= 0 ? '+' : ''}${s.changePercent ?? 0}%
            </div>
        </div>
    `).join('');
}

async function loadTransactions() {
    const el = document.getElementById('transactions');
    const userId = document.getElementById('userId').value;
    const data = await fetchWithDemo(`${API}/transactions/user/${userId}`, DEMO.transactions);
    if (!data?.length) {
        el.innerHTML = '<p class="loading">No transactions yet.</p>';
        return;
    }
    el.innerHTML = (useDemoData ? '<p class="demo-badge" style="margin-bottom:12px">Demo Data</p>' : '') + `
        <table>
            <thead><tr><th>Date</th><th>Symbol</th><th>Type</th><th>Amount</th><th>Shares</th><th>Charge</th></tr></thead>
            <tbody>
                ${data.slice(0, 15).map(t => `
                    <tr>
                        <td>${t.date ? new Date(t.date).toLocaleDateString() : '-'}</td>
                        <td>${t.stockSymbol || '-'}</td>
                        <td class="type-${(t.type || '').toLowerCase()}">${t.type || '-'}</td>
                        <td>${formatMoney(t.price)}</td>
                        <td>${t.quantity ?? '-'}</td>
                        <td class="${(t.profitLoss ?? 0) >= 0 ? 'type-buy' : 'type-sell'}">${t.profitLoss != null ? (t.profitLoss >= 0 ? '+' : '') + formatMoney(t.profitLoss) : '-'}</td>
                    </tr>
                `).join('')}
            </tbody>
        </table>
    `;
}

async function loadDashboard() {
    try {
        await Promise.all([
            loadSummary(),
            loadDiversification(),
            loadDividends(),
            loadPerformanceChart(),
            loadTrendingStocks(),
            loadTransactions()
        ]);
    } catch (e) {
        console.error(e);
    }
}

// ============ STOCK SEARCH ============
async function searchStockInputValue(inputValue) {
    const input = inputValue.trim();
    if (!input) return null;
    let data;
    try {
        data = await fetchJson(`${API}/market/stocks/quote/${encodeURIComponent(input.toUpperCase())}`);
    } catch (e) {
        const demoQuote = DEMO.trending.find(s => s.symbol.toUpperCase() === input.toUpperCase());
        data = demoQuote ? {
            symbol: demoQuote.symbol,
            name: demoQuote.name,
            price: demoQuote.price,
            change: demoQuote.change,
            changePercent: demoQuote.changePercent,
            exchange: 'Demo'
        } : null;
    }
    return data;
}

async function renderStockQuoteInline(input, targetElId = 'globalSearchResult') {
    const el = document.getElementById(targetElId);
    el.innerHTML = '<div class="loading">Fetching quote...</div>';
    const data = await searchStockInputValue(input);
    if (data) {
        el.innerHTML = `
            <div class="quote-card">
                <h4>${data.name || data.symbol}</h4>
                <div class="symbol">${data.symbol} • ${data.exchange || 'N/A'}</div>
                <div class="quote-details">
                    <span class="label">Price:</span><span>${formatMoney(data.price)}</span>
                    <span class="label">Change:</span><span class="${(data.changePercent ?? 0) >= 0 ? 'type-buy' : 'type-sell'}">${data.change ?? 0} (${data.changePercent ?? 0}%)</span>
                </div>
                <div style="margin-top:8px; display:flex; justify-content:flex-end; gap:8px;">
                    <button type="button" class="btn-primary" data-star-symbol="${data.symbol}">★ Watch</button>
                </div>
            </div>
        `;
        // Wire star button
        const btn = el.querySelector('[data-star-symbol]');
        btn?.addEventListener('click', async () => {
            await addSymbolToWatchlist(data.symbol);
        });
    } else {
        el.innerHTML = '<div class="error">Stock not found. Try a valid symbol (e.g. AAPL, MSFT).</div>';
    }
}

async function loadStockHistoryChart(symbol) {
    let history = [];
    try {
        history = await fetchJson(`${API}/market/stocks/${encodeURIComponent(symbol)}/history?days=365`);
    } catch (e) {}
    if (!history?.length) {
        const basePrice = DEMO.trending.find(s => s.symbol === symbol)?.price ?? 100;
        history = Array.from({ length: 90 }, (_, i) => ({
            date: new Date(Date.now() - (90 - i) * 86400000).toISOString().slice(0, 10),
            close: basePrice * (0.9 + (i / 90) * 0.2 + Math.sin(i / 15) * 0.05)
        }));
    }
    const ctx = document.getElementById('stockHistoryChart')?.getContext('2d');
    if (!ctx || !history?.length) return;
    if (stockHistoryChart) stockHistoryChart.destroy();
    stockHistoryChart = new Chart(ctx, {
        type: 'line',
        data: {
            labels: history.map(h => h.date || h),
            datasets: [{ label: 'Close', data: history.map(h => convertNumberFromUsd((typeof h === 'object' && h.close != null) ? h.close : h)), borderColor: '#3b82f6', fill: true, tension: 0.3 }]
        },
        options: { responsive: true, scales: { y: { beginAtZero: false } } }
    });
}

async function loadStockSection() {
    const input = document.getElementById('stockSearchInput').value.trim();
    if (input) {
        const data = await searchStockInputValue(input);
        const el = document.getElementById('stockQuoteResult');
        if (data) {
            el.innerHTML = `
                <div class="quote-card">
                    <h4>${data.name || data.symbol}</h4>
                    <div class="symbol">${data.symbol} • ${data.exchange || 'N/A'}</div>
                    <div class="quote-details">
                        <span class="label">Price:</span><span>${formatMoney(data.price)}</span>
                        <span class="label">Change:</span><span class="${(data.changePercent ?? 0) >= 0 ? 'type-buy' : 'type-sell'}">${data.change ?? 0} (${data.changePercent ?? 0}%)</span>
                    </div>
                    <div style="margin-top:8px; display:flex; justify-content:flex-end; gap:8px;">
                        <button type="button" class="btn-primary" data-star-symbol="${data.symbol}">★ Watch</button>
                    </div>
                </div>
            `;
            document.getElementById('stockHistorySection').style.display = 'block';
            loadStockHistoryChart(input.toUpperCase());
            // Prefill buy form
            document.getElementById('buySelectedSymbol').textContent = data.symbol;
            const sellSpan = document.getElementById('sellSelectedSymbol');
            if (sellSpan) sellSpan.textContent = data.symbol;
            document.getElementById('buyPrice').value = data.price;
            // try to map symbol to stockId if local stock list available; otherwise auto-create
            const stocks = window._allStocks || [];
            let found = stocks.find(s => s.symbol === data.symbol || s.symbol.toUpperCase() === data.symbol.toUpperCase());
            if (!found) {
                try {
                    // Try to fetch existing stock by symbol
                    found = await fetchJson(`${API}/stocks/${encodeURIComponent(data.symbol)}`);
                } catch (e) {
                    // If not found, create a minimal stock record so user can trade it
                    try {
                        const payload = {
                            symbol: data.symbol,
                            companyName: data.name || data.symbol,
                            sector: 'OTHER',
                            lastKnownPrice: data.price
                        };
                        found = await fetchJson(`${API}/stocks`, {
                            method: 'POST',
                            headers: { 'Content-Type': 'application/json' },
                            body: JSON.stringify(payload)
                        });
                    } catch (_) {
                        found = null;
                    }
                }
                if (found) {
                    window._allStocks = window._allStocks || [];
                    window._allStocks.unshift(found);
                }
            }
            if (found && found.id) {
                document.getElementById('buyStockId').value = found.id;
            }
            // wire watch button after we know the stock id
            const starBtn = document.getElementById('stockQuoteResult').querySelector('[data-star-symbol]');
            starBtn?.addEventListener('click', async () => {
                await addSymbolToWatchlist(data.symbol);
            });
        } else {
            document.getElementById('stockQuoteResult').innerHTML = '<div class="error">Stock not found. Try a valid symbol (e.g. AAPL, MSFT).</div>';
            document.getElementById('stockHistorySection').style.display = 'none';
        }
    } else {
        document.getElementById('stockQuoteResult').innerHTML = '<div class="loading">Enter a symbol above to search.</div>';
        document.getElementById('stockHistorySection').style.display = 'none';
    }
    // load stock types bar from backend stocks list
    try {
        const stocks = await fetchWithDemo(`${API}/stocks`, []);
        window._allStocks = stocks;
        renderStockTypesBar(stocks);
        populateSectorStockFilter(stocks);
    } catch (e) {
        // ignore
    }
    await loadWatchlist();
}

// helper used by inline onclick in stockTypesBar
window.selectStockFromBar = function(stockId, symbol) {
    document.getElementById('stockSearchInput').value = symbol;
    document.getElementById('buyStockId').value = stockId;
    document.getElementById('buySelectedSymbol').textContent = symbol;
    const sellSpan = document.getElementById('sellSelectedSymbol');
    if (sellSpan) sellSpan.textContent = symbol;
    loadStockSection();
}

async function addSymbolToWatchlist(symbol) {
    const userId = parseInt(document.getElementById('userId')?.value || '0');
    if (!userId) {
        alert('Select a user first.');
        return;
    }
    try {
        // Ensure we know the stockId
        const stocks = window._allStocks || [];
        let found = stocks.find(s => s.symbol === symbol || s.symbol.toUpperCase() === symbol.toUpperCase());
        if (!found) {
            found = await fetchJson(`${API}/stocks/${encodeURIComponent(symbol)}`);
        }
        const payload = { userId, stockId: found.id };
        await fetchJson(`${API}/watchlist`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        await loadWatchlist();
        alert('Added to watchlist');
    } catch (e) {
        alert('Failed to add to watchlist: ' + (e.message || e));
    }
}

function renderStockTypesBar(stocks) {
    const bar = document.getElementById('stockTypesBar');
    if (!bar) return;
    if (!stocks.length) {
        bar.innerHTML = '<div class="loading">No stocks available.</div>';
        return;
    }
    bar.innerHTML = stocks.slice(0, 50).map(s => `
        <div class="stock-type-pill" data-id="${s.id}" data-symbol="${s.symbol}" onclick="selectStockFromBar(${s.id}, '${s.symbol.replace("'","\\'")}')">${s.symbol}</div>
    `).join('');
}

function populateSectorStockFilter(stocks) {
    const sectorSelect = document.getElementById('sectorFilter');
    const stockSelect = document.getElementById('sectorStockFilter');
    if (!stockSelect) return;
    const sector = sectorSelect?.value || '';
    const filtered = sector ? stocks.filter(s => s.sector === sector) : stocks;
    if (!filtered.length) {
        stockSelect.innerHTML = '<option value="">No stocks in this sector</option>';
        return;
    }
    stockSelect.innerHTML = '<option value="">Select a stock...</option>' + filtered.map(s =>
        `<option value="${s.id}">${s.symbol} - ${s.companyName || ''}</option>`
    ).join('');
}

// ============ MAIN SEARCH BAR ============
// Render inline global results instead of forcing navigation to stock section
document.getElementById('searchBtn')?.addEventListener('click', async () => {
    const q = document.getElementById('searchInput').value.trim();
    if (!q) return;
    // Try to fetch market quote and render inline
    await renderStockQuoteInline(q, 'globalSearchResult');
});

document.getElementById('searchInput')?.addEventListener('keypress', (e) => {
    if (e.key === 'Enter') document.getElementById('searchBtn').click();
});

// ============ ADD STOCK & BUY FLOW ============
document.getElementById('addStockBtn')?.addEventListener('click', async () => {
    const symbol = document.getElementById('newStockSymbol').value.trim();
    const name = document.getElementById('newStockName').value.trim();
    const sector = document.getElementById('newStockSector').value || 'OTHER';
    const price = parseFloat(document.getElementById('newStockPrice').value || '0');
    if (!symbol || !name) {
        alert('Symbol and Company Name are required');
        return;
    }
    try {
        const stockType = document.getElementById('tradeStockType')?.value || 'COMMON';
        const payload = { symbol, companyName: name, sector, lastKnownPrice: price, stockType };
        const created = await fetchJson(`${API}/stocks`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload) });
        // update local stocks bar
        window._allStocks = window._allStocks || [];
        window._allStocks.unshift(created);
        alert('Stock added');
        loadStockSection();
    } catch (e) {
        alert('Failed to add stock: ' + (e.message || e));
    }
});

// Buy confirm -> record transaction then update holdings & dashboard
document.getElementById('buyConfirmBtn')?.addEventListener('click', async () => {
    if (document.getElementById('tradeMode')?.value === 'readOnly') {
        alert('You are in read-only mode. Switch mode to place trades.');
        return;
    }
    const userId = parseInt(document.getElementById('userId').value);
    const stockId = parseInt(document.getElementById('buyStockId').value || '0');
    const quantity = parseInt(document.getElementById('buyQuantity').value || '0');
    const price = parseFloat(document.getElementById('buyPrice').value || '0');
    if (!userId || !stockId || !quantity || !price) { alert('Please select a stock and enter quantity & price'); return; }
    try {
        const stockType = document.getElementById('tradeStockType')?.value || 'COMMON';
        // First create a transaction (backend will call holdingService.buyStock internally)
        const txPayload = { userId, stockId, type: 'BUY', quantity, price, stockType };
        const savedTx = await fetchJson(`${API}/transactions`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(txPayload) });
        alert('Purchase successful');
        // refresh dashboard and holdings
        loadDashboard();
        loadStockSection();
    } catch (e) {
        alert('Buy failed: ' + (e.message || e));
    }
});

// Sell confirm -> record transaction then update holdings & dashboard
document.getElementById('sellConfirmBtn')?.addEventListener('click', async () => {
    if (document.getElementById('tradeMode')?.value === 'readOnly') {
        alert('You are in read-only mode. Switch mode to place trades.');
        return;
    }
    const userId = parseInt(document.getElementById('userId').value);
    const stockId = parseInt(document.getElementById('buyStockId').value || '0');
    const quantity = parseInt(document.getElementById('sellQuantity').value || '0');
    const price = parseFloat(document.getElementById('sellPrice').value || '0');
    if (!userId || !stockId || !quantity || !price) { alert('Please select a stock and enter quantity & price'); return; }
    try {
        const stockType = document.getElementById('tradeStockType')?.value || 'COMMON';
        const txPayload = { userId, stockId, type: 'SELL', quantity, price, stockType };
        await fetchJson(`${API}/transactions`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(txPayload) });
        alert('Sell successful');
        loadDashboard();
        loadStockSection();
    } catch (e) {
        alert('Sell failed: ' + (e.message || e));
    }
});

// ============ MUTUAL FUNDS ============
async function loadMutualFunds() {
    const el = document.getElementById('mutualFunds');
    const data = await fetchWithDemo(`${API}/market/mutual-funds`, DEMO.trending.slice(0, 6));
    el.innerHTML = data?.length ? data.map(f => `
        <div class="trending-card">
            <div class="symbol">${f.symbol}</div>
            <div class="name">${f.name || f.symbol}</div>
            <div class="price">${formatMoney(f.price)}</div>
            <div class="change ${(f.changePercent ?? 0) >= 0 ? 'positive' : 'negative'}">${f.changePercent ?? 0}%</div>
        </div>
    `).join('') : '<div class="loading">No mutual fund data available.</div>';
}

// ============ NEWS ============
async function loadNews() {
    const el = document.getElementById('newsList');
    const data = await fetchWithDemo(`${API}/market/news`, DEMO.news);
    el.innerHTML = data?.length ? data.map(n => `
        <div class="news-card">
            <h4>${n.title}</h4>
            <div class="meta">${n.publisher || ''} • ${n.publishedAt ? new Date(n.publishedAt).toLocaleString() : ''}</div>
            <p>${n.summary || ''}</p>
        </div>
    `).join('') : '<div class="loading">No news available.</div>';
}

// ============ CRYPTO ============
async function loadCrypto() {
    const el = document.getElementById('cryptoRates');
    const data = await fetchWithDemo(`${API}/market/crypto`, DEMO.crypto);
    el.innerHTML = data?.length ? data.map(c => `
        <div class="crypto-card">
            <div class="symbol">${(c.symbol || '').replace('-USD', '') || c.symbol}</div>
            <div class="name">${c.name || ''}</div>
            <div class="price">${formatMoney(c.price)}</div>
            <div class="change ${(c.changePercent ?? 0) >= 0 ? 'positive' : 'negative'}">${c.changePercent ?? 0}%</div>
        </div>
    `).join('') : '<div class="loading">No crypto data available.</div>';
}

// ============ WATCHLIST ============
async function loadWatchlist() {
    const userId = parseInt(document.getElementById('userId')?.value || '0');
    const container = document.getElementById('watchlistContainer');
    if (!container || !userId) return;
    container.innerHTML = '<div class="loading">Loading watchlist...</div>';
    try {
        const data = await fetchWithDemo(`${API}/watchlist/user/${userId}`, []);
        if (!data?.length) {
            container.innerHTML = '<div class="loading">No watchlist items yet. Use the star icon on quotes to add stocks.</div>';
            return;
        }
        container.innerHTML = `
            <table>
                <thead>
                    <tr><th>Symbol</th><th>Name</th><th>Price</th><th>Change</th><th></th></tr>
                </thead>
                <tbody>
                    ${data.map(w => `
                        <tr>
                            <td>${w.stockSymbol}</td>
                            <td>${w.companyName || ''}</td>
                            <td>${formatMoney(w.currentPrice)}</td>
                            <td class="${(w.percentChange ?? 0) >= 0 ? 'type-buy' : 'type-sell'}">
                                ${(w.dayChange ?? 0) >= 0 ? '+' : ''}${w.dayChange ?? 0} (${w.percentChange ?? 0}%)
                            </td>
                            <td><button class="btn-link" data-watchlist-remove="${w.stockId}">Remove</button></td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>
        `;
        // Wire remove buttons
        container.querySelectorAll('[data-watchlist-remove]').forEach(btn => {
            btn.addEventListener('click', async () => {
                const stockId = btn.getAttribute('data-watchlist-remove');
                try {
                    await fetchJson(`${API}/watchlist/user/${userId}/stock/${stockId}`, { method: 'DELETE' });
                    loadWatchlist();
                } catch (_) {
                    alert('Failed to remove from watchlist');
                }
            });
        });
    } catch (e) {
        container.innerHTML = '<div class="error">Failed to load watchlist.</div>';
    }
}

// ============ REFRESH & AUTO-UPDATE ============
document.getElementById('userId')?.addEventListener('change', () => {
    loadDashboard();
    if (document.querySelector('.section.active')?.id === 'stock') {
        loadStockSection();
    }
});

document.getElementById('stockSearchBtn')?.addEventListener('click', loadStockSection);

// Auto-refresh
function startAutoRefresh() {
    if (refreshIntervalId) clearInterval(refreshIntervalId);
    const sec = parseInt(document.getElementById('refreshInterval')?.value || 60) * 1000;
    refreshIntervalId = setInterval(() => {
        const section = document.querySelector('.section.active')?.id;
        if (section === 'dashboard') loadDashboard();
        if (section === 'crypto') loadCrypto();
    }, sec);
}

document.getElementById('refreshInterval')?.addEventListener('change', startAutoRefresh);

// Theme and currency handling
function applyTheme(t) {
    if (t === 'light') {
        document.documentElement.style.setProperty('--bg-primary', '#f7fafc');
        document.documentElement.style.setProperty('--bg-secondary', '#ffffff');
        document.documentElement.style.setProperty('--bg-card', '#ffffff');
        document.documentElement.style.setProperty('--text-primary', '#0f172a');
        document.documentElement.style.setProperty('--text-secondary', '#334155');
    } else {
        // reset to dark defaults
        document.documentElement.style.setProperty('--bg-primary', '#0d0d0f');
        document.documentElement.style.setProperty('--bg-secondary', '#16161a');
        document.documentElement.style.setProperty('--bg-card', '#1c1c21');
        document.documentElement.style.setProperty('--text-primary', '#f4f4f5');
        document.documentElement.style.setProperty('--text-secondary', '#a1a1aa');
    }
    localStorage.setItem('theme', t);
}

document.getElementById('themeSelect')?.addEventListener('change', (e) => {
    theme = e.target.value;
    applyTheme(theme);
});

document.getElementById('currencyDisplay')?.addEventListener('change', (e) => {
    currency = e.target.value;
    localStorage.setItem('currency', currency);
    // refresh UI numbers
    loadDashboard();
    loadStockSection();
});

// Sector filter interactions
document.getElementById('sectorFilter')?.addEventListener('change', () => {
    const stocks = window._allStocks || [];
    populateSectorStockFilter(stocks);
});

document.getElementById('sectorStockFilter')?.addEventListener('change', (e) => {
    const stockId = parseInt(e.target.value || '0');
    if (!stockId) return;
    const stocks = window._allStocks || [];
    const found = stocks.find(s => s.id === stockId);
    if (!found) return;
    document.getElementById('stockSearchInput').value = found.symbol;
    document.getElementById('buyStockId').value = found.id;
    document.getElementById('buySelectedSymbol').textContent = found.symbol;
    const sellSpan = document.getElementById('sellSelectedSymbol');
    if (sellSpan) sellSpan.textContent = found.symbol;
    loadStockSection();
});

// ============ USERS ============
async function loadUsersIntoSelector() {
    const select = document.getElementById('userId');
    if (!select) return;
    try {
        const users = await fetchJson(`${API}/users`);
        if (!Array.isArray(users) || !users.length) return;
        select.innerHTML = users.map(u => {
            const label = u.name ? `${u.name} (id: ${u.id})` : `User ${u.id}`;
            return `<option value="${u.id}">${label}</option>`;
        }).join('');
    } catch (e) {
        // if backend fails, keep whatever options are already there
    }
}

document.getElementById('createUserBtn')?.addEventListener('click', async () => {
    const name = document.getElementById('newUserName').value.trim();
    const email = document.getElementById('newUserEmail').value.trim();
    if (!name || !email) {
        alert('Name and email are required');
        return;
    }
    try {
        await fetchJson(`${API}/users`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ name, email })
        });
        document.getElementById('newUserName').value = '';
        document.getElementById('newUserEmail').value = '';
        await loadUsersIntoSelector();
        alert('User created. You can now select it in the header.');
    } catch (e) {
        alert('Failed to create user: ' + (e.message || e));
    }
});

// ============ CHATBOT ============
function appendChatMessage(text, sender) {
    const container = document.getElementById('chatbotMessages');
    if (!container) return;
    const div = document.createElement('div');
    div.className = `chatbot-message ${sender}`;
    div.textContent = text;
    container.appendChild(div);
    container.scrollTop = container.scrollHeight;
}

async function sendChatMessage() {
    const input = document.getElementById('chatbotInput');
    const message = input.value.trim();
    if (!message) return;
    appendChatMessage(message, 'user');
    input.value = '';

    const userId = parseInt(document.getElementById('userId')?.value || '0');
    try {
        const res = await fetchJson(`${API}/chat`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ userId, message })
        });
        appendChatMessage(res.reply || 'Sorry, I could not process that.', 'bot');
    } catch (e) {
        appendChatMessage('Sorry, something went wrong while contacting the assistant.', 'bot');
    }
}

document.getElementById('chatbotSend')?.addEventListener('click', sendChatMessage);
document.getElementById('chatbotInput')?.addEventListener('keypress', (e) => {
    if (e.key === 'Enter') {
        e.preventDefault();
        sendChatMessage();
    }
});

const chatbotToggle = document.getElementById('chatbotToggle');
const chatbotPanel = document.getElementById('chatbotPanel');
const chatbotClose = document.getElementById('chatbotClose');

chatbotToggle?.addEventListener('click', () => {
    chatbotPanel?.classList.add('open');
});

chatbotClose?.addEventListener('click', () => {
    chatbotPanel?.classList.remove('open');
});

// Initialize saved preferences
applyTheme(theme);
document.getElementById('themeSelect').value = theme;
document.getElementById('currencyDisplay').value = currency;

// ============ INIT ============
loadUsersIntoSelector();
loadDashboard();
startAutoRefresh();
