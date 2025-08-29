package com.nubank.capitalgains.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Aggregate root representing a stock portfolio. Manages the state of shares, weighted average
 * price, and accumulated losses.
 */
public class Portfolio {
  private int totalShares;
  private BigDecimal weightedAveragePrice;
  private BigDecimal accumulatedLoss;

  /** Initializes a new Portfolio with default values. */
  public Portfolio() {
    this.totalShares = 0;
    this.weightedAveragePrice = BigDecimal.ZERO;
    this.accumulatedLoss = BigDecimal.ZERO;
  }

  /**
   * Processes a buy operation, updating the portfolio state. Recalculates the weighted average
   * price based on the new purchase.
   *
   * @param quantity the number of shares to buy
   * @param unitCost the cost per share
   */
  public void buyShares(int quantity, BigDecimal unitCost) {
    if (quantity <= 0) {
      throw new IllegalArgumentException("Quantity must be positive");
    }
    if (unitCost.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("Unit cost cannot be negative");
    }

    this.weightedAveragePrice = calculateWeightedAverage(quantity, unitCost);
    this.totalShares += quantity;
  }

  /**
   * Processes a sell operation, updating the total shares count.
   *
   * @param quantity the number of shares to sell
   */
  public void sellShares(int quantity) {
    if (quantity <= 0) {
      throw new IllegalArgumentException("Quantity must be positive");
    }
    if (quantity > totalShares) {
      throw new IllegalArgumentException("Cannot sell more shares than owned");
    }

    this.totalShares -= quantity;
  }

  /**
   * Calculates the new weighted average price after a purchase. Formula: ((current_shares *
   * current_avg) + (new_shares * new_price)) / (current_shares + new_shares)
   *
   * @param newQuantity the quantity of new shares being purchased
   * @param newPrice the price per share of the new purchase
   * @return the new weighted average price
   */
  public BigDecimal calculateWeightedAverage(int newQuantity, BigDecimal newPrice) {
    if (totalShares == 0) {
      return newPrice;
    }

    BigDecimal currentValue = weightedAveragePrice.multiply(BigDecimal.valueOf(totalShares));
    BigDecimal newValue = newPrice.multiply(BigDecimal.valueOf(newQuantity));
    BigDecimal totalValue = currentValue.add(newValue);
    BigDecimal totalQuantity = BigDecimal.valueOf(totalShares + newQuantity);

    return totalValue.divide(totalQuantity, 2, RoundingMode.HALF_UP);
  }

  /**
   * Deducts a loss amount from the accumulated losses.
   *
   * @param lossAmount the amount of loss to deduct
   */
  public void deductLoss(BigDecimal lossAmount) {
    if (lossAmount.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("Loss amount cannot be negative");
    }

    BigDecimal remainingLoss = accumulatedLoss.subtract(lossAmount);
    this.accumulatedLoss = remainingLoss.max(BigDecimal.ZERO);
  }

  /**
   * Adds a loss amount to the accumulated losses.
   *
   * @param lossAmount the amount of loss to add
   */
  public void addLoss(BigDecimal lossAmount) {
    if (lossAmount.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("Loss amount cannot be negative");
    }

    this.accumulatedLoss = this.accumulatedLoss.add(lossAmount);
  }

  // Getters
  public int getTotalShares() {
    return totalShares;
  }

  public BigDecimal getWeightedAveragePrice() {
    return weightedAveragePrice;
  }

  public BigDecimal getAccumulatedLoss() {
    return accumulatedLoss;
  }
}
