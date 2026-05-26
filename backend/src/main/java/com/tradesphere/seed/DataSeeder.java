package com.tradesphere.seed;

import com.tradesphere.entity.*;
import com.tradesphere.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final StockRepository stockRepository;
    private final UserRepository userRepository;
    private final PortfolioRepository portfolioRepository;
    private final HoldingRepository holdingRepository;
    private final TransactionRepository transactionRepository;
    private final WatchlistRepository watchlistRepository;
    private final WatchlistItemRepository watchlistItemRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (stockRepository.count() > 0) {
            log.info("Database already seeded. Skipping...");
            return;
        }

        log.info("Seeding database with initial data...");
        seedStocks();
        seedDemoUser();
        log.info("Database seeding completed!");
    }

    private void seedStocks() {
        List<Stock> stocks = List.of(
                createStock("AAPL", "Apple Inc.", "Technology", 189.84, 187.68),
                createStock("GOOGL", "Alphabet Inc.", "Technology", 141.80, 140.25),
                createStock("MSFT", "Microsoft Corporation", "Technology", 417.88, 415.50),
                createStock("AMZN", "Amazon.com Inc.", "Consumer Cyclical", 185.07, 183.20),
                createStock("TSLA", "Tesla Inc.", "Automotive", 177.67, 175.80),
                createStock("META", "Meta Platforms Inc.", "Technology", 493.50, 490.15),
                createStock("NVDA", "NVIDIA Corporation", "Technology", 903.56, 895.70),
                createStock("JPM", "JPMorgan Chase & Co.", "Financial Services", 198.47, 196.80),
                createStock("V", "Visa Inc.", "Financial Services", 279.08, 277.50),
                createStock("JNJ", "Johnson & Johnson", "Healthcare", 147.89, 146.95),
                createStock("WMT", "Walmart Inc.", "Consumer Defensive", 60.37, 59.90),
                createStock("PG", "Procter & Gamble", "Consumer Defensive", 163.43, 162.10),
                createStock("MA", "Mastercard Inc.", "Financial Services", 460.27, 458.00),
                createStock("HD", "The Home Depot", "Consumer Cyclical", 345.67, 343.25),
                createStock("DIS", "The Walt Disney Company", "Communication Services", 113.50, 112.30),
                createStock("NFLX", "Netflix Inc.", "Communication Services", 628.42, 624.80),
                createStock("ADBE", "Adobe Inc.", "Technology", 474.56, 471.20),
                createStock("CRM", "Salesforce Inc.", "Technology", 272.44, 270.15),
                createStock("INTC", "Intel Corporation", "Technology", 31.36, 31.05),
                createStock("AMD", "Advanced Micro Devices", "Technology", 164.23, 162.80),
                createStock("PYPL", "PayPal Holdings", "Financial Services", 63.48, 62.90),
                createStock("UBER", "Uber Technologies", "Technology", 72.87, 72.10),
                createStock("BA", "The Boeing Company", "Industrials", 177.49, 175.80),
                createStock("GS", "Goldman Sachs Group", "Financial Services", 462.78, 459.50),
                createStock("ORCL", "Oracle Corporation", "Technology", 127.54, 126.20),
                createStock("CSCO", "Cisco Systems", "Technology", 48.67, 48.20),
                createStock("XOM", "Exxon Mobil", "Energy", 113.82, 112.95),
                createStock("CVX", "Chevron Corporation", "Energy", 158.91, 157.60),
                createStock("KO", "The Coca-Cola Company", "Consumer Defensive", 63.28, 62.85),
                createStock("PEP", "PepsiCo Inc.", "Consumer Defensive", 171.56, 170.30),
                createStock("COST", "Costco Wholesale", "Consumer Defensive", 728.89, 725.40),
                createStock("ABNB", "Airbnb Inc.", "Consumer Cyclical", 152.37, 150.90)
        );

        stockRepository.saveAll(stocks);
        log.info("Seeded {} stocks", stocks.size());
    }

    private Stock createStock(String symbol, String name, String sector, double price, double prevClose) {
        BigDecimal currentPrice = BigDecimal.valueOf(price).setScale(4, RoundingMode.HALF_UP);
        BigDecimal previousClose = BigDecimal.valueOf(prevClose).setScale(4, RoundingMode.HALF_UP);
        BigDecimal changePercent = currentPrice.subtract(previousClose)
                .divide(previousClose, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));

        return Stock.builder()
                .symbol(symbol)
                .name(name)
                .sector(sector)
                .currentPrice(currentPrice)
                .previousClose(previousClose)
                .dayHigh(currentPrice.multiply(new BigDecimal("1.02")).setScale(4, RoundingMode.HALF_UP))
                .dayLow(currentPrice.multiply(new BigDecimal("0.98")).setScale(4, RoundingMode.HALF_UP))
                .changePercent(changePercent)
                .volume((long) (Math.random() * 50000000 + 1000000))
                .marketCap(currentPrice.multiply(BigDecimal.valueOf((long) (Math.random() * 2000000000L + 500000000L))))
                .build();
    }

    private void seedDemoUser() {
        // Create demo user
        User demoUser = User.builder()
                .email("demo@tradesphere.com")
                .password(passwordEncoder.encode("demo123"))
                .fullName("Alex Morgan")
                .balance(new BigDecimal("847523.45"))
                .portfolios(new ArrayList<>())
                .watchlists(new ArrayList<>())
                .priceAlerts(new ArrayList<>())
                .build();

        userRepository.save(demoUser);

        // Create portfolio
        Portfolio portfolio = Portfolio.builder()
                .name("Growth Portfolio")
                .user(demoUser)
                .totalValue(BigDecimal.ZERO)
                .investedAmount(BigDecimal.ZERO)
                .holdings(new ArrayList<>())
                .transactions(new ArrayList<>())
                .build();
        portfolioRepository.save(portfolio);

        // Add holdings
        List<Stock> stocks = stockRepository.findAll();
        Random random = new Random(42);
        BigDecimal totalInvested = BigDecimal.ZERO;

        String[][] holdingData = {
                {"AAPL", "25", "165.50"},
                {"GOOGL", "15", "128.40"},
                {"MSFT", "20", "380.20"},
                {"NVDA", "10", "720.00"},
                {"AMZN", "18", "168.90"},
                {"META", "12", "445.30"},
                {"JPM", "30", "175.60"},
                {"V", "8", "255.80"},
                {"TSLA", "22", "160.40"},
                {"NFLX", "5", "580.20"},
                {"HD", "7", "320.50"},
                {"MA", "6", "430.00"},
        };

        for (String[] data : holdingData) {
            Stock stock = stocks.stream()
                    .filter(s -> s.getSymbol().equals(data[0]))
                    .findFirst()
                    .orElse(null);

            if (stock != null) {
                int qty = Integer.parseInt(data[1]);
                BigDecimal avgPrice = new BigDecimal(data[2]);
                BigDecimal investedValue = avgPrice.multiply(BigDecimal.valueOf(qty));
                BigDecimal currentValue = stock.getCurrentPrice().multiply(BigDecimal.valueOf(qty));

                Holding holding = Holding.builder()
                        .portfolio(portfolio)
                        .stock(stock)
                        .quantity(qty)
                        .avgBuyPrice(avgPrice)
                        .investedValue(investedValue)
                        .currentValue(currentValue)
                        .sector(stock.getSector())
                        .build();
                holdingRepository.save(holding);

                totalInvested = totalInvested.add(investedValue);

                // Create transaction history
                Transaction buyTx = Transaction.builder()
                        .portfolio(portfolio)
                        .stock(stock)
                        .type(TransactionType.BUY)
                        .quantity(qty)
                        .price(avgPrice)
                        .totalAmount(investedValue)
                        .status(TransactionStatus.COMPLETED)
                        .timestamp(LocalDateTime.now().minusDays(random.nextInt(60) + 1))
                        .build();
                transactionRepository.save(buyTx);
            }
        }

        portfolio.setInvestedAmount(totalInvested);
        portfolioRepository.save(portfolio);

        // Create watchlist
        Watchlist watchlist = Watchlist.builder()
                .name("Tech Watchlist")
                .user(demoUser)
                .items(new ArrayList<>())
                .build();
        watchlistRepository.save(watchlist);

        // Add watchlist items
        String[] watchlistSymbols = {"AMD", "CRM", "ADBE", "UBER", "PYPL", "ORCL", "ABNB"};
        for (String symbol : watchlistSymbols) {
            Stock stock = stocks.stream()
                    .filter(s -> s.getSymbol().equals(symbol))
                    .findFirst()
                    .orElse(null);
            if (stock != null) {
                WatchlistItem item = WatchlistItem.builder()
                        .watchlist(watchlist)
                        .stock(stock)
                        .targetPrice(stock.getCurrentPrice().multiply(new BigDecimal("1.10")).setScale(4, RoundingMode.HALF_UP))
                        .build();
                watchlistItemRepository.save(item);
            }
        }

        log.info("Seeded demo user with portfolio, holdings, transactions, and watchlist");
    }
}
