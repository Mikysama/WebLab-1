package com.kaka.command;

import com.kaka.editor.TextEditor;

/**
 * 删除命令类
 */
public class DeleteCommand implements Command {
    private TextEditor editor;
    private int line;
    private int col;
    private int len;
    private String originalLine;
    
    public DeleteCommand(TextEditor editor, int line, int col, int len) {
        this.editor = editor;
        this.line = line;
        this.col = col;
        this.len = len;
        this.originalLine = editor.getLines().get(line);
    }
    
    @Override
    public void execute() {
        String currentLine = editor.getLines().get(line);
        String newLine = currentLine.substring(0, col) + currentLine.substring(col + len);
        editor.getLines().set(line, newLine);
        editor.setModified(true);
    }
    
    @Override
    public void undo() {
        editor.getLines().set(line, originalLine);
        editor.setModified(true);
    }
}