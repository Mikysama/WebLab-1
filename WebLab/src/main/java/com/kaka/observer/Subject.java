package com.kaka.observer;

/**
 * 主题接口，用于观察者模式
 */
public interface Subject {
    void registerObserver(Observer observer);
    void removeObserver(Observer observer);
    void notifyObservers(String command,String filename);
}