package org.pubSub.service;

import org.pubSub.Topic;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TopicService {
    static Map<String,Topic> registry;

    public static synchronized Topic createTopic(String name){
        if(registry==null)
            registry= new ConcurrentHashMap<>();
        var topic=  new Topic(name);
        registry.put(name,topic);
        return topic;
    }

    public Topic getTopicByName(String name){
        return registry.getOrDefault(name,null);
    }
}
