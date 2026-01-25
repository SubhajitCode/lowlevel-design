package org.lru;

import java.util.HashMap;
import java.util.Map;

public class LRUCache<K,V> {
    private final Integer capacity;
    Map<K,Pair<V,Node<K>>> data;
    DoublyLinkedList<K> positionList;
    private  Integer currSize;

    LRUCache(Integer capacity){
        this.capacity=capacity;
        positionList= new DoublyLinkedList<>(capacity);
        this.data= new HashMap<>();
        this.currSize=0;
    }
    public  synchronized void put(K key,V val){
        if(!data.containsKey(key)){
            if(currSize+1 > capacity){
                K removedKey = positionList.removeLast();
                data.remove(removedKey);
                currSize--;
            }
            currSize++;
            var node = positionList.addFirst(key);
            data.put(key,new Pair<>(val,node));
        }else{
            var _curr = data.get(key);
            _curr.key=val;
            positionList.moveToFirst(_curr.val);
        }
    }
    public synchronized  void remove(K key){
        if(data.containsKey(key)){
            var pair = data.remove(key);
            positionList.remove(pair.val);
            currSize--;
        }
    }

    public synchronized  V get(K key){
        if(data.containsKey(key)){
            var  val= data.get(key);
            positionList.moveToFirst(val.val);
            return  val.key;
        }else
            return null;
    }

    public  Integer  getCapaCity(){
        return capacity;
    }
    public Integer getSize(){
        return currSize;
    }

}
