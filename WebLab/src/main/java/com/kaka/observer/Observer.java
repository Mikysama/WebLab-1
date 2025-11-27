package com.kaka.observer;

/**
 * 观察者接口，用于观察者模式
 */
public interface Observer {
    void update(String command,String filename);
}