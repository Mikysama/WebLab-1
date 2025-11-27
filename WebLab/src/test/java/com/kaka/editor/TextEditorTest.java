package com.kaka.editor;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class TextEditorTest {
    private TextEditor editor;
    
    @Before
    public void setUp() {
        editor = new TextEditor("test.txt");
    }
    
    @Test
    public void testAppend() {
        editor.append("Hello World");
        assertEquals(1, editor.getLineCount());
        assertEquals("Hello World", editor.getLines().get(0));
        assertTrue(editor.isModified());
    }
    
    @Test
    public void testInsert() {
        // 更简单的插入测试：在一行中间插入文本
        editor.append("Hello world");
        editor.insert(1, 6, " beautiful");
        
        assertEquals(1, editor.getLineCount());
        assertEquals("Hello beautiful world", editor.getLines().get(0));
    }
    
    @Test
    public void testDelete() {
        editor.append("Line 1");
        editor.append("Line 2");
        editor.append("Line 3");
        
        // 删除第2行的所有内容
        editor.delete(2, 1, 6); // "Line 2"有6个字符
        
        // 检查第2行是否为空
        assertEquals(3, editor.getLineCount());
        assertEquals("", editor.getLines().get(1));
    }
    
    @Test
    public void testReplace() {
        editor.append("Original line");
        
        // 先获取实际行长度，然后进行替换
        int lineLength = editor.getLines().get(0).length();
        editor.replace(1, 1, lineLength, "Replaced line");
        
        assertEquals("Replaced line", editor.getLines().get(0));
    }
    
    @Test
    public void testUndoRedo() {
        editor.append("Line 1");
        editor.append("Line 2");
        
        // 测试撤销
        assertTrue(editor.undo());
        assertEquals(1, editor.getLineCount());
        
        // 测试重做
        assertTrue(editor.redo());
        assertEquals(2, editor.getLineCount());
    }
    
    @Test
    public void testGetContent() {
        editor.append("Line 1");
        editor.append("Line 2");
        assertEquals("Line 1\nLine 2", editor.getContent());
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testInsertInvalidLineNumber() {
        editor.insert(10, 1, "Invalid line");
    }
}