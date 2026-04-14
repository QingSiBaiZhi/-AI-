package com.xiaobaitiao.springbootinit.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**

 * 高德地图配置类
 
 */
@Component
@ConfigurationProperties(prefix = "amap")
public class AmapConfig {
    private String key;
    
    public String getKey() {
        return key;
    }
    
    public void setKey(String key) {
        this.key = key;
    }
}