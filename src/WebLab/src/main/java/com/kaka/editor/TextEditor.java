package com.kaka.editor;

import com.kaka.command.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * 文本编辑器类，实现基本的文本编辑功能
 */
public class TextEditor {
    private List<String> lines;  // 存储文本行
    private boolean modified;    // 文件修改状态
    private String filename;     // 文件名
    private boolean loggingEnabled; // 文件日志开关状态
    
    // 用于undo/redo的命令栈
    private Stack<Command> undoStack;
    private Stack<Command> redoStack;
    
    /**
     * 构造函数
     * @param filename 文件名
     */
    public TextEditor(String filename) {
        this.filename = filename;
        this.lines = new ArrayList<>();
        this.modified = false;
        this.loggingEnabled = false;
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
    }
    
    /**
     * 构造函数，从现有内容创建编辑器
     * @param filename 文件名
     * @param content 初始内容
     */
    public TextEditor(String filename, String content) {
        this(filename);
        if (content != null && !content.isEmpty()) {
            String[] contentLines = content.split("\\r?\\n");
            for (String line : contentLines) {
                lines.add(line);
            }
        }
        // 如果文件首行是# log，自动启用日志
        if (lines.size() > 0 && lines.get(0).trim().equals("# log")) {
            this.loggingEnabled = true;
        }
    }
    
    /**
     * 在文件末尾追加文本
     * @param text 要追加的文本
     */
    public void append(String text) {
        Command command = new AppendCommand(this, text);
        command.execute();
        undoStack.push(command);
        redoStack.clear();
    }
    
    /**
     * 在指定位置插入文本
     * @param line 行号（从1开始）
     * @param col 列号（从1开始）
     * @param text 要插入的文本
     * @throws IllegalArgumentException 如果位置无效
     */
    public void insert(int line, int col, String text) {
        if (lines.isEmpty()) {
            if (line != 1 || col != 1) {
                throw new IllegalArgumentException("空文件只能在1:1位置插入");
            }
        } else {
            if (line < 1 || line > lines.size()) {
                throw new IllegalArgumentException("行号越界");
            }
            String currentLine = lines.get(line - 1);
            if (col < 1 || col > currentLine.length() + 1) {
                throw new IllegalArgumentException("列号越界");
            }
        }
        Command command = new InsertCommand(this, line - 1, col - 1, text);
        command.execute();
        undoStack.push(command);
        redoStack.clear();
    }
    
    /**
     * 从指定位置删除指定长度的字符
     * @param line 行号（从1开始）
     * @param col 列号（从1开始）
     * @param len 要删除的字符数
     * @throws IllegalArgumentException 如果参数无效
     */
    public void delete(int line, int col, int len) {
        if (line < 1 || line > lines.size()) {
            throw new IllegalArgumentException("行号越界");
        }
        String currentLine = lines.get(line - 1);
        if (col < 1 || col > currentLine.length()) {
            throw new IllegalArgumentException("列号越界");
        }
        if (col + len - 1 > currentLine.length()) {
            throw new IllegalArgumentException("删除长度超出行尾");
        }
        Command command = new DeleteCommand(this, line - 1, col - 1, len);
        command.execute();
        undoStack.push(command);
        redoStack.clear();
    }
    
    /**
     * 替换指定位置的文本
     * @param line 行号（从1开始）
     * @param col 列号（从1开始）
     * @param len 要替换的字符数
     * @param text 新文本
     * @throws IllegalArgumentException 如果参数无效
     */
    public void replace(int line, int col, int len, String text) {
        // 先删除再插入，实现替换功能
        delete(line, col, len);
        insert(line, col, text);
    }
    
    /**
     * 显示指定行号范围的文本内容
     * @param startLine 起始行号（从1开始）
     * @param endLine 结束行号
     * @return 指定范围的文本内容
     * @throws IllegalArgumentException 如果行号范围无效
     */
    public String show(int startLine, int endLine) {
        return show(startLine, endLine, 1, Integer.MAX_VALUE);
    }
    
    /**
     * 显示指定行号和列号范围的文本内容
     * @param startLine 起始行号（从1开始）
     * @param endLine 结束行号
     * @param startCol 起始列号（从1开始）
     * @param endCol 结束列号
     * @return 指定范围的文本内容
     * @throws IllegalArgumentException 如果行号或列号范围无效
     */
    public String show(int startLine, int endLine, int startCol, int endCol) {
        if (startLine < 1 || startLine > lines.size()) {
            throw new IllegalArgumentException("无效的起始行号");
        }
        if (endLine < startLine || endLine > lines.size()) {
            endLine = lines.size();
        }
        
        if (startCol < 1) {
            throw new IllegalArgumentException("无效的起始列号");
        }
        if (endCol < startCol) {
            throw new IllegalArgumentException("结束列号必须大于等于起始列号");
        }
        
        StringBuilder sb = new StringBuilder();
        for (int i = startLine - 1; i < endLine; i++) {
            String line = lines.get(i);
            int lineLength = line.length();
            
            // 调整结束列号不超过行长度
            int actualEndCol = Math.min(endCol, lineLength);
            
            String displayText;
            if (startCol > lineLength) {
                // 如果起始列号超过行长度，显示空
                displayText = "";
            } else {
                // 截取指定列范围的文本
                displayText = line.substring(startCol - 1, actualEndCol);
            }
            
            sb.append((i + 1)).append(": ").append(displayText).append("\n");
        }
        return sb.toString();
    }
    
    /**
     * 显示所有文本内容
     * @return 所有文本内容
     */
    public String showAll() {
        if (lines.isEmpty()) {
            return "[空文件]";
        }
        return show(1, lines.size());
    }
    
    /**
     * 撤销上一个操作
     * @return 是否成功撤销
     */
    public boolean undo() {
        if (!undoStack.isEmpty()) {
            Command command = undoStack.pop();
            command.undo();
            redoStack.push(command);
            return true;
        }
        return false;
    }
    
    /**
     * 重做上一个撤销的操作
     * @return 是否成功重做
     */
    public boolean redo() {
        if (!redoStack.isEmpty()) {
            Command command = redoStack.pop();
            command.execute();
            undoStack.push(command);
            return true;
        }
        return false;
    }
    
    /**
     * 获取文件内容
     * @return 文件内容字符串
     */
    public String getContent() {
        return String.join("\n", lines);
    }
    
    /**
     * 获取文件行数
     * @return 文件行数
     */
    public int getLineCount() {
        return lines.size();
    }
    
    // getter和setter方法
    public List<String> getLines() {
        return lines;
    }
    
    public void setLines(List<String> lines) {
        this.lines = lines;
        this.modified = true;
    }
    
    public boolean isModified() {
        return modified;
    }
    
    public void setModified(boolean modified) {
        this.modified = modified;
    }
    
    public String getFilename() {
        return filename;
    }
    
    public void setFilename(String filename) {
        this.filename = filename;
    }
    
    public boolean isLoggingEnabled() {
        return loggingEnabled;
    }
    
    public void setLoggingEnabled(boolean loggingEnabled) {
        this.loggingEnabled = loggingEnabled;
    }
}