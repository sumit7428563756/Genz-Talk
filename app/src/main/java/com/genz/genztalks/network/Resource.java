package com.genz.genztalks.network;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class Resource<T> {

    public enum Status { SUCCESS, ERROR, LOADING }

    @NonNull
    public final Status status;

    @Nullable
    public final T data;

    @Nullable
    public final String message;

    public final int code;

    private Resource(@NonNull Status status, @Nullable T data, @Nullable String message,int code) {
        this.status = status;
        this.data = data;
        this.message = message;
        this.code = code;
    }

    public static <T> Resource<T> success(@NonNull T data) {
        return new Resource<>(Status.SUCCESS, data, null,200);
    }

    public static <T> Resource<T> error(
            String msg,
            int code,
            @Nullable T data
    ) {
        return new Resource<>(Status.ERROR, data, msg, code);
    }

    public static <T> Resource<T> loading(@Nullable T data) {
        return new Resource<>(Status.LOADING, data, null,0);
    }
}
