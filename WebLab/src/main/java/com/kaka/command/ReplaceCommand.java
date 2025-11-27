package com.kaka.command;

import com.kaka.editor.TextEditor;

/**
 * 替换命令类
 */
public class ReplaceCommand implements Command {
    private TextEditor editor;
    private int lineNumber;
    private String oldText;
    private String newText;
    
    public ReplaceCommand(TextEditor editor, int lineNumber, String newText) {
        this.editor = editor;
        this.lineNumber = lineNumber;
        this.oldText = editor.getLines().get(lineNumber);
        this.newText = newText;
    }
    
    @Override
    public void execute() {
        editor.getLines().set(lineNumber, newText);
        editor.setModified(true);
    }
    
    @Override
    public void undo() {
        editor.getLines().set(lineNumber, oldText);
        editor.setModified(true);
    }
}