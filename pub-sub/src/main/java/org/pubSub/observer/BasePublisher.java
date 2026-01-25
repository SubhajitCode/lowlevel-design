package org.pubSub.observer;

import java.util.ArrayList;
import java.util.List;

public class BasePublisher implements Publisher {
    protected List<Observer> observers;
    public BasePublisher(){
        this.observers= new ArrayList<>();
    }

    @Override
    public void subScribe(Observer observer) {
        observers.add(observer);
    }

    @Override
    public void unSubscribe(Observer observer) {
        observers.remove(observer);
    }


}
