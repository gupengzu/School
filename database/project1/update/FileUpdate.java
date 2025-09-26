package project1.update;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件更新测试程序
 * 读取data_pipe.txt文件，将演员名字中的"To"替换为"TTOO"
 */
public class FileUpdate {

  // 数据文件路径
  private static final String DATA_FILE = "project1/data_pipe.txt";
  private static final String BACKUP_FILE = "project1/data_pipe_backup.txt";

  public static void main(String[] args) {
    FileUpdate fileUpdate = new FileUpdate();

    System.out.println("=== 文件更新性能测试 ===");
    System.out.println("数据文件: " + DATA_FILE);
    System.out.println("更新操作: 将actors字段中的'To'替换为'TTOO'");
    System.out.println("=" + "=".repeat(50));

    // 创建备份文件
    fileUpdate.createBackup();

    // 统计当前包含"To"的记录数
    fileUpdate.countRecordsWithPattern("To");

    // 执行更新操作
    fileUpdate.updateActorsField();

    // 统计更新后包含"TTOO"的记录数
    fileUpdate.countRecordsWithPattern("TTOO");

    // 恢复数据
    System.out.println("\n=== 恢复数据 ===");
    fileUpdate.restoreFromBackup();

    // 验证恢复结果
    fileUpdate.countRecordsWithPattern("To");
  }

  /**
   * 创建备份文件
   */
  public void createBackup() {
    try {
      Files.copy(Paths.get(DATA_FILE), Paths.get(BACKUP_FILE),
          StandardCopyOption.REPLACE_EXISTING);
      System.out.println("✅ 备份文件已创建: " + BACKUP_FILE);
    } catch (IOException e) {
      System.err.println("创建备份失败: " + e.getMessage());
    }
  }

  /**
   * 统计包含指定模式的记录数
   */
  public void countRecordsWithPattern(String pattern) {
    try {
      List<String> lines = Files.readAllLines(Paths.get(DATA_FILE));
      int count = 0;
      List<String> examples = new ArrayList<>();

      // 跳过表头
      for (int i = 1; i < lines.size() && examples.size() < 5; i++) {
        String line = lines.get(i);
        String[] parts = line.split("\\|");

        if (parts.length >= 4) {
          String actors = parts[3]; // actors字段
          if (actors.contains(pattern)) {
            count++;
            if (examples.size() < 5) {
              examples.add(String.format("ID:%s - %s - 演员: %s",
                  parts[0], parts[1], actors));
            }
          }
        }
      }

      System.out.printf("包含 '%s' 的记录数: %d%n", pattern, count);

      if (!examples.isEmpty()) {
        System.out.println("  示例记录:");
        for (String example : examples) {
          System.out.println("    " + example);
        }
      }

    } catch (IOException e) {
      System.err.println("统计记录错误: " + e.getMessage());
    }
  }

  /**
   * 更新actors字段，将"To"替换为"TTOO"
   */
  public void updateActorsField() {
    try {
      // 记录开始时间
      long startTime = System.nanoTime();

      // 读取所有行
      List<String> lines = Files.readAllLines(Paths.get(DATA_FILE));
      List<String> updatedLines = new ArrayList<>();
      int updatedCount = 0;

      // 处理每一行
      for (String line : lines) {
        String[] parts = line.split("\\|");

        if (parts.length >= 4 && !line.startsWith("id|")) { // 跳过表头
          String actors = parts[3];
          if (actors.contains("To")) {
            parts[3] = actors.replace("To", "TTOO");
            updatedCount++;
          }
          // 重新组装行
          updatedLines.add(String.join("|", parts));
        } else {
          // 保持表头或格式不正确的行不变
          updatedLines.add(line);
        }
      }

      // 写回文件
      Files.write(Paths.get(DATA_FILE), updatedLines,
          StandardOpenOption.WRITE,
          StandardOpenOption.TRUNCATE_EXISTING);

      // 记录结束时间
      long endTime = System.nanoTime();
      long executionTime = endTime - startTime;

      System.out.printf("✅ 文件更新完成!%n");
      System.out.printf("   更新行数: %d%n", updatedCount);
      System.out.printf("   执行时间: %.2f ms%n", executionTime / 1_000_000.0);

    } catch (IOException e) {
      System.err.println("更新文件错误: " + e.getMessage());
      e.printStackTrace();
    }
  }

  /**
   * 从备份恢复数据
   */
  public void restoreFromBackup() {
    try {
      long startTime = System.nanoTime();

      Files.copy(Paths.get(BACKUP_FILE), Paths.get(DATA_FILE),
          StandardCopyOption.REPLACE_EXISTING);

      long endTime = System.nanoTime();
      long executionTime = endTime - startTime;

      System.out.printf("✅ 数据恢复完成!%n");
      System.out.printf("   执行时间: %.2f ms%n", executionTime / 1_000_000.0);

    } catch (IOException e) {
      System.err.println("恢复数据错误: " + e.getMessage());
      e.printStackTrace();
    }
  }

  /**
   * 性能压力测试
   */
  public void performanceStressTest(int iterations) {
    System.out.printf("\n=== 性能压力测试 (%d次更新操作) ===%n", iterations);

    long totalTime = 0;
    int totalUpdated = 0;

    for (int i = 0; i < iterations; i++) {
      try {
        long startTime = System.nanoTime();

        List<String> lines = Files.readAllLines(Paths.get(DATA_FILE));
        List<String> updatedLines = new ArrayList<>();
        int updatedCount = 0;

        // 交替执行更新和恢复操作
        String searchPattern = (i % 2 == 0) ? "To" : "TTOO";
        String replacePattern = (i % 2 == 0) ? "TTOO" : "To";

        for (String line : lines) {
          String[] parts = line.split("\\|");

          if (parts.length >= 4 && !line.startsWith("id|")) {
            String actors = parts[3];
            if (actors.contains(searchPattern)) {
              parts[3] = actors.replace(searchPattern, replacePattern);
              updatedCount++;
            }
            updatedLines.add(String.join("|", parts));
          } else {
            updatedLines.add(line);
          }
        }

        Files.write(Paths.get(DATA_FILE), updatedLines,
            StandardOpenOption.WRITE,
            StandardOpenOption.TRUNCATE_EXISTING);

        totalUpdated += updatedCount;
        long endTime = System.nanoTime();
        long executionTime = endTime - startTime;
        totalTime += executionTime;

        System.out.printf("  第%d次: %.2f ms, 更新行数: %d%n",
            i + 1, executionTime / 1_000_000.0, updatedCount);

      } catch (IOException e) {
        System.err.println("压力测试第" + (i + 1) + "次出错: " + e.getMessage());
      }
    }

    double avgTime = (totalTime / iterations) / 1_000_000.0;
    System.out.printf("平均执行时间: %.2f ms%n", avgTime);
    System.out.printf("总更新行数: %d%n", totalUpdated);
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
        System.out.printf("总行数: %d%n", lines.size());
      } else {
        System.out.println("数据文件不存在: " + DATA_FILE);
      }
    } catch (IOException e) {
      System.err.println("获取文件信息错误: " + e.getMessage());
    }
  }

  /**
   * 清理备份文件
   */
  public void cleanup() {
    try {
      Files.deleteIfExists(Paths.get(BACKUP_FILE));
      System.out.println("✅ 备份文件已清理");
    } catch (IOException e) {
      System.err.println("清理备份文件错误: " + e.getMessage());
    }
  }
}