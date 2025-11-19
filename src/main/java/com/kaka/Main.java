package com.kaka;

import com.kaka.editor.TextEditor;
import com.kaka.logging.Logger;
import com.kaka.workspace.Workspace;

import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.io.File;
import java.io.IOException;

/**
 * 主程序类，提供交互式命令行界面
 */
public class Main {
    private static Workspace workspace;
    private static Logger logger;
    private static Scanner scanner;
    
    public static void main(String[] args) {
        // 初始化工作区和日志
        workspace = new Workspace();
        logger = new Logger(workspace);
        scanner = new Scanner(System.in);
        
        // 加载工作区状态
        workspace.restoreState();
        
        // 设置日志初始状态
        // 日志状态由每个编辑器独立管理
        
        // 显示欢迎信息
        System.out.println("====================================");
        System.out.println("= 基于字符命令界面的文本编辑器      =");
        System.out.println("= 输入 'help' 查看可用命令          =");
        System.out.println("====================================");
        
        // 命令处理循环
        boolean running = true;
        while (running) {
            // 显示当前活动文件
            if (workspace.getActiveEditor() != null) {
                String filename = workspace.getActiveEditor().getFilename();
                String modified = workspace.getActiveEditor().isModified() ? "*" : "";
                System.out.printf("[%s%s]> ", filename, modified);
            } else {
                System.out.print(">[无活动文件]> ");
            }
            
            // 读取用户输入
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) continue;
            
            // 解析命令
            String[] parts = input.split(" ", 2);
            String command = parts[0].toLowerCase();
            String argsStr = parts.length > 1 ? parts[1] : "";
            
            // 执行命令
            switch (command) {
                case "help":
                    showHelp();
                    break;
                case "load":
                    handleLoad(argsStr);
                    break;
                case "save":
                    handleSave(argsStr);
                    break;
                case "init":
                    handleInit(argsStr);
                    break;
                case "close":
                    handleClose(argsStr);
                    break;
                case "edit":
                    handleEdit(argsStr);
                    break;
                case "editor-list":
                    handleEditorList();
                    break;
                case "dir-tree":
                    handleDirTree(argsStr);
                    break;
                case "append":
                    handleAppend(argsStr);
                    break;
                case "insert":
                    handleInsert(argsStr);
                    break;
                case "delete":
                    handleDelete(argsStr);
                    break;
                case "replace":
                    handleReplace(argsStr);
                    break;
                case "show":
                    handleShow(argsStr);
                    break;
                case "undo":
                    handleUndo();
                    break;
                case "redo":
                    handleRedo();
                    break;
                case "log-on":
                    handleLogOn(argsStr);
                    break;
                case "log-off":
                    handleLogOff(argsStr);
                    break;
                case "log-show":
                    handleLogShow(argsStr);
                    break;
                case "exit":
                    running = handleExit();
                    break;
                default:
                    System.out.println("未知命令: " + command);
                    System.out.println("输入 'help' 查看可用命令");
                    break;
            }
        }
        
        // 关闭资源
        scanner.close();
    }
    
    /**
     * 显示帮助信息
     */
    private static void showHelp() {
        System.out.println("可用命令:");
        System.out.println("工作区命令:");
        System.out.println("  load <file>          - 加载文件");
        System.out.println("  save [file|all]      - 保存文件");
        System.out.println("  init <file> [with-log] - 创建新缓冲区");
        System.out.println("  close [file]         - 关闭文件");
        System.out.println("  edit <file>          - 切换活动文件");
        System.out.println("  editor-list          - 显示文件列表");
        System.out.println("  dir-tree [path]      - 显示目录树");
        System.out.println("  undo                 - 撤销");
        System.out.println("  redo                 - 重做");
        System.out.println("  exit                 - 退出程序");
        System.out.println("");
        System.out.println("编辑命令:");
        System.out.println("  append <text>        - 追加一行文本");
        System.out.println("  insert <line> <text> - 在指定行前插入文本");
        System.out.println("  delete <line>        - 删除指定行");
        System.out.println("  replace <line> <text> - 替换指定行文本");
        System.out.println("  show [start] [end]   - 显示文本内容，可指定行范围");
        System.out.println("");
        System.out.println("日志命令:");
        System.out.println("  log-on               - 启用日志记录");
        System.out.println("  log-off              - 禁用日志记录");
        System.out.println("  log-show <logfile>   - 查看日志文件内容");
    }
    
    /**
     * 处理load命令
     */
    private static void handleLoad(String argsStr) {
        if (argsStr.isEmpty()) {
            System.out.println("用法: load <filename>");
            return;
        }
        
        if (workspace.loadFile(argsStr)) {
            System.out.println("文件已加载: " + argsStr);
        } else {
            System.out.println("加载文件失败: " + argsStr);
        }
    }
    

    
    /**
     * 处理close命令 - 添加保存提示
     */
    private static void handleClose(String argsStr) {
        TextEditor editorToClose;
        String filename = ""; // 初始化filename变量
        
        if (argsStr.isEmpty()) {
            // 关闭当前活动文件
            editorToClose = workspace.getActiveEditor();
            if (editorToClose == null) {
                System.out.println("没有活动文件可关闭");
                return;
            }
            filename = editorToClose.getFilename();
        } else {
            // 关闭指定文件
            TextEditor targetEditor = null;
            
            // 检查是否直接匹配完整路径
            if (workspace.getEditors().containsKey(argsStr)) {
                targetEditor = workspace.getEditors().get(argsStr);
                filename = argsStr;
            } else {
                // 检查是否匹配简单文件名
                File simpleFile = new File(argsStr);
                String simpleFilename = simpleFile.getName();
                
                for (Map.Entry<String, TextEditor> entry : workspace.getEditors().entrySet()) {
                    String fullPath = entry.getKey();
                    File fullFile = new File(fullPath);
                    if (fullFile.getName().equals(simpleFilename)) {
                        targetEditor = entry.getValue();
                        filename = fullPath;
                        break;
                    }
                }
            }
            
            if (targetEditor == null) {
                System.out.println("文件未打开: " + argsStr);
                return;
            }
            
            editorToClose = targetEditor;
        }
        
        // 检查文件是否已修改
        if (editorToClose.isModified()) {
            System.out.print("文件已修改，是否保存? (y/n): ");
            String response = scanner.nextLine().trim().toLowerCase();
            
            if (response.equals("y")) {
                // 保存文件
                TextEditor temp = workspace.getActiveEditor();
                workspace.setActiveEditor(editorToClose);
                workspace.saveFile();
                workspace.setActiveEditor(temp);
            }
        }
        
        // 关闭文件
        boolean success = workspace.closeFile(filename);
        if (success) {
            System.out.println("文件已关闭: " + filename);
        } else {
            System.out.println("关闭文件失败: " + filename);
        }
    }
    
    /**
     * 处理append命令
     */
    private static void handleAppend(String argsStr) {
        TextEditor editor = workspace.getActiveEditor();
        if (editor == null) {
            System.out.println("没有活动文件，无法追加内容");
            return;
        }
        editor.append(argsStr);
        // 记录日志
        workspace.notifyObservers("append \"" + argsStr + "\"",editor.getFilename());
        System.out.println("内容已追加");
    }
    
    /**
     * 处理insert命令
     */
    private static void handleInsert(String argsStr) {
        TextEditor editor = workspace.getActiveEditor();
        if (editor == null) {
            System.out.println("没有活动文件，无法插入内容");
            return;
        }
        
        try {
            // 解析行号和列号 <line:col>
            String[] parts = argsStr.split(" ", 2);
            String[] position = parts[0].split(":");
            int line = Integer.parseInt(position[0]);
            int col = Integer.parseInt(position[1]);
            String text = parts.length > 1 ? parts[1] : "";
            
            editor.insert(line, col, text);
            // 记录日志
            workspace.notifyObservers("insert " + line + ":" + col + " \"" + text + "\"",editor.getFilename());
            System.out.println("内容已插入到位置 " + line + ":" + col);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("用法: insert <line:col> \"text\"");
        } catch (IllegalArgumentException e) {
            System.out.println("错误: " + e.getMessage());
        }
    }
    
    /**
     * 处理delete命令
     */
    private static void handleDelete(String argsStr) {
        TextEditor editor = workspace.getActiveEditor();
        if (editor == null) {
            System.out.println("没有活动文件，无法删除内容");
            return;
        }
        
        try {
            // 解析行号列号和长度 <line:col> <len>
            String[] parts = argsStr.split(" ", 2);
            String[] position = parts[0].split(":");
            int line = Integer.parseInt(position[0]);
            int col = Integer.parseInt(position[1]);
            int len = Integer.parseInt(parts[1]);
            
            editor.delete(line, col, len);
            // 记录日志
            workspace.notifyObservers("delete " + line + ":" + col + " " + len,editor.getFilename());
            System.out.println("从位置 " + line + ":" + col + " 删除了 " + len + " 个字符");
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("用法: delete <line:col> <len>");
        } catch (IllegalArgumentException e) {
            System.out.println("错误: " + e.getMessage());
        }
    }
    
    /**
     * 处理replace命令
     */
    private static void handleReplace(String argsStr) {
        TextEditor editor = workspace.getActiveEditor();
        if (editor == null) {
            System.out.println("没有活动文件，无法替换内容");
            return;
        }
        
        try {
            // 解析行号列号、长度和文本 <line:col> <len> "text"
            String[] parts = argsStr.split(" ", 3);
            String[] position = parts[0].split(":");
            int line = Integer.parseInt(position[0]);
            int col = Integer.parseInt(position[1]);
            int len = Integer.parseInt(parts[1]);
            String text = parts.length > 2 ? parts[2] : "";
            
            editor.replace(line, col, len, text);
            // 记录日志
            workspace.notifyObservers("replace " + line + ":" + col + " " + len + " \"" + text + "\"",editor.getFilename());
            System.out.println("从位置 " + line + ":" + col + " 替换了 " + len + " 个字符");
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("用法: replace <line:col> <len> \"text\"");
        } catch (IllegalArgumentException e) {
            System.out.println("错误: " + e.getMessage());
        }
    }
    
    /**
     * 处理show命令
     */
    private static void handleShow(String argsStr) {
        TextEditor editor = workspace.getActiveEditor();
        if (editor == null) {
            System.out.println("没有活动文件，无法显示内容");
            return;
        }
        
        if (argsStr == null || argsStr.isEmpty()) {
            // 显示所有内容
            System.out.println(editor.showAll());
        } else {
            try {
                // 解析行号范围 [start:end]
                String[] parts = argsStr.split(":");
                int startLine = Integer.parseInt(parts[0]);
                int endLine = parts.length > 1 ? Integer.parseInt(parts[1]) : startLine;
                
                System.out.println(editor.show(startLine, endLine));
            } catch (NumberFormatException e) {
                System.out.println("用法: show [start:end]");
            } catch (IllegalArgumentException e) {
                System.out.println("错误: " + e.getMessage());
            }
        }
    }
    
    /**
     * 处理undo命令
     */
    private static void handleUndo() {
        TextEditor editor = workspace.getActiveEditor();
        if (editor == null) {
            System.out.println("没有活动文件，无法撤销操作");
            return;
        }
        
        if (editor.undo()) {
            // 记录日志
            //workspace.notifyObservers("undo",editor.getFilename());
            System.out.println("操作已撤销");
        } else {
            System.out.println("没有可撤销的操作");
        }
    }
    
    /**
     * 处理redo命令
     */
    private static void handleRedo() {
        TextEditor editor = workspace.getActiveEditor();
        if (editor == null) {
            System.out.println("没有活动文件，无法重做操作");
            return;
        }
        
        if (editor.redo()) {
            // 记录日志
            //workspace.notifyObservers("redo",editor.getFilename());
            System.out.println("操作已重做");
        } else {
            System.out.println("没有可重做的操作");
        }
    }
    
    /**
     * 处理log-on命令
     */
    private static void handleLogOn(String argsStr) {
        String filename;
        TextEditor editor;
        
        if (argsStr.isEmpty()) {
            // 没有指定文件，使用当前活动文件
            editor = workspace.getActiveEditor();
            if (editor == null) {
                System.out.println("错误: 没有活动文件");
                return;
            }
            filename = editor.getFilename();
        } else {
            // 指定了文件
            filename = argsStr.trim();
            TextEditor targetEditor = null;
            
            // 检查是否直接匹配完整路径
            if (workspace.getEditors().containsKey(filename)) {
                targetEditor = workspace.getEditors().get(filename);
            } else {
                // 检查是否匹配简单文件名
                File simpleFile = new File(filename);
                String simpleFilename = simpleFile.getName();
                
                for (Map.Entry<String, TextEditor> entry : workspace.getEditors().entrySet()) {
                    String fullPath = entry.getKey();
                    File fullFile = new File(fullPath);
                    if (fullFile.getName().equals(simpleFilename)) {
                        targetEditor = entry.getValue();
                        filename = fullPath;
                        break;
                    }
                }
            }
            
            if (targetEditor == null) {
                System.out.println("错误: 文件未打开: " + argsStr);
                return;
            }
            
            editor = targetEditor;
        }
        
        // 启用日志
        editor.setLoggingEnabled(true);
        System.out.println("日志已启用: " + filename);
        
        // 触发日志事件
        workspace.notifyObservers("log-on", filename);
    }
    
    /**
     * 处理log-off命令
     */
    private static void handleLogOff(String argsStr) {
        String filename;
        TextEditor editor;
        
        if (argsStr.isEmpty()) {
            // 没有指定文件，使用当前活动文件
            editor = workspace.getActiveEditor();
            if (editor == null) {
                System.out.println("错误: 没有活动文件");
                return;
            }
            filename = editor.getFilename();
        } else {
            // 指定了文件
            filename = argsStr.trim();
            TextEditor targetEditor = null;
            
            // 检查是否直接匹配完整路径
            if (workspace.getEditors().containsKey(filename)) {
                targetEditor = workspace.getEditors().get(filename);
            } else {
                // 检查是否匹配简单文件名
                File simpleFile = new File(filename);
                String simpleFilename = simpleFile.getName();
                
                for (Map.Entry<String, TextEditor> entry : workspace.getEditors().entrySet()) {
                    String fullPath = entry.getKey();
                    File fullFile = new File(fullPath);
                    if (fullFile.getName().equals(simpleFilename)) {
                        targetEditor = entry.getValue();
                        filename = fullPath;
                        break;
                    }
                }
            }
            
            if (targetEditor == null) {
                System.out.println("错误: 文件未打开: " + argsStr);
                return;
            }
            
            editor = targetEditor;
        }
        
        // 关闭日志
        editor.setLoggingEnabled(false);
        System.out.println("日志已关闭: " + filename);
        
        // 触发日志事件
        workspace.notifyObservers("log-off" , filename);
    }
    
    /**
     * 处理log-show命令
     */
    private static void handleLogShow(String argsStr) {
        String filename;
        
        if (argsStr.isEmpty()) {
            // 没有指定文件，使用当前活动文件
            TextEditor editor = workspace.getActiveEditor();
            if (editor == null) {
                System.out.println("错误: 没有活动文件");
                return;
            }
            filename = editor.getFilename();
        } else {
            // 指定了文件
            filename = argsStr.trim();
        }
        
        // 提取简单文件名或使用完整路径
        File file = new File(filename);
        String simpleFilename = file.getName();
        
        // 直接显示日志，不检查文件是否打开
        logger.showLog(simpleFilename);
    }
    
    /**
     * 处理init命令 - 创建新缓冲区
     */
    private static void handleInit(String argsStr) {
        if (argsStr.isEmpty()) {
            System.out.println("用法: init <file> [with-log]");
            return;
        }
        
        try {
            String[] parts = argsStr.split(" ");
            String filename = parts[0];
            boolean withLog = parts.length > 1 && parts[1].equals("with-log");
            
            // 确保文件路径与其他命令一致（保存到TextFile目录）
            File file;
            if (filename.startsWith("/") || filename.contains(":")) {
                // 绝对路径，直接使用
                file = new File(filename);
            } else if (filename.startsWith("WorkSpace/TextFile")) {
                // 已经是完整的相对路径，直接使用
                file = new File(filename);
            } else {
                // 相对路径，保存到TextFile目录
                file = new File("WorkSpace/TextFile", filename);
                filename = file.getPath(); // 更新为完整路径
            }
            
            // 创建新的编辑器
            TextEditor editor = new TextEditor(filename);
            
            // 如果需要，添加# log标记并启用日志
            if (withLog) {
                editor.append("# log");
                editor.append(""); // 添加空行
                editor.setLoggingEnabled(true); // 直接启用日志功能
            }
            
            // 添加到工作区
            workspace.getEditors().put(filename, editor);
            workspace.setActiveEditor(editor);
            
            System.out.println("已创建新缓冲区: " + filename);
            if (withLog) {
                System.out.println("已启用日志功能");
            }
        } catch (Exception e) {
            System.out.println("创建缓冲区失败: " + e.getMessage());
        }
    }
    
    /**
     * 处理edit命令 - 切换活动文件
     */
    private static void handleEdit(String argsStr) {
        if (argsStr.isEmpty()) {
            System.out.println("用法: edit <file>");
            return;
        }
        
        TextEditor targetEditor = null;
        String filename = argsStr.trim();
        
        // 检查是否直接匹配完整路径
        if (workspace.getEditors().containsKey(filename)) {
            targetEditor = workspace.getEditors().get(filename);
        } else {
            // 检查是否匹配简单文件名
            File simpleFile = new File(filename);
            String simpleFilename = simpleFile.getName();
            
            for (Map.Entry<String, TextEditor> entry : workspace.getEditors().entrySet()) {
                String fullPath = entry.getKey();
                File fullFile = new File(fullPath);
                if (fullFile.getName().equals(simpleFilename)) {
                    targetEditor = entry.getValue();
                    filename = fullPath;
                    break;
                }
            }
        }
        
        if (targetEditor != null) {
            workspace.setActiveEditor(targetEditor);
            System.out.println("已切换到文件: " + filename);
        } else {
            System.out.println("文件未打开: " + argsStr);
        }
    }
    
    /**
     * 处理editor-list命令 - 显示文件列表
     */
    private static void handleEditorList() {
        if (workspace.getEditors().isEmpty()) {
            System.out.println("没有打开的文件");
            return;
        }
        
        System.out.println("打开的文件:");
        for (Map.Entry<String, TextEditor> entry : workspace.getEditors().entrySet()) {
            String filename = entry.getKey();
            TextEditor editor = entry.getValue();
            
            // 活动文件标记
            String active = (workspace.getActiveEditor() == editor) ? "* " : "  ";
            // 修改状态标记
            String modified = editor.isModified() ? " [modified]" : "";
            
            System.out.printf("%s%s%s\n", active, filename, modified);
        }
    }
    
    /**
     * 处理dir-tree命令 - 显示目录树
     */
    private static void handleDirTree(String argsStr) {
        String path = argsStr.isEmpty() ? "WorkSpace" : argsStr;
        try {
            printDirTree(new File(path), 0);
        } catch (Exception e) {
            System.out.println("显示目录树失败: " + e.getMessage());
        }
    }
    
    /**
     * 递归打印目录树 - 修复版
     */
    private static void printDirTree(File file, int level) {
        // 基本情况：如果文件不存在，直接返回
        if (!file.exists()) {
            System.out.println("文件不存在: " + file.getPath());
            return;
        }
        
        // 打印当前文件/目录
        String prefix = level == 0 ? "" : "├── ";
        String indent = repeatString("│   ", level);
        
        System.out.println(indent + prefix + file.getName());
        
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null && files.length > 0) {
                for (int i = 0; i < files.length; i++) {
                    // 递归处理子文件/目录
                    printDirTree(files[i], level + 1);
                }
            }
        }
    }

    // 辅助方法：重复字符串
    private static String repeatString(String str, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
    
    /**
     * 更新handleSave方法以支持save all命令和简单文件名保存
     */
    private static void handleSave(String argsStr) {
        boolean success = false;
        
        if (argsStr.isEmpty()) {
            // 保存当前活动文件
            success = workspace.saveFile();
        } else if (argsStr.equals("all")) {
            // 保存所有文件
            int savedCount = 0;
            for (Map.Entry<String, TextEditor> entry : workspace.getEditors().entrySet()) {
                TextEditor temp = workspace.getActiveEditor();
                workspace.setActiveEditor(entry.getValue());
                if (workspace.saveFile()) {
                    savedCount++;
                }
                workspace.setActiveEditor(temp);
            }
            System.out.println("已保存 " + savedCount + " 个文件");
            return;
        } else {
            // 保存指定文件
            TextEditor targetEditor = null;
            String filename = argsStr;
            
            // 检查是否直接匹配完整路径
            if (workspace.getEditors().containsKey(filename)) {
                targetEditor = workspace.getEditors().get(filename);
            } else {
                // 检查是否匹配简单文件名
                File simpleFile = new File(filename);
                String simpleFilename = simpleFile.getName();
                
                for (Map.Entry<String, TextEditor> entry : workspace.getEditors().entrySet()) {
                    String fullPath = entry.getKey();
                    File fullFile = new File(fullPath);
                    if (fullFile.getName().equals(simpleFilename)) {
                        targetEditor = entry.getValue();
                        filename = fullPath;
                        break;
                    }
                }
            }
            
            if (targetEditor != null) {
                TextEditor temp = workspace.getActiveEditor();
                workspace.setActiveEditor(targetEditor);
                success = workspace.saveFile();
                workspace.setActiveEditor(temp);
            } else {
                System.out.println("文件未打开: " + argsStr);
                return;
            }
        }
        
        if (success) {
            System.out.println("文件保存成功");
        } else {
            System.out.println("文件保存失败");
        }
    }
    
    /**
     * 处理exit命令
     */
    private static boolean handleExit() {
        // 检查未保存的文件
        List<TextEditor> unsavedEditors = new ArrayList<>();
        for (TextEditor editor : workspace.getEditors().values()) {
            if (editor.isModified()) {
                unsavedEditors.add(editor);
            }
        }
        
        // 提示保存未保存的文件
        if (!unsavedEditors.isEmpty()) {
            System.out.println("有未保存的文件:");
            for (TextEditor editor : unsavedEditors) {
                System.out.println("  - " + editor.getFilename());
            }
            
            System.out.print("是否保存所有未保存的文件? (y/n): ");
            String response = scanner.nextLine().trim().toLowerCase();
            
            if (response.equals("y")) {
                // 保存所有未保存的文件
                for (TextEditor editor : unsavedEditors) {
                    TextEditor temp = workspace.getActiveEditor();
                    workspace.setActiveEditor(editor);
                    workspace.saveFile();
                    workspace.setActiveEditor(temp);
                }
                System.out.println("所有文件已保存");
            }
        }
        
        // 保存工作区状态
        workspace.saveState();
        
        // 显示退出信息
        System.out.println("====================================");
        System.out.println("= 感谢使用文本编辑器，再见！        =");
        System.out.println("====================================");
        
        return false;  // 退出循环
    }
}