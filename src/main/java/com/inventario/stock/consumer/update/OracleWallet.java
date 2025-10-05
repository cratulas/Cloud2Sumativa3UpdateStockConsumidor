package com.inventario.stock.consumer.update;

import java.io.InputStream;
import java.nio.file.*;
import java.sql.Connection;
import java.sql.DriverManager;

public class OracleWallet {
  private static boolean inited = false;

  public static synchronized void init() {
    if (inited) return;
    String tnsAdmin = System.getenv("TNS_ADMIN");
    if (tnsAdmin != null && !tnsAdmin.isBlank()) {
      System.setProperty("oracle.net.tns_admin", tnsAdmin);
    } else {
      try {
        Path tmp = Files.createTempDirectory("oracle_wallet_");
        copy("Wallet_BDFullStack3/cwallet.sso", tmp);
        copy("Wallet_BDFullStack3/ewallet.p12", tmp);
        copy("Wallet_BDFullStack3/sqlnet.ora", tmp);
        copy("Wallet_BDFullStack3/tnsnames.ora", tmp);
        System.setProperty("oracle.net.tns_admin", tmp.toString());
      } catch (Exception e) {
        throw new RuntimeException("Wallet init error", e);
      }
    }
    System.setProperty("oracle.net.CONNECT_TIMEOUT", "5000");
    System.setProperty("oracle.jdbc.ReadTimeout", "15000");
    inited = true;
  }
  private static void copy(String res, Path dir) throws Exception {
    try (InputStream in = OracleWallet.class.getClassLoader().getResourceAsStream(res)) {
      if (in != null) Files.copy(in, dir.resolve(res.substring(res.lastIndexOf('/')+1)),
        StandardCopyOption.REPLACE_EXISTING);
    }
  }
  public static Connection getConnection() throws Exception {
    init();
    return DriverManager.getConnection(must("DB_URL"), must("DB_USER"), must("DB_PASS"));
  }
  private static String must(String k){ String v=System.getenv(k); if(v==null||v.isBlank()) throw new IllegalStateException("Falta "+k); return v; }
}
