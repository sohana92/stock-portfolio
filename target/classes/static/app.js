// Portfolio Dashboard - Main Application
const API_BASE = (window.location.origin || 'http://localhost:8080');
const API = `${API_BASE}/api`;

let performanceChart, diversificationChart, dividendBarChart, dividendCumulativeChart, stockHistoryChart;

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

// ============ DASHBOARD ============
async function loadSummary() {
    const userId = document.getElementById('userId').value;
    try {
        const data = await fetchJson(`${API}/portfolio/${userId}/summary`);
        document.getElementById('invested').textContent = formatMoney(data.investedAmount);
        document.getElementById('currentValue').textContent = formatMoney(data.currentValue);
        const plEl = document.getElementById('profitLoss');
        plEl.textContent = formatMoney(data.profitLoss);
        plEl.className = 'stat-value ' + (data.profitLoss >= 0 ? 'positive' : 'negative');
    } catch (e) {
        document.getElementById('invested').textContent = '-';
        document.getElementById('currentValue').textContent = '-';
        document.getElementById('profitLoss').textContent = '-';
    }
}

async function loadDiversification() {
    const userId = document.getElementById('userId').value;
    try {
        const data = await fetchJson(`${API}/portfolio/${userId}/diversification`);
        const ctx = document.getElementById('diversificationChart')?.getContext('2d');
        if (!ctx) return;
        if (diversificationChart) diversificationChart.destroy();
        const labels = data.map(d => d.sector?.replace(/_/g, ' ') || 'Other');
        const values = data.map(d => d.percentage ?? 0);
        const colors = ['#3b82f6', '#22c55e', '#f59e0b', '#ef4444', '#8b5cf6', '#ec4899', '#06b6d4', '#84cc16', '#64748b'];
        diversificationChart = new Chart(ctx, {
            type: 'doughnut',
            data: {
                labels,
                datasets: [{ data: values, backgroundColor: colors.slice(0, data.length) }]
            },
            options: {
                responsive: true,
                plugins: { legend: { position: 'right' } }
            }
        });
    } catch (e) {
        initEmptyDiversification();
    }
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
    try {
        const data = await fetchJson(`${API}/portfolio/${userId}/dividends`);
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
    } catch (e) {
        if (dividendBarChart) dividendBarChart.destroy();
        if (dividendCumulativeChart) dividendCumulativeChart.destroy();
    }
}

async function loadPerformanceChart() {
    try {
        const trending = await fetchJson(`${API}/market/trending`);
        if (!trending?.length) return;
        const symbol = trending[0].symbol;
        const history = await fetchJson(`${API}/market/stocks/${symbol}/history?days=365`);
        if (!history?.length) return;
        const ctx = document.getElementById('performanceChart')?.getContext('2d');
        if (!ctx) return;
        if (performanceChart) performanceChart.destroy();
        const labels = history.map(h => h.date).slice(-90);
        const closes = history.map(h => h.close).slice(-90);
        performanceChart = new Chart(ctx, {
            type: 'line',
            data: {
                labels,
                datasets: [
                    { label: 'Portfolio Value', data: closes, borderColor: '#3b82f6', fill: true, tension: 0.3 },
                    { label: 'Invested', data: closes.map((_, i) => closes[0]), borderColor: '#ef4444', borderDash: [5, 5], fill: false }
                ]
            },
            options: {
                responsive: true,
                scales: { y: { beginAtZero: false } },
                plugins: { legend: { position: 'top' } }
            }
        });
    } catch (e) {
        console.warn('Performance chart:', e);
    }
}

async function loadTrendingStocks() {
    const el = document.getElementById('trendingStocks');
    try {
        const data = await fetchJson(`${API}/market/trending`);
        if (!data?.length) {
            el.innerHTML = '<div class="loading">No trending data available.</div>';
            return;
        }
        el.innerHTML = data.slice(0, 12).map(s => `
            <div class="trending-card">
                <div class="symbol">${s.symbol}</div>
                <div class="name">${s.name || s.symbol}</div>
                <div class="price">${formatMoney(s.price)}</div>
                <div class="change ${(s.changePercent ?? 0) >= 0 ? 'positive' : 'negative'}">
                    ${(s.changePercent ?? 0) >= 0 ? '+' : ''}${s.changePercent ?? 0}%
                </div>
            </div>
        `).join('');
    } catch (e) {
        el.innerHTML = '<div class="error">Failed to load trending stocks. Is the backend running?</div>';
    }
}

async function loadTransactions() {
    const el = document.getElementById('transactions');
    const userId = document.getElementById('userId').value;
    try {
        const data = await fetchJson(`${API}/transactions/user/${userId}`);
        if (!data?.length) {
            el.innerHTML = '<p class="loading">No transactions yet.</p>';
            return;
        }
        el.innerHTML = `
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
    } catch (e) {
        el.innerHTML = '<p class="loading">No transactions yet.</p>';
    }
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
    try {
        const data = await fetchJson(`${API}/market/stocks/quote/${encodeURIComponent(input.toUpperCase())}`);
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
    } catch (e) {
        el.innerHTML = '<div class="error">Stock not found. Try a valid symbol (e.g. AAPL, MSFT).</div>';
        document.getElementById('stockHistorySection').style.display = 'none';
    }
}

async function loadStockHistoryChart(symbol) {
    try {
        const history = await fetchJson(`${API}/market/stocks/${encodeURIComponent(symbol)}/history?days=365`);
        const ctx = document.getElementById('stockHistoryChart')?.getContext('2d');
        if (!ctx || !history?.length) return;
        if (stockHistoryChart) stockHistoryChart.destroy();
        stockHistoryChart = new Chart(ctx, {
            type: 'line',
            data: {
                labels: history.map(h => h.date),
                datasets: [{ label: 'Close', data: history.map(h => h.close), borderColor: '#3b82f6', fill: true, tension: 0.3 }]
            },
            options: { responsive: true, scales: { y: { beginAtZero: false } } }
        });
    } catch (e) {
        console.warn(e);
    }
}

async function loadStockSection() {
    const input = document.getElementById('stockSearchInput').value.trim();
    if (input) searchStock();
    else {
        document.getElementById('stockQuoteResult').innerHTML = '<div class="loading">Enter a symbol above to search.</div>';
        document.getElementById('stockHistorySection').style.display = 'none';
    }
    const el = document.getElementById('popularStocks');
    try {
        const data = await fetchJson(`${API}/market/trending`);
        el.innerHTML = data?.slice(0, 12).map(s => `
            <div class="trending-card" style="cursor:pointer" onclick="document.getElementById('stockSearchInput').value='${s.symbol}';searchStock()">
                <div class="symbol">${s.symbol}</div>
                <div class="name">${s.name || ''}</div>
                <div class="price">${formatMoney(s.price)}</div>
                <div class="change ${(s.changePercent ?? 0) >= 0 ? 'positive' : 'negative'}">${s.changePercent ?? 0}%</div>
            </div>
        `).join('') || '<div class="loading">No data</div>';
    } catch (e) {
        el.innerHTML = '<div class="loading">Load failed</div>';
    }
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
    try {
        const data = await fetchJson(`${API}/market/mutual-funds`);
        el.innerHTML = data?.length ? data.map(f => `
            <div class="trending-card">
                <div class="symbol">${f.symbol}</div>
                <div class="name">${f.name || f.symbol}</div>
                <div class="price">${formatMoney(f.price)}</div>
                <div class="change ${(f.changePercent ?? 0) >= 0 ? 'positive' : 'negative'}">${f.changePercent ?? 0}%</div>
            </div>
        `).join('') : '<div class="loading">No mutual fund data available.</div>';
    } catch (e) {
        el.innerHTML = '<div class="error">Failed to load mutual funds.</div>';
    }
}

// ============ NEWS ============
async function loadNews() {
    const el = document.getElementById('newsList');
    try {
        const data = await fetchJson(`${API}/market/news`);
        el.innerHTML = data?.length ? data.map(n => `
            <div class="news-card">
                <h4>${n.title}</h4>
                <div class="meta">${n.publisher || ''} • ${n.publishedAt ? new Date(n.publishedAt).toLocaleString() : ''}</div>
                <p>${n.summary || ''}</p>
            </div>
        `).join('') : '<div class="loading">No news available.</div>';
    } catch (e) {
        el.innerHTML = '<div class="loading">News feed placeholder.</div>';
    }
}

// ============ FOREX ============
async function loadForex() {
    const el = document.getElementById('forexRates');
    try {
        const data = await fetchJson(`${API}/market/forex`);
        el.innerHTML = data?.length ? data.map(f => `
            <div class="forex-card">
                <div class="pair">${f.symbol}</div>
                <div class="rate">${Number(f.rate).toFixed(4)}</div>
            </div>
        `).join('') : '<div class="loading">No forex data available.</div>';
    } catch (e) {
        el.innerHTML = '<div class="error">Failed to load forex rates.</div>';
    }
}

// ============ CRYPTO ============
async function loadCrypto() {
    const el = document.getElementById('cryptoRates');
    try {
        const data = await fetchJson(`${API}/market/crypto`);
        el.innerHTML = data?.length ? data.map(c => `
            <div class="crypto-card">
                <div class="symbol">${c.symbol?.replace('-USD', '') || c.symbol}</div>
                <div class="name">${c.name || ''}</div>
                <div class="price">${formatMoney(c.price)}</div>
                <div class="change ${(c.changePercent ?? 0) >= 0 ? 'positive' : 'negative'}">${c.changePercent ?? 0}%</div>
            </div>
        `).join('') : '<div class="loading">No crypto data available.</div>';
    } catch (e) {
        el.innerHTML = '<div class="error">Failed to load crypto prices.</div>';
    }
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
