package com.kaka.logging;

import com.kaka.workspace.Workspace;
import com.kaka.editor.TextEditor;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * 日志功能测试类
 */
public class LoggerTest {
    public static void main(String[] args) {
        // 创建工作区
        Workspace workspace = new Workspace();
        
        // 创建日志记录器
        Logger logger = new Logger(workspace);
        
        // 创建测试文件
        String testFilename = "test_logging.txt";
        String testContent = "# log\n今天是个写代码的好日子\n记得把实验报告补完";
        
        try {
            // 写入测试文件
            Files.write(Paths.get(testFilename), testContent.getBytes());
            System.out.println("创建测试文件: " + testFilename);
            
            // 加载文件
            System.out.println("\n1. 加载文件: " + testFilename);
            workspace.loadFile(testFilename);
            
            // 检查日志文件是否创建
            File logFile = new File("." + testFilename + ".log");
            if (logFile.exists()) {
                System.out.println("日志文件已创建: " + logFile.getName());
                // 读取日志内容
                List<String> logLines = Files.readAllLines(logFile.toPath());
                System.out.println("\n日志内容:");
                for (String line : logLines) {
                    System.out.println(line);
                }
            } else {
                System.out.println("错误: 日志文件未创建");
            }
            
            // 测试日志命令
            System.out.println("\n2. 执行编辑器命令...");
            TextEditor editor = workspace.getActiveEditor();
            if (editor != null) {
                // 执行各种编辑命令（应该都会被记录）
                editor.append("这是追加的内容");
                workspace.notifyObservers("append \"这是追加的内容\"",editor.getFilename());
                
                editor.insert(2, 1, "这是插入的内容\n");
                workspace.notifyObservers("insert 2:1 \"这是插入的内容\\n\"", editor.getFilename());
                
                editor.delete(2, 1, 5);
                workspace.notifyObservers("delete 2:1 5", editor.getFilename());
                
                editor.undo();
                //workspace.notifyObservers("undo");
                
                editor.redo();
                //workspace.notifyObservers("redo");
                
                // 保存文件
                workspace.saveFile();
                
                // 暂停一下，确保日志写入完成
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            
            // 再次读取日志内容
            if (logFile.exists()) {
                List<String> logLines = Files.readAllLines(logFile.toPath());
                System.out.println("\n更新后的日志内容:");
                for (String line : logLines) {
                    System.out.println(line);
                }
            }
            
            // 测试日志禁用
            System.out.println("\n3. 禁用文件日志记录");
            logger.disableFileLogging(testFilename);
            
            // 再次执行命令，检查是否记录
            if (editor != null) {
                editor.append("\n这行内容不应该被记录");
            }
            
            // 读取日志内容验证
            if (logFile.exists()) {
                List<String> logLines = Files.readAllLines(logFile.toPath());
                System.out.println("\n最后一次检查日志内容:");
                for (String line : logLines) {
                    System.out.println(line);
                }
            }
            
            // 清理测试文件
            Files.deleteIfExists(Paths.get(testFilename));
            Files.deleteIfExists(Paths.get("." + testFilename + ".log"));
            Files.deleteIfExists(Paths.get(".editor.log"));
            System.out.println("\n清理测试文件完成");
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}