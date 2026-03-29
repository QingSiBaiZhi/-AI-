package com.xiaobaitiao.springbootinit.service;

import com.xiaobaitiao.springbootinit.model.entity.Spot;
import java.util.List;

/**
 * 高德地图服务接口
 */
public interface AmapService {
    /**
     * 搜索景点
     *
     * @param city 城市
     * @param keyword 关键词
     * @return 景点列表
     */
    List<Spot> searchAttractions(String city, String keyword);
}