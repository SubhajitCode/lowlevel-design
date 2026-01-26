package org.hotelMgmt.observer;

import java.util.ArrayList;
import java.util.List;

public class RoomObservable {
    private List<RoomObserver> observers = new ArrayList<>();

    public void addObserver(RoomObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(RoomObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(String roomNumber, String status) {
        for (RoomObserver observer : observers) {
            observer.update(roomNumber, status);
        }
    }
}