package org.pubSub.models;

import java.time.LocalDateTime;

public record Message(String message, LocalDateTime timeStamp) {
}
