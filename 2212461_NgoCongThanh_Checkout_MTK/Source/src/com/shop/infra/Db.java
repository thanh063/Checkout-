// src/com/shop/infra/Db.java
package com.shop.infra;
import java.sql.*;

public class Db {
  static {
    try { Class.forName("org.sqlite.JDBC"); }
    catch (ClassNotFoundException e) {
      throw new RuntimeException("SQLite JDBC not found on classpath", e);
    }
  }
  private final String url;
  public Db(String path){ this.url = "jdbc:sqlite:" + path; }
  public Connection get() throws SQLException { return DriverManager.getConnection(url); }
}
