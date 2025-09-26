import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据库查询测试程序
 * 使用PostgreSQL JDBC连接数据库，查找标题包含指定关键词的电影
 */
public class DatabaseSelect {

  // 数据库连接配置
  private static final String URL = "jdbc:postgresql://localhost:5432/postgres";
  private static final String USERNAME = "postgres";
  private static final String PASSWORD = "rootroot";

  public static void main(String[] args) {
    DatabaseSelect dbSelect = new DatabaseSelect();

    // 测试不同的搜索关键词
    String[] keywords = { "The", "Love", "War", "Dream", "Journey" };

    System.out.println("=== PostgreSQL数据库查询性能测试 ===");
    System.out.println("连接信息: " + URL);
    System.out.println("查询表: project1.movies");
    System.out.println("=" + "=".repeat(50));

    for (String keyword : keywords) {
      dbSelect.searchMoviesByTitle(keyword);
    }

    // 进行多次测试以获得平均性能
    System.out.println("\n=== 多次测试平均性能 ===");
    dbSelect.performanceTest("The", 5);
  }

  /**
   * 查找标题包含指定关键词的电影
   */
  public void searchMoviesByTitle(String keyword) {
    Connection conn = null;
    PreparedStatement stmt = null;
    ResultSet rs = null;

    try {
      // 记录连接开始时间
      long connectionStartTime = System.nanoTime();

      // 连接数据库
      conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);

      // 记录连接结束时间
      long connectionEndTime = System.nanoTime();
      long connectionTime = connectionEndTime - connectionStartTime;

      // 准备SQL查询语句
      String sql = "SELECT id, title, director, actors, year FROM project1.movies WHERE title LIKE ? ORDER BY id";
      stmt = conn.prepareStatement(sql);
      stmt.setString(1, "%" + keyword + "%");

      // 记录查询开始时间
      long queryStartTime = System.nanoTime();

      // 执行查询
      rs = stmt.executeQuery();

      // 处理结果
      List<Movie> movies = new ArrayList<>();
      while (rs.next()) {
        Movie movie = new Movie(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("director"),
            rs.getString("actors"),
            rs.getInt("year"));
        movies.add(movie);
      }

      // 记录查询结束时间
      long queryEndTime = System.nanoTime();
      long queryTime = queryEndTime - queryStartTime;
      long totalTime = connectionTime + queryTime;

      // 输出详细结果
      System.out.printf("关键词: %-10s | 找到: %-5d 部电影%n", keyword, movies.size());
      System.out.printf("  连接时间: %8.2f ms%n", connectionTime / 1_000_000.0);
      System.out.printf("  查询时间: %8.2f ms%n", queryTime / 1_000_000.0);
      System.out.printf("  总耗时:   %8.2f ms%n", totalTime / 1_000_000.0);

      // 显示前5个结果
      if (!movies.isEmpty()) {
        System.out.println("  前5个结果:");
        for (int i = 0; i < Math.min(5, movies.size()); i++) {
          Movie movie = movies.get(i);
          System.out.printf("    %d. %s (%d) - %s%n",
              movie.getId(), movie.getTitle(), movie.getYear(), movie.getDirector());
        }
      }
      System.out.println();

    } catch (SQLException e) {
      System.err.println("数据库操作错误: " + e.getMessage());
      e.printStackTrace();
    } finally {
      // 关闭资源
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

  /**
   * 性能测试：多次执行同一查询并计算平均时间
   */
  public void performanceTest(String keyword, int iterations) {
    System.out.printf("对关键词 '%s' 执行 %d 次查询...%n", keyword, iterations);

    long totalConnectionTime = 0;
    long totalQueryTime = 0;
    int totalResults = 0;

    for (int i = 0; i < iterations; i++) {
      Connection conn = null;
      PreparedStatement stmt = null;
      ResultSet rs = null;

      try {
        // 记录连接开始时间
        long connectionStartTime = System.nanoTime();

        conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);

        // 记录连接结束时间
        long connectionEndTime = System.nanoTime();
        long connectionTime = connectionEndTime - connectionStartTime;

        String sql = "SELECT COUNT(*) as count FROM project1.movies WHERE title LIKE ?";
        stmt = conn.prepareStatement(sql);
        stmt.setString(1, "%" + keyword + "%");

        // 记录查询开始时间
        long queryStartTime = System.nanoTime();

        rs = stmt.executeQuery();
        if (rs.next()) {
          totalResults = rs.getInt("count");
        }

        // 记录查询结束时间
        long queryEndTime = System.nanoTime();
        long queryTime = queryEndTime - queryStartTime;

        totalConnectionTime += connectionTime;
        totalQueryTime += queryTime;

        System.out.printf("  第%d次 - 连接: %6.2f ms | 查询: %6.2f ms | 总计: %6.2f ms%n",
            i + 1,
            connectionTime / 1_000_000.0,
            queryTime / 1_000_000.0,
            (connectionTime + queryTime) / 1_000_000.0);

      } catch (SQLException e) {
        System.err.println("测试第" + (i + 1) + "次出错: " + e.getMessage());
      } finally {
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

    double avgConnectionTime = (totalConnectionTime / iterations) / 1_000_000.0;
    double avgQueryTime = (totalQueryTime / iterations) / 1_000_000.0;
    double avgTotalTime = avgConnectionTime + avgQueryTime;

    System.out.println("─".repeat(60));
    System.out.printf("平均连接时间: %8.2f ms%n", avgConnectionTime);
    System.out.printf("平均查询时间: %8.2f ms%n", avgQueryTime);
    System.out.printf("平均总时间:   %8.2f ms%n", avgTotalTime);
    System.out.printf("结果数量:     %8d 条%n", totalResults);
  }

  /**
   * 电影数据类
   */
  static class Movie {
    private int id;
    private String title;
    private String director;
    private String actors;
    private int year;

    public Movie(int id, String title, String director, String actors, int year) {
      this.id = id;
      this.title = title;
      this.director = director;
      this.actors = actors;
      this.year = year;
    }

    // Getters
    public int getId() {
      return id;
    }

    public String getTitle() {
      return title;
    }

    public String getDirector() {
      return director;
    }

    public String getActors() {
      return actors;
    }

    public int getYear() {
      return year;
    }
  }
}