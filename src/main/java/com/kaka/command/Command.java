package com.kaka.command;

/**
 * 命令接口，用于实现命令模式
 */
public interface Command {
    void execute();
    void undo();
}