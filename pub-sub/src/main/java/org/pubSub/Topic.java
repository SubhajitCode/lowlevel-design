package org.pubSub;

import org.pubSub.models.Message;
import org.pubSub.observer.BasePublisher;

public class Topic extends BasePublisher {
    private String name;
    public Topic(String name){
        super();
        this.name=name;
    }
    public void publish(Message message){
        for(var observer: observers){
            observer.onMsgReceive(message);
        }
    }
    public String getName(){
        return name;
    }
}
