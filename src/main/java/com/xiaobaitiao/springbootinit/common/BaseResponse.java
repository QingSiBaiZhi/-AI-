package com.xiaobaitiao.springbootinit.common;

import java.io.Serializable;
import java.util.HashMap;

/**
 * 通用返回类
 *
 * @param <T>
 * @author 程序员小白条
 * @from <a href="https://luoye6.github.io/"> 个人博客
 */
public class BaseResponse<T> implements Serializable {

    private int code;

    private T data;

    private String message;

    private HashMap<String,Object> hashMap = new HashMap<>();
    public BaseResponse(int code, T data, String message) {
        this.code = code;
        this.data = data;
        this.message = message;
    }

    public BaseResponse(int code, T data) {
        this(code, data, "");
    }

    public BaseResponse(ErrorCode errorCode) {
        this(errorCode.getCode(), null, errorCode.getMessage());
    }

    public BaseResponse(int code, T data, String message,HashMap<String,Object> hashMap) {
        this.code = code;
        this.data = data;
        this.message = message;
        this.hashMap = hashMap;
    }

    // Getter and Setter methods
    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public HashMap<String, Object> getHashMap() {
        return hashMap;
    }

    public void setHashMap(HashMap<String, Object> hashMap) {
        this.hashMap = hashMap;
    }
}