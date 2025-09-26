import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件查询测试程序
 * 读取data_pipe.txt文件，查找标题包含指定关键词的电影
 */
public class FileSelect {

  // 数据文件路径
  private static final String DATA_FILE = "../data_pipe.txt";

  public static void main(String[] args) {
    FileSelect fileSelect = new FileSelect();

    // 测试不同的搜索关键词
    String[] keywords = { "The", "Love", "War", "Dream", "Journey" };

    System.out.println("=== 文件查询性能测试 ===");
    System.out.println("数据文件: " + DATA_FILE);
    System.out.println("=" + "=".repeat(50));

    for (String keyword : keywords) {
      fileSelect.searchMoviesByTitle(keyword);
    }

    // 进行多次测试以获得平均性能
    System.out.println("\n=== 多次测试平均性能 ===");
    fileSelect.performanceTest("The", 5);
  }

  /**
   * 查找标题包含指定关键词的电影
   */
  public void searchMoviesByTitle(String keyword) {
    try {
      // 记录开始时间
      long startTime = System.nanoTime();

      // 读取文件
      List<String> lines = Files.readAllLines(Paths.get(DATA_FILE));

      // 处理数据
      List<Movie> movies = new ArrayList<>();

      // 跳过表头（第一行）
      for (int i = 1; i < lines.size(); i++) {
        String line = lines.get(i);
        String[] parts = line.split("\\|");

        if (parts.length >= 5) {
          String title = parts[1];

          // 检查标题是否包含关键词
          if (title.toLowerCase().contains(keyword.toLowerCase())) {
            Movie movie = new Movie(
                Integer.parseInt(parts[0]), // id
                parts[1], // title
                parts[2], // director
                parts[3], // actors
                Integer.parseInt(parts[4]) // year
            );
            movies.add(movie);
          }
        }
      }

      // 记录结束时间
      long endTime = System.nanoTime();
      long executionTime = endTime - startTime;

      // 输出结果
      System.out.printf("关键词: %-10s | 找到: %-5d 部电影 | 执行时间: %-10.2f ms%n",
          keyword, movies.size(), executionTime / 1_000_000.0);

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

    } catch (IOException e) {
      System.err.println("文件读取错误: " + e.getMessage());
      e.printStackTrace();
    } catch (NumberFormatException e) {
      System.err.println("数据格式错误: " + e.getMessage());
      e.printStackTrace();
    }
  }

  /**
   * 性能测试：多次执行同一查询并计算平均时间
   */
  public void performanceTest(String keyword, int iterations) {
    System.out.printf("对关键词 '%s' 执行 %d 次查询...%n", keyword, iterations);

    long totalTime = 0;
    int totalResults = 0;

    for (int i = 0; i < iterations; i++) {
      try {
        long startTime = System.nanoTime();

        List<String> lines = Files.readAllLines(Paths.get(DATA_FILE));
        int count = 0;

        // 跳过表头，统计包含关键词的记录数
        for (int j = 1; j < lines.size(); j++) {
          String line = lines.get(j);
          String[] parts = line.split("\\|");

          if (parts.length >= 2) {
            String title = parts[1];
            if (title.toLowerCase().contains(keyword.toLowerCase())) {
              count++;
            }
          }
        }

        totalResults = count;
        long endTime = System.nanoTime();
        totalTime += (endTime - startTime);

        System.out.printf("  第%d次: %.2f ms%n", i + 1, (endTime - startTime) / 1_000_000.0);

      } catch (IOException e) {
        System.err.println("测试第" + (i + 1) + "次出错: " + e.getMessage());
      }
    }

    double avgTime = (totalTime / iterations) / 1_000_000.0;
    System.out.printf("平均执行时间: %.2f ms | 结果数量: %d%n", avgTime, totalResults);
  }

  /**
   * 获取文件信息
   */
  public void getFileInfo() {
    try {
      File file = new File(DATA_FILE);
      if (file.exists()) {
        System.out.printf("文件大小: %.2f MB%n", file.length() / (1024.0 * 1024.0));

        List<String> lines = Files.readAllLines(Paths.get(DATA_FILE));
        System.out.printf("总行数: %d (包含表头)%n", lines.size());
        System.out.printf("数据行数: %d%n", lines.size() - 1);
      } else {
        System.out.println("数据文件不存在: " + DATA_FILE);
      }
    } catch (IOException e) {
      System.err.println("获取文件信息错误: " + e.getMessage());
    }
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