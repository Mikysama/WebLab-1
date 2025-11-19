package com.kaka.workspace;

import com.kaka.editor.TextEditor;
import com.kaka.observer.Observer;
import com.kaka.observer.Subject;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/**
 * 工作区类，管理当前会话的全局状态
 */
public class Workspace implements Subject {
    private Map<String, TextEditor> editors;  // 已打开的文件编辑器
    private TextEditor activeEditor;          // 当前活动编辑器
    private List<Observer> observers;         // 观察者列表
    private static final String WORKSPACE_FILE = ".workspace.state";
    private static final String TEXT_FILE_DIR = "WorkSpace/TextFile";
    
    /**
     * 构造函数
     */
    public Workspace() {
        this.editors = new HashMap<>();
        this.activeEditor = null;
        this.observers = new ArrayList<>();
    }
    
    /**
     * 加载文件到工作区
     * @param filename 文件名
     * @return 是否成功加载
     */
    public boolean loadFile(String filename) {
        try {
            // 确保文件路径正确
            File file;
            if (filename.startsWith("/") || filename.contains(":")) {
                // 绝对路径，直接使用
                file = new File(filename);
            } else if (filename.startsWith(TEXT_FILE_DIR)) {
                // 已经是完整的相对路径，直接使用
                file = new File(filename);
            } else {
                // 相对路径，保存到TextFile目录
                file = new File(TEXT_FILE_DIR, filename);
                filename = file.getPath(); // 更新为完整路径
            }
            
            // 确保目录存在
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }
            
            if (!file.exists()) {
                // 文件不存在，创建新文件
                TextEditor editor = new TextEditor(filename);
                editors.put(filename, editor);
                activeEditor = editor;
                notifyObservers("load" , filename);
                return true;
            }
            
            // 读取文件内容
            StringBuilder content = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    content.append(line).append("\n");
                }
            }
            
            // 日志状态由TextEditor构造函数自动管理
            
            // 创建编辑器并添加到工作区
            TextEditor editor = new TextEditor(filename, content.toString());
            editors.put(filename, editor);
            activeEditor = editor;
            
            notifyObservers("load",filename);
            return true;
        } catch (IOException e) {
            System.err.println("加载文件失败: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 保存当前活动文件
     * @return 是否成功保存
     */
    public boolean saveFile() {
        if (activeEditor == null) {
            System.err.println("没有活动文件可保存");
            return false;
        }
        
        return saveFileAs(activeEditor.getFilename());
    }
    
    /**
     * 另存为文件
     * @param filename 新文件名
     * @return 是否成功保存
     */
    public boolean saveFileAs(String filename) {
        if (activeEditor == null) {
            System.err.println("没有活动文件可保存");
            return false;
        }
        
        try {
            // 确保文件路径正确
            File file;
            if (filename.startsWith("/") || filename.contains(":")) {
                // 绝对路径，直接使用
                file = new File(filename);
            } else if (filename.startsWith(TEXT_FILE_DIR)) {
                // 已经是完整的相对路径，直接使用
                file = new File(filename);
            } else {
                // 相对路径，保存到TextFile目录
                file = new File(TEXT_FILE_DIR, filename);
                filename = file.getPath(); // 更新为完整路径
            }
            
            // 确保目录存在
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }
            
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write(activeEditor.getContent());
            }
            
            // 更新编辑器的文件名和修改状态
            String oldFilename = activeEditor.getFilename();
            activeEditor.setFilename(filename);
            activeEditor.setModified(false);
            
            // 更新编辑器映射
            editors.remove(oldFilename);
            editors.put(filename, activeEditor);
            
            notifyObservers("save",filename);
            return true;
        } catch (IOException e) {
            System.err.println("保存文件失败: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 关闭当前活动文件
     * @return 是否成功关闭
     */
    public boolean closeFile() {
        if (activeEditor == null) {
            System.err.println("没有活动文件可关闭");
            return false;
        }
        
        String filename = activeEditor.getFilename();
        return closeFile(filename);
    }
    
    /**
     * 关闭指定文件
     * @param filename 文件名
     * @return 是否成功关闭
     */
    public boolean closeFile(String filename) {
        if (!editors.containsKey(filename)) {
            System.err.println("文件未打开: " + filename);
            return false;
        }
        
        // 先通知观察者，再移除编辑器，确保日志记录正确的文件名
        notifyObservers("close" , filename);
        
        // 如果是当前活动文件，需要选择新的活动文件
        if (activeEditor != null && activeEditor.getFilename().equals(filename)) {
            editors.remove(filename);
            activeEditor = editors.isEmpty() ? null : editors.values().iterator().next();
        } else {
            editors.remove(filename);
        }
        
        return true;
    }
    
    /**
     * 切换到指定文件
     * @param filename 文件名
     * @return 是否成功切换
     */
    public boolean switchFile(String filename) {
        if (!editors.containsKey(filename)) {
            System.err.println("文件未打开: " + filename);
            return false;
        }
        
        activeEditor = editors.get(filename);
        notifyObservers("switch" , filename);
        return true;
    }
    
    /**
     * 列出所有打开的文件
     * @return 打开的文件列表
     */
    public List<String> listFiles() {
        return new ArrayList<>(editors.keySet());
    }
    
    /**
     * 保存工作区状态
     * @return 是否成功保存
     */
    public boolean saveState() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(WORKSPACE_FILE))) {
            WorkspaceMemento memento = new WorkspaceMemento(this);
            oos.writeObject(memento);
            return true;
        } catch (IOException e) {
            System.err.println("保存工作区状态失败: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 恢复工作区状态
     * @return 是否成功恢复
     */
    public boolean restoreState() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(WORKSPACE_FILE))) {
            WorkspaceMemento memento = (WorkspaceMemento) ois.readObject();
            memento.restore(this);
            return true;
        } catch (FileNotFoundException e) {
            // 工作区文件不存在，正常启动
            return true;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("恢复工作区状态失败: " + e.getMessage());
            return false;
        }
    }
    
    // 观察者模式实现
    @Override
    public void registerObserver(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }
    
    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }
    
    @Override
    public void notifyObservers(String event,String filename) {
        for (Observer observer : observers) {
            observer.update(event,filename);
        }
    }
    
    // getter和setter方法
    public Map<String, TextEditor> getEditors() {
        return editors;
    }
    
    public void setEditors(Map<String, TextEditor> editors) {
        this.editors = editors;
    }
    
    public TextEditor getActiveEditor() {
        return activeEditor;
    }
    
    public void setActiveEditor(TextEditor activeEditor) {
        this.activeEditor = activeEditor;
    }
    

}