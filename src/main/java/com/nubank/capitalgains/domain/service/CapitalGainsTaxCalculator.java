package com.nubank.capitalgains.domain.service;

import com.nubank.capitalgains.domain.model.Operation;
import com.nubank.capitalgains.domain.model.OperationType;
import com.nubank.capitalgains.domain.model.Portfolio;
import com.nubank.capitalgains.domain.model.TaxResult;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Domain service responsible for calculating capital gains tax. Implements the business rules for
 * tax calculation based on operations.
 */
public class CapitalGainsTaxCalculator {

  private static final BigDecimal TAX_RATE = new BigDecimal("0.20");
  private static final BigDecimal TAX_EXEMPTION_LIMIT = new BigDecimal("20000.00");

  /**
   * Calculates the tax for a given operation based on the current portfolio state.
   *
   * @param operation the operation to calculate tax for
   * @param portfolio the current portfolio state
   * @return the tax result for this operation
   */
  public TaxResult calculateTax(Operation operation, Portfolio portfolio) {
    if (operation.operation() == OperationType.BUY) {
      portfolio.buyShares(operation.quantity(), operation.unitCost());
      return TaxResult.noTax();
    }

    return calculateSellTax(operation, portfolio);
  }

  /**
   * Calculates tax for a sell operation.
   *
   * @param sellOperation the sell operation
   * @param portfolio the current portfolio state
   * @return the tax result
   */
  private TaxResult calculateSellTax(Operation sellOperation, Portfolio portfolio) {
    BigDecimal profit = calculateProfit(sellOperation, portfolio);
    portfolio.sellShares(sellOperation.quantity());

    if (profit.compareTo(BigDecimal.ZERO) <= 0) {
      // Loss or break-even: no tax, add loss to portfolio
      BigDecimal loss = profit.abs();
      portfolio.addLoss(loss);
      return TaxResult.noTax();
    }

    // Check tax exemption for operations <= $20.000
    if (isExemptFromTax(sellOperation)) {
      return TaxResult.noTax();
    }

    // Apply loss deduction and calculate tax
    BigDecimal taxableProfit = applyLossDeduction(profit, portfolio);
    BigDecimal tax = taxableProfit.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);

    return new TaxResult(tax);
  }

  /**
   * Calculates the profit/loss for a sell operation. Profit = (sell_price - weighted_average_price)
   * * quantity
   *
   * @param sellOperation the sell operation
   * @param portfolio the current portfolio state
   * @return the profit (positive) or loss (negative)
   */
  private BigDecimal calculateProfit(Operation sellOperation, Portfolio portfolio) {
    BigDecimal priceDifference =
        sellOperation.unitCost().subtract(portfolio.getWeightedAveragePrice());
    return priceDifference.multiply(BigDecimal.valueOf(sellOperation.quantity()));
  }

  /**
   * Checks if an operation is exempt from tax due to the $20.000 limit.
   *
   * @param operation the operation to check
   * @return true if the operation is exempt from tax
   */
  private boolean isExemptFromTax(Operation operation) {
    return operation.getTotalValue().compareTo(TAX_EXEMPTION_LIMIT) <= 0;
  }

  /**
   * Applies loss deduction to the profit and updates the portfolio's accumulated loss.
   *
   * @param profit the calculated profit
   * @param portfolio the current portfolio state
   * @return the taxable profit after loss deduction
   */
  private BigDecimal applyLossDeduction(BigDecimal profit, Portfolio portfolio) {
    BigDecimal accumulatedLoss = portfolio.getAccumulatedLoss();

    if (accumulatedLoss.compareTo(BigDecimal.ZERO) == 0) {
      return profit;
    }

    if (profit.compareTo(accumulatedLoss) <= 0) {
      // Profit is completely offset by losses
      portfolio.deductLoss(profit);
      return BigDecimal.ZERO;
    } else {
      // Profit partially offset by losses
      BigDecimal taxableProfit = profit.subtract(accumulatedLoss);
      portfolio.deductLoss(accumulatedLoss);
      return taxableProfit;
    }
  }
}
