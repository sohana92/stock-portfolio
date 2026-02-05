package com.stockportfolio.controller;

import com.stockportfolio.dto.ChatRequestDTO;
import com.stockportfolio.dto.ChatResponseDTO;
import com.stockportfolio.dto.HoldingDTO;
import com.stockportfolio.dto.PortfolioSummaryDTO;
import com.stockportfolio.dto.StockQuoteDTO;
import com.stockportfolio.service.HoldingService;
import com.stockportfolio.service.PortfolioService;
import com.stockportfolio.service.YahooFinanceDataService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin
public class ChatController {

    private final PortfolioService portfolioService;
    private final YahooFinanceDataService marketDataService;
    private final HoldingService holdingService;

    private static final Pattern SYMBOL_PATTERN = Pattern.compile("\\b([A-Z]{1,5})\\b");

    public ChatController(PortfolioService portfolioService,
                          YahooFinanceDataService marketDataService,
                          HoldingService holdingService) {
        this.portfolioService = portfolioService;
        this.marketDataService = marketDataService;
        this.holdingService = holdingService;
    }

    @PostMapping
    public ResponseEntity<ChatResponseDTO> chat(@Valid @RequestBody ChatRequestDTO request) {
        String message = request.getMessage().trim();
        String lower = message.toLowerCase(Locale.ROOT);

        // Never echo back personal identifiers (names, emails, etc.) from backend.
        // We only use numeric portfolio aggregates and public market data.

        // Portfolio summary intent
        if (lower.contains("summary") || lower.contains("portfolio")) {
            PortfolioSummaryDTO summary = portfolioService.getPortfolioSummary(request.getUserId());
            String reply = String.format(
                    "For this portfolio, invested amount is %s, current value is %s, and profit/loss is %s.",
                    summary.getInvestedAmount(), summary.getCurrentValue(), summary.getProfitLoss()
            );
            return ResponseEntity.ok(new ChatResponseDTO(reply));
        }

        // Try to detect a stock symbol (e.g. AAPL, TSLA)
        Matcher m = SYMBOL_PATTERN.matcher(message.toUpperCase(Locale.ROOT));
        if (m.find()) {
            String symbol = m.group(1);
            StockQuoteDTO quote = marketDataService.getStockQuote(symbol);
            if (quote != null) {
                StringBuilder reply = new StringBuilder(
                        String.format("%s (%s): price %s, change %s (%s%%).",
                                quote.getName(), quote.getSymbol(),
                                quote.getPrice(), quote.getChange(), quote.getChangePercent())
                );

                // Try to enrich with user-specific holding insight (no personal data)
                Long userId = request.getUserId();
                if (userId != null) {
                    List<HoldingDTO> holdings = holdingService.getHoldingsByUser(userId);
                    HoldingDTO holding = holdings.stream()
                            .filter(h -> symbol.equalsIgnoreCase(h.getStockSymbol()))
                            .findFirst()
                            .orElse(null);

                    if (holding != null) {
                        BigDecimal qty = holding.getQuantity() != null ? holding.getQuantity() : BigDecimal.ZERO;
                        BigDecimal invested = holding.getAvgBuyPrice() != null
                                ? holding.getAvgBuyPrice().multiply(qty)
                                : BigDecimal.ZERO;
                        BigDecimal pl = holding.getProfitLoss() != null ? holding.getProfitLoss() : BigDecimal.ZERO;
                        BigDecimal plPct = BigDecimal.ZERO;
                        if (invested.compareTo(BigDecimal.ZERO) > 0) {
                            plPct = pl.multiply(BigDecimal.valueOf(100))
                                    .divide(invested, 2, RoundingMode.HALF_UP);
                        }

                        reply.append(" You currently hold ")
                                .append(qty)
                                .append(" shares with an average buy price of ")
                                .append(holding.getAvgBuyPrice())
                                .append(", for an unrealized P/L of ")
                                .append(pl)
                                .append(" (")
                                .append(plPct)
                                .append("%).");

                        // Simple, non-personalized suggestion based on performance
                        if (plPct.compareTo(BigDecimal.valueOf(15)) > 0) {
                            reply.append(" You've made strong gains so far; you might consider taking some profits or continuing to hold if your long-term thesis is intact.");
                        } else if (plPct.compareTo(BigDecimal.valueOf(-10)) < 0) {
                            reply.append(" You're currently in a drawdown; reviewing your thesis and risk tolerance can help decide whether to reduce exposure or hold for a potential recovery.");
                        } else {
                            reply.append(" You're close to breakeven; small moves either way are normal—decide based on your time horizon and conviction.");
                        }
                    } else {
                        reply.append(" You don't currently hold this stock in your portfolio. If it fits your strategy and risk tolerance, you might start with a small position rather than going all-in.");
                    }

                    reply.append(" This is informational only and not financial advice.");
                }

                return ResponseEntity.ok(new ChatResponseDTO(reply.toString()));
            }
        }

        String fallback = "I can help with your portfolio summary (try: \"portfolio summary\") "
                + "or stock quotes (try: \"quote AAPL\"). For your safety, please do not share personal data such as names, emails, or addresses here.";
        return ResponseEntity.ok(new ChatResponseDTO(fallback));
    }
}

