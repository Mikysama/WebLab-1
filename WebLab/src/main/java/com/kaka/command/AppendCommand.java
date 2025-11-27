package com.kaka.command;

import com.kaka.editor.TextEditor;

/**
 * 追加命令类
 */
public class AppendCommand implements Command {
    private TextEditor editor;
    private String text;
    
    public AppendCommand(TextEditor editor, String text) {
        this.editor = editor;
        this.text = text;
    }
    
    @Override
    public void execute() {
        editor.getLines().add(text);
        editor.setModified(true);
    }
    
    @Override
    public void undo() {
        if (!editor.getLines().isEmpty()) {
            editor.getLines().remove(editor.getLines().size() - 1);
            editor.setModified(true);
        }
    }
}