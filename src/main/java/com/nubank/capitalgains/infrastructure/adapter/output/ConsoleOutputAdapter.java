package com.nubank.capitalgains.infrastructure.adapter.output;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nubank.capitalgains.domain.model.TaxResult;
import com.nubank.capitalgains.domain.port.output.TaxResultWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Output adapter that writes tax results to console (stdout). Implements the TaxResultWriter port
 * to output results from the domain.
 */
public class ConsoleOutputAdapter implements TaxResultWriter {

  private final ObjectMapper objectMapper;

  /** Constructor for ConsoleOutputAdapter. Creates a new instance of ConsoleOutputAdapter. */
  public ConsoleOutputAdapter() {
    this.objectMapper = new ObjectMapper();
  }

  @Override
  public void writeResults(List<TaxResult> results) {
    try {
      List<Map<String, Object>> resultMaps = new ArrayList<>();

      for (TaxResult result : results) {
        Map<String, Object> resultMap = new HashMap<>();
        // Format the tax value to ensure proper decimal representation
        BigDecimal tax = result.tax();
        resultMap.put("tax", tax.doubleValue());
        resultMaps.add(resultMap);
      }

      String jsonOutput = objectMapper.writeValueAsString(resultMaps);
      System.out.println(jsonOutput);

    } catch (IOException e) {
      throw new RuntimeException("Error writing output", e);
    }
  }
}
