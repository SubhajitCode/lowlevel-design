package org.lru.util;

public class DoublyLinkedList<T> {
    private Integer currSize;
    private final Node<T> head;
    private Node<T> tail;
    DoublyLinkedList(Integer capacity){
        head = new Node<>(null);
        tail = new Node<>(null);
        head.next=tail;
        tail.prev=head;
        currSize=0;
    }

    private void add(Node<T> curr,Node<T> node){
        var next= curr.next;
        curr.next=node;
        node.next=next;
        node.prev=curr;
        next.prev=node;
    }

    public Node<T> addFirst(T key){
        currSize++;
        var node = new Node<T>(key);
        add(head,node);
        return node ;
    }

    public void remove(Node<T> node){
        var prev=node.prev;
        var next=node.next;
        prev.next=next;
        next.prev=prev;
        currSize --;
    }

    public void moveToFirst(Node<T> node){
        remove(node);
        addFirst(node.val);
    }

    public T removeLast(){
        var node = tail.prev;
        if(node!=head){
           remove(node);
           return node.val;
        }else
            return null;
    }

}
