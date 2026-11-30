package me.wheeler_shigley.www.dandelion_auctions.api;

public interface Savable<T> {
    T getData();
    void setData(T data);
}
