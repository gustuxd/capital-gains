package com.nubank.capitalgains.domain.service;

import static org.junit.jupiter.api.Assertions.*;

import com.nubank.capitalgains.domain.model.Operation;
import com.nubank.capitalgains.domain.model.OperationType;
import com.nubank.capitalgains.domain.model.Portfolio;
import com.nubank.capitalgains.domain.model.TaxResult;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CapitalGainsTaxCalculatorTest {

  private CapitalGainsTaxCalculator calculator;
  private Portfolio portfolio;

  @BeforeEach
  void setUp() {
    calculator = new CapitalGainsTaxCalculator();
    portfolio = new Portfolio();
  }

  @Test
  void shouldReturnZeroTaxForBuyOperation() {
    Operation buyOperation = new Operation(OperationType.BUY, new BigDecimal("10.00"), 100);

    TaxResult result = calculator.calculateTax(buyOperation, portfolio);

    assertEquals(BigDecimal.ZERO, result.tax());
    assertEquals(100, portfolio.getTotalShares());
    assertEquals(new BigDecimal("10.00"), portfolio.getWeightedAveragePrice());
  }

  @Test
  void shouldReturnZeroTaxForSellOperationUnder20000() {
    // Buy 100 shares at $10.00
    Operation buyOperation = new Operation(OperationType.BUY, new BigDecimal("10.00"), 100);
    calculator.calculateTax(buyOperation, portfolio);

    // Sell 50 shares at $15.00 (total = $750, under $20.000 limit)
    Operation sellOperation = new Operation(OperationType.SELL, new BigDecimal("15.00"), 50);
    TaxResult result = calculator.calculateTax(sellOperation, portfolio);

    assertEquals(BigDecimal.ZERO, result.tax());
    assertEquals(50, portfolio.getTotalShares());
  }

  @Test
  void shouldCalculateTaxForProfitableSellOperationOver20000() {
    // Buy 10.000 shares at $10.00
    Operation buyOperation = new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000);
    calculator.calculateTax(buyOperation, portfolio);

    // Sell 5.000 shares at $20.00 (total = $100.000, profit = $50.000)
    Operation sellOperation = new Operation(OperationType.SELL, new BigDecimal("20.00"), 5000);
    TaxResult result = calculator.calculateTax(sellOperation, portfolio);

    // Tax should be 20% of $50.000 = $10.000
    assertEquals(new BigDecimal("10000.00"), result.tax());
    assertEquals(5000, portfolio.getTotalShares());
  }

  @Test
  void shouldReturnZeroTaxForLossOperation() {
    // Buy 10.000 shares at $10.00
    Operation buyOperation = new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000);
    calculator.calculateTax(buyOperation, portfolio);

    // Sell 5.000 shares at $5.00 (loss = $25.000)
    Operation sellOperation = new Operation(OperationType.SELL, new BigDecimal("5.00"), 5000);
    TaxResult result = calculator.calculateTax(sellOperation, portfolio);

    assertEquals(BigDecimal.ZERO, result.tax());
    assertEquals(new BigDecimal("25000.00"), portfolio.getAccumulatedLoss());
    assertEquals(5000, portfolio.getTotalShares());
  }

  @Test
  void shouldApplyLossDeductionToFutureProfit() {
    // Buy 10.000 shares at $10.00
    Operation buyOperation = new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000);
    calculator.calculateTax(buyOperation, portfolio);

    // Sell 5.000 shares at $5.00 (loss = $25.000)
    Operation sellLossOperation = new Operation(OperationType.SELL, new BigDecimal("5.00"), 5000);
    calculator.calculateTax(sellLossOperation, portfolio);

    // Sell 2.000 shares at $20.00 (profit = $20.000, but offset by loss)
    Operation sellProfitOperation =
        new Operation(OperationType.SELL, new BigDecimal("20.00"), 2000);
    TaxResult result = calculator.calculateTax(sellProfitOperation, portfolio);

    assertEquals(0, BigDecimal.ZERO.compareTo(result.tax()));
    assertEquals(new BigDecimal("5000.00"), portfolio.getAccumulatedLoss()); // $25.000 - $20.000
  }

  @Test
  void shouldCalculateTaxAfterLossIsFullyDeducted() {
    // Buy 10.000 shares at $10.00
    Operation buyOperation = new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000);
    calculator.calculateTax(buyOperation, portfolio);

    // Sell 5.000 shares at $2.00 (loss = $40.000)
    Operation sellLossOperation = new Operation(OperationType.SELL, new BigDecimal("2.00"), 5000);
    calculator.calculateTax(sellLossOperation, portfolio);

    // Sell 2.000 shares at $20.00 (profit = $20.000, offset by loss)
    Operation sellOperation1 = new Operation(OperationType.SELL, new BigDecimal("20.00"), 2000);
    calculator.calculateTax(sellOperation1, portfolio);

    // Sell 2.000 shares at $20.00 (profit = $20.000, offset by remaining loss)
    Operation sellOperation2 = new Operation(OperationType.SELL, new BigDecimal("20.00"), 2000);
    calculator.calculateTax(sellOperation2, portfolio);

    // Sell 1.000 shares at $25.00 (profit = $15.000, no more loss to offset)
    Operation sellOperation3 = new Operation(OperationType.SELL, new BigDecimal("25.00"), 1000);
    TaxResult result = calculator.calculateTax(sellOperation3, portfolio);

    // Tax should be 20% of $15.000 = $3.000
    assertEquals(new BigDecimal("3000.00"), result.tax());
    assertEquals(0, BigDecimal.ZERO.compareTo(portfolio.getAccumulatedLoss()));
  }

  @Test
  void shouldHandleBreakEvenSellOperation() {
    // Buy 1.000 shares at $15.00
    Operation buyOperation = new Operation(OperationType.BUY, new BigDecimal("15.00"), 1000);
    calculator.calculateTax(buyOperation, portfolio);

    // Sell 500 shares at $15.00 (no profit, no loss)
    Operation sellOperation = new Operation(OperationType.SELL, new BigDecimal("15.00"), 500);
    TaxResult result = calculator.calculateTax(sellOperation, portfolio);

    assertEquals(BigDecimal.ZERO, result.tax());
    assertEquals(0, BigDecimal.ZERO.compareTo(portfolio.getAccumulatedLoss()));
    assertEquals(500, portfolio.getTotalShares());
  }

  @Test
  void shouldCalculateWeightedAverageForMultipleBuys() {
    // Buy 10.000 shares at $10.00
    Operation buyOperation1 = new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000);
    calculator.calculateTax(buyOperation1, portfolio);

    // Buy 5.000 shares at $25.00
    Operation buyOperation2 = new Operation(OperationType.BUY, new BigDecimal("25.00"), 5000);
    calculator.calculateTax(buyOperation2, portfolio);

    // Weighted average should be (10*10000 + 25*5000) / 15000 = 15.00
    assertEquals(new BigDecimal("15.00"), portfolio.getWeightedAveragePrice());

    // Sell 10.000 shares at $15.00 (break even)
    Operation sellOperation = new Operation(OperationType.SELL, new BigDecimal("15.00"), 10000);
    TaxResult result = calculator.calculateTax(sellOperation, portfolio);

    assertEquals(BigDecimal.ZERO, result.tax());
  }
}
