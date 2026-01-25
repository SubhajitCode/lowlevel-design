package org.pubSub.observer;

public interface Publisher {
    void subScribe(Observer observer);
    void unSubscribe(Observer observer);
}
