package com.nubank.capitalgains.infrastructure.adapter.input;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nubank.capitalgains.domain.model.Operation;
import com.nubank.capitalgains.domain.model.OperationType;
import com.nubank.capitalgains.domain.port.output.OperationReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Input adapter that reads operations from console (stdin). Implements the OperationReader port to
 * provide operations to the domain.
 */
public class ConsoleInputAdapter implements OperationReader {

  private final ObjectMapper objectMapper;
  private final BufferedReader reader;

  /** Creates a new ConsoleInputAdapter. */
  public ConsoleInputAdapter() {
    this.objectMapper = new ObjectMapper();
    this.reader = new BufferedReader(new InputStreamReader(System.in));
  }

  @Override
  public List<List<Operation>> readAllOperationSets() {
    List<List<Operation>> allOperationSets = new ArrayList<>();

    try {
      String line;
      while ((line = reader.readLine()) != null) {
        // If we encounter an empty line, stop reading
        if (line.trim().isEmpty()) {
          break;
        }

        List<Operation> operations = parseOperationsFromJson(line);
        allOperationSets.add(operations);
      }
    } catch (IOException e) {
      throw new RuntimeException("Error reading input", e);
    }

    return allOperationSets;
  }

  /**
   * Parses a JSON line into a list of Operation objects.
   *
   * @param jsonLine the JSON string containing operations
   * @return a list of parsed operations
   */
  private List<Operation> parseOperationsFromJson(String jsonLine) {
    try {
      TypeReference<List<Map<String, Object>>> typeRef = new TypeReference<>() {};
      List<Map<String, Object>> operationMaps = objectMapper.readValue(jsonLine, typeRef);

      List<Operation> operations = new ArrayList<>();
      for (Map<String, Object> operationMap : operationMaps) {
        Operation operation = mapToOperation(operationMap);
        operations.add(operation);
      }

      return operations;
    } catch (Exception e) {
      throw new RuntimeException("Error parsing JSON: " + jsonLine, e);
    }
  }

  /**
   * Converts a map representation to an Operation object.
   *
   * @param operationMap the map containing operation data
   * @return the Operation object
   */
  private Operation mapToOperation(Map<String, Object> operationMap) {
    String operationTypeStr = (String) operationMap.get("operation");
    OperationType operationType = OperationType.fromString(operationTypeStr);

    // Handle both integer and decimal unit-cost values
    Object unitCostObj = operationMap.get("unit-cost");
    BigDecimal unitCost;
    if (unitCostObj instanceof Integer) {
      unitCost = new BigDecimal((Integer) unitCostObj);
    } else if (unitCostObj instanceof Double) {
      unitCost = BigDecimal.valueOf((Double) unitCostObj);
    } else {
      unitCost = new BigDecimal(unitCostObj.toString());
    }

    Integer quantity = (Integer) operationMap.get("quantity");

    return new Operation(operationType, unitCost, quantity);
  }
}
