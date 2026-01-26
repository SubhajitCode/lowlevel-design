package org.lru;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) {
        try (ExecutorService executorService = Executors.newFixedThreadPool(5)) {
            LRUCache<String,String> cache=new LRUCache<>(4);
            for (int i = 0; i < 5; i++) {
                int finalI = i;
                executorService.submit(()->{
                    for (int j=0;j<5;j++){
                        cache.put("Thread:"+ finalI,"value"+ finalI+j);
                        System.out.println(cache.get("Thread:"+(finalI-1)));
                    }

                });
            }
            executorService.shutdown();
            executorService.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }
}