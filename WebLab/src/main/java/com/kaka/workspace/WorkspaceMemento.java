package com.kaka.workspace;

import com.kaka.editor.TextEditor;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * 工作区备忘录类，用于状态的持久化和恢复
 */
public class WorkspaceMemento implements Serializable {
    private Map<String, EditorState> editorStates;
    private String activeEditorFilename;
    
    /**
     * 构造函数，从工作区创建备忘录
     * @param workspace 工作区实例
     */
    public WorkspaceMemento(Workspace workspace) {
        this.editorStates = new HashMap<>();
        
        // 保存编辑器状态
        for (Map.Entry<String, TextEditor> entry : workspace.getEditors().entrySet()) {
            TextEditor editor = entry.getValue();
            String filename = editor.getFilename();
            boolean modified = editor.isModified();
            editorStates.put(filename, new EditorState(filename, modified));
        }
        
        // 保存当前活动编辑器
        if (workspace.getActiveEditor() != null) {
            this.activeEditorFilename = workspace.getActiveEditor().getFilename();
        } else {
            this.activeEditorFilename = null;
        }
    }
    
    /**
     * 从备忘录恢复工作区状态
     * @param workspace 工作区实例
     */
    public void restore(Workspace workspace) {
        // 日志状态由每个编辑器独立管理，不需要全局恢复
        
        // 恢复编辑器
        for (Map.Entry<String, EditorState> entry : this.editorStates.entrySet()) {
            EditorState state = entry.getValue();
            workspace.loadFile(state.getFilename());
            
            // 恢复修改状态
            TextEditor editor = workspace.getEditors().get(state.getFilename());
            if (editor != null) {
                editor.setModified(state.isModified());
            }
        }
        
        // 恢复当前活动编辑器
        if (this.activeEditorFilename != null && workspace.getEditors().containsKey(this.activeEditorFilename)) {
            workspace.switchFile(this.activeEditorFilename);
        }
    }
    
    /**
     * 编辑器状态内部类，用于保存编辑器的关键状态
     */
    private static class EditorState implements Serializable {
        private String filename;
        private boolean modified;
        
        public EditorState(String filename, boolean modified) {
            this.filename = filename;
            this.modified = modified;
        }
        
        public String getFilename() {
            return filename;
        }
        
        public boolean isModified() {
            return modified;
        }
    }
}