package com.kaka.command;

import com.kaka.editor.TextEditor;

/**
 * 插入命令类
 */
public class InsertCommand implements Command {
    private TextEditor editor;
    private int line;
    private int col;
    private String text;
    private String insertedLine;
    private boolean isMultiLine;
    
    public InsertCommand(TextEditor editor, int line, int col, String text) {
        this.editor = editor;
        this.line = line;
        this.col = col;
        this.text = text;
    }
    
    @Override
    public void execute() {
        if (text.contains("\n")) {
            // 处理多行插入
            isMultiLine = true;
            String[] lines = text.split("\\n");
            
            if (editor.getLines().isEmpty()) {
                // 空文件插入多行
                for (String newLine : lines) {
                    editor.getLines().add(newLine);
                }
            } else {
                // 非空文件插入多行
                String currentLine = editor.getLines().get(line);
                insertedLine = currentLine;
                
                // 处理第一行
                String firstPart = currentLine.substring(0, col);
                String lastPart = currentLine.substring(col);
                editor.getLines().set(line, firstPart + lines[0]);
                
                // 处理中间行
                for (int i = 1; i < lines.length - 1; i++) {
                    editor.getLines().add(line + i, lines[i]);
                }
                
                // 处理最后一行
                if (lines.length > 1) {
                    editor.getLines().add(line + lines.length - 1, lines[lines.length - 1] + lastPart);
                }
            }
        } else {
            // 处理单行插入
            isMultiLine = false;
            if (editor.getLines().isEmpty()) {
                // 空文件插入单行
                editor.getLines().add(text);
            } else {
                // 非空文件插入单行
                String currentLine = editor.getLines().get(line);
                insertedLine = currentLine;
                String newLine = currentLine.substring(0, col) + text + currentLine.substring(col);
                editor.getLines().set(line, newLine);
            }
        }
        editor.setModified(true);
    }
    
    @Override
    public void undo() {
        if (isMultiLine) {
            // 撤销多行插入
            if (editor.getLines().size() == text.split("\\n").length) {
                // 如果插入的是整个文件的内容
                editor.getLines().clear();
            } else {
                // 如果是在现有文件中插入多行
                String[] lines = text.split("\\n");
                
                // 恢复第一行
                editor.getLines().set(line, insertedLine);
                
                // 删除插入的中间行
                for (int i = 1; i < lines.length; i++) {
                    if (line + i < editor.getLines().size()) {
                        editor.getLines().remove(line + 1);
                    }
                }
            }
        } else {
            // 撤销单行插入
            if (editor.getLines().size() == 1 && editor.getLines().get(0).equals(text)) {
                // 如果插入的是整个文件的唯一一行
                editor.getLines().clear();
            } else {
                // 如果是在现有行中插入
                editor.getLines().set(line, insertedLine);
            }
        }
        editor.setModified(true);
    }
}