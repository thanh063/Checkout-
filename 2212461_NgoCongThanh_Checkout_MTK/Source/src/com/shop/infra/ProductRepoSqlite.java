// src/com/shop/infra/ProductRepoSqlite.java
package com.shop.infra;

import com.shop.model.Product;
import java.sql.*;
import java.util.*;

public class ProductRepoSqlite {
  private final Db db;
  public ProductRepoSqlite(Db db){ this.db = db; }

  // ====== Query ======
  public List<Product> listAll() {
    String sql = "SELECT sku,name,unit_price FROM products ORDER BY sku";
    try (var con = db.get(); var st = con.createStatement(); var rs = st.executeQuery(sql)) {
      List<Product> list = new ArrayList<>();
      while (rs.next()) list.add(map(rs));
      return list;
    } catch (SQLException e) { throw new RuntimeException(e); }
  }

  public Optional<Product> findBySku(String sku) {
    String sql = "SELECT sku,name,unit_price FROM products WHERE sku=?";
    try (var con = db.get(); var ps = con.prepareStatement(sql)) {
      ps.setString(1, sku);
      try (var rs = ps.executeQuery()) {
        return rs.next() ? Optional.of(map(rs)) : Optional.empty();
      }
    } catch (SQLException e) { throw new RuntimeException(e); }
  }

  // ====== CRUD ======
  /** Create mới; ném lỗi nếu SKU đã tồn tại. */
  public void create(Product p) {
    String sql = "INSERT INTO products(sku,name,unit_price) VALUES(?,?,?)";
    try (var con = db.get(); var ps = con.prepareStatement(sql)) {
      ps.setString(1, p.sku());
      ps.setString(2, p.name());
      ps.setInt(3, p.unitPrice());
      ps.executeUpdate();
    } catch (SQLException e) { throw new RuntimeException(e); }
  }

  /** Update theo SKU; trả về số dòng bị ảnh hưởng. */
  public int update(Product p) {
    String sql = "UPDATE products SET name=?, unit_price=? WHERE sku=?";
    try (var con = db.get(); var ps = con.prepareStatement(sql)) {
      ps.setString(1, p.name());
      ps.setInt(2, p.unitPrice());
      ps.setString(3, p.sku());
      return ps.executeUpdate();
    } catch (SQLException e) { throw new RuntimeException(e); }
  }

  /** Xóa theo SKU; trả về số dòng bị xóa. */
  public int delete(String sku) {
    String sql = "DELETE FROM products WHERE sku=?";
    try (var con = db.get(); var ps = con.prepareStatement(sql)) {
      ps.setString(1, sku);
      return ps.executeUpdate();
    } catch (SQLException e) { throw new RuntimeException(e); }
  }

  /** Upsert tiện lợi: tồn tại → update; không → insert. */
  public void upsert(Product p) {
    // SQLite hỗ trợ UPSERT trực tiếp:
    String sql = """
      INSERT INTO products(sku,name,unit_price) VALUES(?,?,?)
      ON CONFLICT(sku) DO UPDATE SET name=excluded.name, unit_price=excluded.unit_price
      """;
    try (var con = db.get(); var ps = con.prepareStatement(sql)) {
      ps.setString(1, p.sku());
      ps.setString(2, p.name());
      ps.setInt(3, p.unitPrice());
      ps.executeUpdate();
    } catch (SQLException e) { throw new RuntimeException(e); }
  }

  private Product map(ResultSet rs) throws SQLException {
    return new Product(rs.getString(1), rs.getString(2), rs.getInt(3));
  }
}
