package com.inventario.stock.consumer.update;

import com.microsoft.azure.functions.*;
import com.microsoft.azure.functions.annotation.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class StockUpdateConsumerFunction {

  private static final ObjectMapper M = new ObjectMapper();
  private static final DaoStockUpdate DAO = new DaoStockUpdate();

  @FunctionName("stock-update-function-consumer")
  public void run(
      @EventGridTrigger(name = "event") String eventJson,
      final ExecutionContext ctx) {
    try {
      JsonNode root = M.readTree(eventJson);
      if (root.isArray()) {
        for (JsonNode evt : root) handle(evt, ctx);
      } else handle(root, ctx);
    } catch (Exception e) {
      ctx.getLogger().severe("EventGrid parse error: " + e.getMessage());
    }
  }

  private void handle(JsonNode evt, ExecutionContext ctx) {
    try {
      String type = evt.path("eventType").asText("");
      if (!"com.inventario.stock.update.request".equals(type)) return;

      JsonNode d = evt.path("data");
      long productoId = d.path("productoId").asLong(-1);
      long bodegaId   = d.path("bodegaId").asLong(-1);
      int  stock      = d.path("stock").asInt(-1);

      if (productoId<=0 || bodegaId<=0 || stock<0) {
        ctx.getLogger().warning("Payload inválido: " + d.toString());
        return;
      }

      DAO.assign(productoId, bodegaId, stock);
      ctx.getLogger().info(String.format("ASSIGN OK: productoId=%d bodegaId=%d stock=%d",
        productoId, bodegaId, stock));

    } catch (Exception e) {
      ctx.getLogger().severe("Error handle update: " + e.getMessage());
    }
  }
}
