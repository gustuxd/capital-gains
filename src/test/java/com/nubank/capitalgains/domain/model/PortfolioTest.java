package com.nubank.capitalgains.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PortfolioTest {

  private Portfolio portfolio;

  @BeforeEach
  void setUp() {
    portfolio = new Portfolio();
  }

  @Test
  void shouldInitializeWithZeroValues() {
    assertEquals(0, portfolio.getTotalShares());
    assertEquals(BigDecimal.ZERO, portfolio.getWeightedAveragePrice());
    assertEquals(BigDecimal.ZERO, portfolio.getAccumulatedLoss());
  }

  @Test
  void shouldBuySharesAndUpdateWeightedAverage() {
    portfolio.buyShares(100, new BigDecimal("10.00"));

    assertEquals(100, portfolio.getTotalShares());
    assertEquals(new BigDecimal("10.00"), portfolio.getWeightedAveragePrice());
  }

  @Test
  void shouldCalculateWeightedAverageForMultiplePurchases() {
    portfolio.buyShares(100, new BigDecimal("10.00"));
    portfolio.buyShares(50, new BigDecimal("20.00"));

    assertEquals(150, portfolio.getTotalShares());
    // (100 * 10.00 + 50 * 20.00) / 150 = 13.33
    assertEquals(new BigDecimal("13.33"), portfolio.getWeightedAveragePrice());
  }

  @Test
  void shouldSellShares() {
    portfolio.buyShares(100, new BigDecimal("10.00"));
    portfolio.sellShares(30);

    assertEquals(70, portfolio.getTotalShares());
    assertEquals(new BigDecimal("10.00"), portfolio.getWeightedAveragePrice());
  }

  @Test
  void shouldThrowExceptionWhenSellingMoreSharesThanOwned() {
    portfolio.buyShares(50, new BigDecimal("10.00"));

    assertThrows(IllegalArgumentException.class, () -> portfolio.sellShares(100));
  }

  @Test
  void shouldAddLoss() {
    portfolio.addLoss(new BigDecimal("1000.00"));

    assertEquals(new BigDecimal("1000.00"), portfolio.getAccumulatedLoss());
  }

  @Test
  void shouldDeductLoss() {
    portfolio.addLoss(new BigDecimal("1000.00"));
    portfolio.deductLoss(new BigDecimal("300.00"));

    assertEquals(new BigDecimal("700.00"), portfolio.getAccumulatedLoss());
  }

  @Test
  void shouldNotHaveNegativeLossAfterDeduction() {
    portfolio.addLoss(new BigDecimal("500.00"));
    portfolio.deductLoss(new BigDecimal("800.00"));

    assertEquals(BigDecimal.ZERO, portfolio.getAccumulatedLoss());
  }

  @Test
  void shouldThrowExceptionForNegativeLossAmount() {
    assertThrows(
        IllegalArgumentException.class, () -> portfolio.addLoss(new BigDecimal("-100.00")));
  }

  @Test
  void shouldThrowExceptionForNegativeDeductionAmount() {
    assertThrows(
        IllegalArgumentException.class, () -> portfolio.deductLoss(new BigDecimal("-100.00")));
  }

  @Test
  void shouldCalculateWeightedAverageForFirstPurchase() {
    BigDecimal result = portfolio.calculateWeightedAverage(100, new BigDecimal("15.00"));

    assertEquals(new BigDecimal("15.00"), result);
  }

  @Test
  void shouldCalculateWeightedAverageForSubsequentPurchases() {
    portfolio.buyShares(100, new BigDecimal("10.00"));
    BigDecimal result = portfolio.calculateWeightedAverage(50, new BigDecimal("20.00"));

    assertEquals(new BigDecimal("13.33"), result);
  }
}
