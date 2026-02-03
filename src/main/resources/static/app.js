// Portfolio Dashboard - Main Application
const API_BASE = (!window.location.origin || window.location.origin === 'null' || window.location.protocol === 'file:')
    ? 'http://localhost:8080' : window.location.origin;
const API = `${API_BASE}/api`;

let performanceChart, diversificationChart, dividendBarChart, dividendCumulativeChart, stockHistoryChart;
let useDemoData = false;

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
    forex: [
        { symbol: 'USDEUR', rate: 0.9245 },
        { symbol: 'USDGBP', rate: 0.7923 },
        { symbol: 'USDJPY', rate: 149.85 },
        { symbol: 'USDCHF', rate: 0.8782 },
        { symbol: 'AUDUSD', rate: 0.6521 }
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
        if (section === 'forex') loadForex();
        if (section === 'crypto') loadCrypto();
    });
});

// ============ UTILITIES ============
function formatMoney(n) {
    if (n == null) return '-';
    return '$' + Number(n).toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

async function fetchJson(url) {
    const res = await fetch(url);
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
                datasets: [{ label: 'Dividend', data: data.map(d => d.amount), backgroundColor: '#3b82f6' }]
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
                datasets: [{ label: 'Cumulative', data: data.map(d => d.cumulativeAmount), borderColor: '#22c55e', fill: true, tension: 0.3 }]
            },
            options: { responsive: true, scales: { y: { beginAtZero: true } } }
        });
    }
}

async function loadPerformanceChart() {
    const trending = await fetchWithDemo(`${API}/market/trending`, DEMO.trending);
    let history = [];
    if (trending?.length && !useDemoData) {
        try {
            history = await fetchJson(`${API}/market/stocks/${trending[0].symbol}/history?days=365`);
        } catch (e) {}
    }
    if (!history?.length) {
        history = DEMO.performanceHistory.map((v, i) => ({
            date: new Date(Date.now() - (90 - i) * 86400000).toISOString().slice(0, 10),
            close: v
        }));
    }
    const ctx = document.getElementById('performanceChart')?.getContext('2d');
    if (!ctx || !history?.length) return;
    const labels = history.map(h => h.date || h).slice(-90);
    const closes = history.map(h => (typeof h === 'object' && h.close != null) ? h.close : h).slice(-90);
    if (performanceChart) performanceChart.destroy();
    performanceChart = new Chart(ctx, {
        type: 'line',
        data: {
            labels,
            datasets: [
                { label: 'Portfolio Value', data: closes, borderColor: '#3b82f6', fill: true, tension: 0.3 },
                { label: 'Invested', data: closes.map(() => closes[0]), borderColor: '#ef4444', borderDash: [5, 5], fill: false }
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
async function searchStock() {
    const input = document.getElementById('stockSearchInput').value.trim();
    if (!input) return;
    const el = document.getElementById('stockQuoteResult');
    el.innerHTML = '<div class="loading">Fetching quote...</div>';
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
    if (data) {
        el.innerHTML = `
            <div class="quote-card">
                <h4>${data.name || data.symbol}</h4>
                <div class="symbol">${data.symbol} • ${data.exchange || 'N/A'}</div>
                <div class="quote-details">
                    <span class="label">Price:</span><span>${formatMoney(data.price)}</span>
                    <span class="label">Change:</span><span class="${(data.changePercent ?? 0) >= 0 ? 'type-buy' : 'type-sell'}">${data.change ?? 0} (${data.changePercent ?? 0}%)</span>
                </div>
            </div>
        `;
        document.getElementById('stockHistorySection').style.display = 'block';
        loadStockHistoryChart(input.toUpperCase());
    } else {
        el.innerHTML = '<div class="error">Stock not found. Try a valid symbol (e.g. AAPL, MSFT).</div>';
        document.getElementById('stockHistorySection').style.display = 'none';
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
            datasets: [{ label: 'Close', data: history.map(h => (typeof h === 'object' && h.close != null) ? h.close : h), borderColor: '#3b82f6', fill: true, tension: 0.3 }]
        },
        options: { responsive: true, scales: { y: { beginAtZero: false } } }
    });
}

async function loadStockSection() {
    const input = document.getElementById('stockSearchInput').value.trim();
    if (input) searchStock();
    else {
        document.getElementById('stockQuoteResult').innerHTML = '<div class="loading">Enter a symbol above to search.</div>';
        document.getElementById('stockHistorySection').style.display = 'none';
    }
    const el = document.getElementById('popularStocks');
    const data = await fetchWithDemo(`${API}/market/trending`, DEMO.trending);
    el.innerHTML = data?.slice(0, 12).map(s => `
        <div class="trending-card" style="cursor:pointer" onclick="document.getElementById('stockSearchInput').value='${s.symbol}';searchStock()">
            <div class="symbol">${s.symbol}</div>
            <div class="name">${s.name || ''}</div>
            <div class="price">${formatMoney(s.price)}</div>
            <div class="change ${(s.changePercent ?? 0) >= 0 ? 'positive' : 'negative'}">${(s.changePercent ?? 0) >= 0 ? '+' : ''}${s.changePercent ?? 0}%</div>
        </div>
    `).join('') || '<div class="loading">No data</div>';
}

// ============ MAIN SEARCH BAR ============
document.getElementById('searchBtn')?.addEventListener('click', () => {
    const q = document.getElementById('searchInput').value.trim();
    if (!q) return;
    document.querySelector('.nav-item[data-section="stock"]').click();
    document.getElementById('stockSearchInput').value = q;
    searchStock();
});

document.getElementById('searchInput')?.addEventListener('keypress', (e) => {
    if (e.key === 'Enter') document.getElementById('searchBtn').click();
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

// ============ FOREX ============
async function loadForex() {
    const el = document.getElementById('forexRates');
    const data = await fetchWithDemo(`${API}/market/forex`, DEMO.forex);
    el.innerHTML = data?.length ? data.map(f => `
        <div class="forex-card">
            <div class="pair">${f.symbol}</div>
            <div class="rate">${Number(f.rate).toFixed(4)}</div>
        </div>
    `).join('') : '<div class="loading">No forex data available.</div>';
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

// ============ REFRESH & AUTO-UPDATE ============
document.getElementById('refreshBtn')?.addEventListener('click', () => {
    const section = document.querySelector('.section.active')?.id;
    if (section === 'dashboard') loadDashboard();
    if (section === 'stock') loadStockSection();
    if (section === 'mutual-fund') loadMutualFunds();
    if (section === 'news') loadNews();
    if (section === 'forex') loadForex();
    if (section === 'crypto') loadCrypto();
});

document.getElementById('userId')?.addEventListener('change', loadDashboard);

document.getElementById('stockSearchBtn')?.addEventListener('click', searchStock);

// Auto-refresh
function startAutoRefresh() {
    if (refreshIntervalId) clearInterval(refreshIntervalId);
    const sec = parseInt(document.getElementById('refreshInterval')?.value || 60) * 1000;
    refreshIntervalId = setInterval(() => {
        const section = document.querySelector('.section.active')?.id;
        if (section === 'dashboard') loadDashboard();
        if (section === 'forex') loadForex();
        if (section === 'crypto') loadCrypto();
    }, sec);
}

document.getElementById('refreshInterval')?.addEventListener('change', startAutoRefresh);

// ============ INIT ============
loadDashboard();
startAutoRefresh();
