package com.tradesphere.service;

import com.tradesphere.dto.request.TradeRequest;
import com.tradesphere.dto.response.TransactionResponse;
import com.tradesphere.entity.*;
import com.tradesphere.exception.BadRequestException;
import com.tradesphere.exception.ResourceNotFoundException;
import com.tradesphere.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final PortfolioRepository portfolioRepository;
    private final StockRepository stockRepository;
    private final HoldingRepository holdingRepository;
    private final UserRepository userRepository;

    @Transactional
    public TransactionResponse executeTrade(Long userId, TradeRequest request) {
        Portfolio portfolio = portfolioRepository.findById(request.getPortfolioId())
                .orElseThrow(() -> new ResourceNotFoundException("Portfolio", "id", request.getPortfolioId()));

        if (!portfolio.getUser().getId().equals(userId)) {
            throw new BadRequestException("Portfolio does not belong to user");
        }

        Stock stock = stockRepository.findBySymbol(request.getStockSymbol().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Stock", "symbol", request.getStockSymbol()));

        BigDecimal price = stock.getCurrentPrice();
        BigDecimal totalAmount = price.multiply(BigDecimal.valueOf(request.getQuantity()));

        if (request.getType() == TransactionType.BUY) {
            return executeBuy(portfolio, stock, request.getQuantity(), price, totalAmount);
        } else {
            return executeSell(portfolio, stock, request.getQuantity(), price, totalAmount);
        }
    }

    private TransactionResponse executeBuy(Portfolio portfolio, Stock stock, int quantity, BigDecimal price, BigDecimal totalAmount) {
        User user = portfolio.getUser();

        if (user.getBalance().compareTo(totalAmount) < 0) {
            throw new BadRequestException("Insufficient balance. Required: " + totalAmount + ", Available: " + user.getBalance());
        }

        // Deduct balance
        user.setBalance(user.getBalance().subtract(totalAmount));
        userRepository.save(user);

        // Update or create holding
        Optional<Holding> existingHolding = holdingRepository.findByPortfolioIdAndStockId(portfolio.getId(), stock.getId());
        if (existingHolding.isPresent()) {
            Holding holding = existingHolding.get();
            BigDecimal totalInvested = holding.getAvgBuyPrice().multiply(BigDecimal.valueOf(holding.getQuantity()))
                    .add(totalAmount);
            int newQuantity = holding.getQuantity() + quantity;
            holding.setQuantity(newQuantity);
            holding.setAvgBuyPrice(totalInvested.divide(BigDecimal.valueOf(newQuantity), 4, RoundingMode.HALF_UP));
            holding.setCurrentValue(stock.getCurrentPrice().multiply(BigDecimal.valueOf(newQuantity)));
            holding.setInvestedValue(totalInvested);
            holdingRepository.save(holding);
        } else {
            Holding newHolding = Holding.builder()
                    .portfolio(portfolio)
                    .stock(stock)
                    .quantity(quantity)
                    .avgBuyPrice(price)
                    .currentValue(totalAmount)
                    .investedValue(totalAmount)
                    .sector(stock.getSector())
                    .build();
            holdingRepository.save(newHolding);
        }

        // Update portfolio
        portfolio.setInvestedAmount(portfolio.getInvestedAmount().add(totalAmount));
        portfolioRepository.save(portfolio);

        // Create transaction
        Transaction transaction = Transaction.builder()
                .portfolio(portfolio)
                .stock(stock)
                .type(TransactionType.BUY)
                .quantity(quantity)
                .price(price)
                .totalAmount(totalAmount)
                .status(TransactionStatus.COMPLETED)
                .build();
        transactionRepository.save(transaction);

        return toTransactionResponse(transaction);
    }

    private TransactionResponse executeSell(Portfolio portfolio, Stock stock, int quantity, BigDecimal price, BigDecimal totalAmount) {
        Holding holding = holdingRepository.findByPortfolioIdAndStockId(portfolio.getId(), stock.getId())
                .orElseThrow(() -> new BadRequestException("You don't hold any " + stock.getSymbol() + " in this portfolio"));

        if (holding.getQuantity() < quantity) {
            throw new BadRequestException("Insufficient holdings. You hold " + holding.getQuantity() + " shares of " + stock.getSymbol());
        }

        User user = portfolio.getUser();

        // Add balance
        user.setBalance(user.getBalance().add(totalAmount));
        userRepository.save(user);

        // Update holding
        int newQuantity = holding.getQuantity() - quantity;
        if (newQuantity == 0) {
            holdingRepository.delete(holding);
        } else {
            holding.setQuantity(newQuantity);
            holding.setCurrentValue(stock.getCurrentPrice().multiply(BigDecimal.valueOf(newQuantity)));
            holding.setInvestedValue(holding.getAvgBuyPrice().multiply(BigDecimal.valueOf(newQuantity)));
            holdingRepository.save(holding);
        }

        // Update portfolio
        BigDecimal soldInvestedAmount = holding.getAvgBuyPrice().multiply(BigDecimal.valueOf(quantity));
        portfolio.setInvestedAmount(portfolio.getInvestedAmount().subtract(soldInvestedAmount));
        portfolioRepository.save(portfolio);

        // Create transaction
        Transaction transaction = Transaction.builder()
                .portfolio(portfolio)
                .stock(stock)
                .type(TransactionType.SELL)
                .quantity(quantity)
                .price(price)
                .totalAmount(totalAmount)
                .status(TransactionStatus.COMPLETED)
                .build();
        transactionRepository.save(transaction);

        return toTransactionResponse(transaction);
    }

    public Page<TransactionResponse> getUserTransactions(Long userId, int page, int size) {
        Page<Transaction> transactions = transactionRepository
                .findByPortfolioUserIdOrderByTimestampDesc(userId, PageRequest.of(page, size));
        return transactions.map(this::toTransactionResponse);
    }

    public Page<TransactionResponse> getUserTransactionsByType(Long userId, TransactionType type, int page, int size) {
        Page<Transaction> transactions = transactionRepository
                .findByUserIdAndType(userId, type, PageRequest.of(page, size));
        return transactions.map(this::toTransactionResponse);
    }

    public List<TransactionResponse> getRecentTransactions(Long userId, int limit) {
        List<Transaction> transactions = transactionRepository
                .findRecentByUserId(userId, PageRequest.of(0, limit));
        return transactions.stream().map(this::toTransactionResponse).collect(Collectors.toList());
    }

    public Integer countTodaysTrades(Long userId) {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        return transactionRepository.countTodaysTrades(userId, startOfDay);
    }

    private TransactionResponse toTransactionResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .stockSymbol(transaction.getStock().getSymbol())
                .stockName(transaction.getStock().getName())
                .type(transaction.getType())
                .quantity(transaction.getQuantity())
                .price(transaction.getPrice())
                .totalAmount(transaction.getTotalAmount())
                .status(transaction.getStatus())
                .timestamp(transaction.getTimestamp())
                .portfolioName(transaction.getPortfolio().getName())
                .build();
    }
}
