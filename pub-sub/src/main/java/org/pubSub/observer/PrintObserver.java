package org.pubSub.observer;

import org.pubSub.models.Message;

public class PrintObserver implements Observer{

    @Override
    public void onMsgReceive(Message message) {
        System.out.printf("%s: %s %n",message.timeStamp(),message.message());
    }
}
