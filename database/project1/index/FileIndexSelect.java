package project1.index;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * 文件查询性能测试（无索引）
 * 查询指定演员名出现的所有电影，统计数量和耗时
 */
public class FileIndexSelect {
  private static final String DATA_FILE = "project1/data_pipe.txt";
  private static final String ACTOR_NAME = "Matt Johansson,Tom Hathaway,Brad Pitt";

  public static void main(String[] args) {
    System.out.println("=== 文件查询性能测试（无索引，等值查询） ===");
    System.out.println("查询演员: " + ACTOR_NAME);
    System.out.println("=".repeat(60));

    long startTime = System.nanoTime();
    int count = 0;
    List<String> examples = new ArrayList<>();
    try {
      List<String> lines = Files.readAllLines(Paths.get(DATA_FILE));
      for (int i = 1; i < lines.size(); i++) { // 跳过表头
        String line = lines.get(i);
        String[] parts = line.split("\\|");
        if (parts.length >= 4) {
          String actors = parts[3];
          // 等值匹配，与数据库索引查询一致
          if (actors.equals(ACTOR_NAME)) {
            count++;
            if (examples.size() < 5) {
              examples.add(String.format("ID:%s - %s - 演员: %s",
                  parts[0], parts[1], actors));
            }
          }
        }
      }
    } catch (IOException e) {
      System.err.println("文件读取错误: " + e.getMessage());
    }
    long endTime = System.nanoTime();
    System.out.println("  示例记录:");
    for (String example : examples) {
      System.out.println("    " + example);
    }
    System.out.printf("\n包含 '%s' 的电影数: %d%n", ACTOR_NAME, count);
    System.out.printf("总耗时: %.2f ms%n", (endTime - startTime) / 1_000_000.0);
  }
}
