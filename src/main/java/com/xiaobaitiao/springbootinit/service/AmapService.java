package com.xiaobaitiao.springbootinit.service;

import com.xiaobaitiao.springbootinit.model.entity.Spot;

import java.util.List;

/**

 * 高德地图服务接口
 
 */
public interface AmapService {

    /**

     * 搜索景点（默认第 1 页，每页 20 条）
     *
     * @param city    城市
     * @param keyword 关键词
     * @return 景点列表
     
 */
    List<Spot> searchAttractions(String city, String keyword);

    /**

     * 搜索景点（支持分页）
     *
     * @param city    城市
     * @param keyword 关键词
     * @param page    页码（从 1 开始）
     * @param offset  每页条数（1~25）
     * @return 景点列表
     
 */
    List<Spot> searchAttractions(String city, String keyword, int page, int offset);
}
