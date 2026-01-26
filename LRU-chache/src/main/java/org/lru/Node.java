package org.lru;

import lombok.Data;

@Data
public class Node<T> {
    T val;
    Node<T> prev;
    Node<T> next;
    Node(T _val){
        this.val=_val;
    }
}
