package org.lru.util;

import lombok.Data;

public class Node<T> {
    public T val;
    public Node<T> prev;
    public Node<T> next;
    
    public Node(T _val){
        this.val=_val;
    }
}
