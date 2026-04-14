package com.xiaobaitiao.springbootinit.model.dto.spot;

import lombok.Data;

import java.io.Serializable;

/**

 * 景点同步请求封装类
 
 */
@Data
public class SpotSyncRequest implements Serializable {

    /**

     * 城市名称
     
 */
    private String city;

    /**

     * 搜索关键词
     
 */
    private String keyword;

    private static final long serialVersionUID = 1L;
    
    // 手动添加getter和setter方法以确保兼容性
    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }
    
    public String getKeyword() {
        return keyword;
    }
    
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
}