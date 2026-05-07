package com.example.iotlab4.network;

public interface ApiCallback<T> {
    void onSuccess(T data);
    void onError(String message);
}
