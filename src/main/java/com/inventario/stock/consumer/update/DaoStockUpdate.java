package com.inventario.stock.consumer.update;

import java.sql.*;

public class DaoStockUpdate {

  public void assign(long productoId, long bodegaId, int stock) throws Exception {

    String update = "UPDATE STOCK_BODEGA SET STOCK=? WHERE PRODUCTO_ID=? AND BODEGA_ID=?";
    try (Connection con = OracleWallet.getConnection();
         PreparedStatement ps = con.prepareStatement(update)) {
      ps.setInt(1, stock);
      ps.setLong(2, productoId);
      ps.setLong(3, bodegaId);
      int rows = ps.executeUpdate();
      if (rows == 0) {
        try (PreparedStatement ins = con.prepareStatement(
          "INSERT INTO STOCK_BODEGA(PRODUCTO_ID,BODEGA_ID,STOCK) VALUES(?,?,?)")) {
          ins.setLong(1, productoId);
          ins.setLong(2, bodegaId);
          ins.setInt(3, stock);
          ins.executeUpdate();
        }
      }
    }
  }
}
