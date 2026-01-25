package org.pubSub.observer;

import org.pubSub.models.Message;

public interface Observer {
    void onMsgReceive(Message message);
}
