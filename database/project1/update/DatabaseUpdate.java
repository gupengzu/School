package project1.update;

import java.sql.*;

/**
 * 数据库更新测试程序
 * 使用PostgreSQL JDBC连接数据库，将演员名字中的"To"替换为"TTOO"
 */
public class DatabaseUpdate {

  // 数据库连接配置
  private static final String URL = "jdbc:postgresql://localhost:5432/postgres";
  private static final String USERNAME = "postgres";
  private static final String PASSWORD = "rootroot";

  public static void main(String[] args) {
    // 加载PostgreSQL JDBC驱动程序
    try {
      Class.forName("org.postgresql.Driver");
    } catch (ClassNotFoundException e) {
      System.err.println("无法加载PostgreSQL驱动程序: " + e.getMessage());
      return;
    }

    DatabaseUpdate dbUpdate = new DatabaseUpdate();

    System.out.println("=== PostgreSQL数据库更新性能测试 ===");
    System.out.println("连接信息: " + URL);
    System.out.println("更新操作: 将actors字段中的'To'替换为'TTOO'");
    System.out.println("=" + "=".repeat(50));

    // 首先查看当前包含"To"的记录数
    dbUpdate.countRecordsWithPattern("To");

    // 执行更新操作
    dbUpdate.updateActorsField();

    // 查看更新后的结果
    dbUpdate.countRecordsWithPattern("TTOO");

    // 恢复数据（将"TTOO"改回"To"）
    System.out.println("\n=== 恢复数据 ===");
    dbUpdate.restoreActorsField();

    // 验证恢复结果
    dbUpdate.countRecordsWithPattern("To");
  }

  /**
   * 统计包含指定模式的记录数
   */
  public void countRecordsWithPattern(String pattern) {
    Connection conn = null;
    PreparedStatement stmt = null;
    ResultSet rs = null;

    try {
      conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);

      String sql = "SELECT COUNT(*) as count FROM project1.movies WHERE actors LIKE ?";
      stmt = conn.prepareStatement(sql);
      stmt.setString(1, "%" + pattern + "%");

      rs = stmt.executeQuery();

      if (rs.next()) {
        int count = rs.getInt("count");
        System.out.printf("包含 '%s' 的记录数: %d%n", pattern, count);

        // 显示几个示例
        showExamples(pattern, 5);
      }

    } catch (SQLException e) {
      System.err.println("统计记录错误: " + e.getMessage());
      e.printStackTrace();
    } finally {
      closeResources(rs, stmt, conn);
    }
  }

  /**
   * 显示包含指定模式的示例记录
   */
  private void showExamples(String pattern, int limit) {
    Connection conn = null;
    PreparedStatement stmt = null;
    ResultSet rs = null;

    try {
      conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);

      String sql = "SELECT id, title, actors FROM project1.movies WHERE actors LIKE ? LIMIT ?";
      stmt = conn.prepareStatement(sql);
      stmt.setString(1, "%" + pattern + "%");
      stmt.setInt(2, limit);

      rs = stmt.executeQuery();

      System.out.println("  示例记录:");
      int count = 0;
      while (rs.next() && count < limit) {
        System.out.printf("    ID:%d - %s - 演员: %s%n",
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("actors"));
        count++;
      }

    } catch (SQLException e) {
      System.err.println("显示示例错误: " + e.getMessage());
    } finally {
      closeResources(rs, stmt, conn);
    }
  }

  /**
   * 更新actors字段，将"To"替换为"TTOO"
   */
  public void updateActorsField() {
    Connection conn = null;
    PreparedStatement stmt = null;

    long totalStart = System.nanoTime(); // 总耗时起点（含连接）
    try {
      conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
      long opStart = System.nanoTime(); // 操作耗时起点（不含连接）

      // 使用REPLACE函数进行批量更新
      String sql = "UPDATE project1.movies SET actors = REPLACE(actors, 'To', 'TTOO') WHERE actors LIKE '%To%'";
      stmt = conn.prepareStatement(sql);

      // 执行更新
      int affectedRows = stmt.executeUpdate();

      long opEnd = System.nanoTime();
      long totalEnd = opEnd;
      long opTime = opEnd - opStart;
      long totalTime = totalEnd - totalStart;

      System.out.printf("✅ 数据库更新完成!%n");
      System.out.printf("   影响行数: %d%n", affectedRows);
      System.out.printf("   操作耗时(不含连接): %.2f ms%n", opTime / 1_000_000.0);
      System.out.printf("   总耗时(含连接): %.2f ms%n", totalTime / 1_000_000.0);

    } catch (SQLException e) {
      System.err.println("更新数据错误: " + e.getMessage());
      e.printStackTrace();
    } finally {
      closeResources(null, stmt, conn);
    }
  }

  /**
   * 恢复数据，将"TTOO"替换回"To"
   */
  public void restoreActorsField() {
    Connection conn = null;
    PreparedStatement stmt = null;

    long totalStart = System.nanoTime(); // 总耗时起点（含连接）
    try {
      conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
      long opStart = System.nanoTime(); // 操作耗时起点（不含连接）

      String sql = "UPDATE project1.movies SET actors = REPLACE(actors, 'TTOO', 'To') WHERE actors LIKE '%TTOO%'";
      stmt = conn.prepareStatement(sql);

      int affectedRows = stmt.executeUpdate();

      long opEnd = System.nanoTime();
      long totalEnd = opEnd;
      long opTime = opEnd - opStart;
      long totalTime = totalEnd - totalStart;

      System.out.printf("✅ 数据恢复完成!%n");
      System.out.printf("   恢复行数: %d%n", affectedRows);
      System.out.printf("   操作耗时(不含连接): %.2f ms%n", opTime / 1_000_000.0);
      System.out.printf("   总耗时(含连接): %.2f ms%n", totalTime / 1_000_000.0);

    } catch (SQLException e) {
      System.err.println("恢复数据错误: " + e.getMessage());
      e.printStackTrace();
    } finally {
      closeResources(null, stmt, conn);
    }
  }

  /**
   * 性能压力测试
   */
  public void performanceStressTest(int iterations) {
    System.out.printf("\n=== 性能压力测试 (%d次更新操作) ===%n", iterations);

    long totalTime = 0;
    int totalAffected = 0;

    for (int i = 0; i < iterations; i++) {
      Connection conn = null;
      PreparedStatement stmt = null;

      try {
        long startTime = System.nanoTime();

        conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);

        // 交替执行更新和恢复操作
        String sql;
        if (i % 2 == 0) {
          sql = "UPDATE project1.movies SET actors = REPLACE(actors, 'To', 'TTOO') WHERE actors LIKE '%To%'";
        } else {
          sql = "UPDATE project1.movies SET actors = REPLACE(actors, 'TTOO', 'To') WHERE actors LIKE '%TTOO%'";
        }

        stmt = conn.prepareStatement(sql);
        int affected = stmt.executeUpdate();
        totalAffected += affected;

        long endTime = System.nanoTime();
        long executionTime = endTime - startTime;
        totalTime += executionTime;

        System.out.printf("  第%d次: %.2f ms, 影响行数: %d%n",
            i + 1, executionTime / 1_000_000.0, affected);

      } catch (SQLException e) {
        System.err.println("压力测试第" + (i + 1) + "次出错: " + e.getMessage());
      } finally {
        closeResources(null, stmt, conn);
      }
    }

    double avgTime = (totalTime / iterations) / 1_000_000.0;
    System.out.printf("平均执行时间: %.2f ms%n", avgTime);
    System.out.printf("总影响行数: %d%n", totalAffected);
  }

  /**
   * 关闭数据库资源
   */
  private void closeResources(ResultSet rs, PreparedStatement stmt, Connection conn) {
    try {
      if (rs != null)
        rs.close();
      if (stmt != null)
        stmt.close();
      if (conn != null)
        conn.close();
    } catch (SQLException e) {
      System.err.println("关闭资源错误: " + e.getMessage());
    }
  }
}