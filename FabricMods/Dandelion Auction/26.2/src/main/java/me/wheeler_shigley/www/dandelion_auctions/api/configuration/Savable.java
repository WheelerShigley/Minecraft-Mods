package me.wheeler_shigley.www.dandelion_auctions.api.configuration;

public interface Savable<T> {
    T getData();
    void setData(T data);
}
