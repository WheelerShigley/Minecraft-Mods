package www.wheelershigley.me.commannequins.data;

public interface Savable<T> {
    T getData();
    void setData(T data);
}
