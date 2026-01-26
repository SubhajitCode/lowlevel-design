package org.pubSub;

import org.pubSub.models.Message;
import org.pubSub.observer.Observer;
import org.pubSub.observer.PrintObserver;
import org.pubSub.service.TopicService;

import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {

        var topic = TopicService.createTopic("Gosssip");
        Observer observer = new PrintObserver();
        topic.subScribe(observer);

        topic.publish(new Message("Hello World", LocalDateTime.now()));
        topic.publish(new Message("How are you",LocalDateTime.now()));

    }
}