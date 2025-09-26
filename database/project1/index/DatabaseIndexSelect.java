package project1.index;

import java.sql.*;

/**
 * 使用索引的数据库查询性能测试
 * 查询指定演员名出现的所有电影，统计数量和耗时
 * 假设 actors 字段已建立索引
 */
public class DatabaseIndexSelect {
  private static final String URL = "jdbc:postgresql://localhost:5432/postgres";
  private static final String USERNAME = "postgres";
  private static final String PASSWORD = "rootroot";
  private static final String ACTOR_NAME = "Matt Johansson,Tom Hathaway,Brad Pitt";

  public static void main(String[] args) {
    try {
      Class.forName("org.postgresql.Driver");
    } catch (ClassNotFoundException e) {
      System.err.println("无法加载PostgreSQL驱动程序: " + e.getMessage());
      return;
    }

    System.out.println("=== 使用索引的数据库查询性能测试（等值查询） ===");
    System.out.println("查询演员: " + ACTOR_NAME);
    System.out.println("=".repeat(60));

    /*
     * 确保已在数据库执行：
     * CREATE INDEX idx_actors_eq ON project1.movies(actors);
     * 这样等值查询 WHERE actors = ? 可以充分利用B树索引。
     */

    long totalStart = System.nanoTime();
    try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {
      long opStart = System.nanoTime();
      String sql = "SELECT id, title, actors FROM project1.movies WHERE actors = ?";
      try (PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, ACTOR_NAME);
        try (ResultSet rs = stmt.executeQuery()) {
          int count = 0;
          System.out.println("  示例记录:");
          while (rs.next()) {
            if (count < 5) {
              System.out.printf("    ID:%d - %s - 演员: %s%n",
                  rs.getInt("id"),
                  rs.getString("title"),
                  rs.getString("actors"));
            }
            count++;
          }
          long opEnd = System.nanoTime();
          long totalEnd = opEnd;
          System.out.printf("\n包含 '%s' 的电影数: %d%n", ACTOR_NAME, count);
          System.out.printf("操作耗时(不含连接): %.2f ms%n", (opEnd - opStart) / 1_000_000.0);
          System.out.printf("总耗时(含连接): %.2f ms%n", (totalEnd - totalStart) / 1_000_000.0);
        }
      }
    } catch (SQLException e) {
      System.err.println("数据库查询错误: " + e.getMessage());
      e.printStackTrace();
    }
  }
}
