package com.xiaobaitiao.springbootinit.utils;

import com.xiaobaitiao.springbootinit.model.entity.Spot;
import com.xiaobaitiao.springbootinit.service.AmapService;
import com.xiaobaitiao.springbootinit.service.SpotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;

/**

 * 海口景点数据导入工具
 
 */
@Component
public class HaikouSpotImportUtil {

    @Autowired
    private AmapService amapService;

    @Autowired
    private SpotService spotService;

    /**

     * 导入海口景点数据
     
 */
    public void importHaikouSpots() {
        System.out.println("开始导入海口景点数据...");
        
        // 搜索海口的景点，多次调用获取更多数据
        int totalImported = 0;
        int maxPages = 25; // 每页20条，25页最多500条
        int pageSize = 20;
        
        // 多个关键词搜索，获取更全面的数据
        String[] keywords = {"景点", "公园", "海滩", "度假村", "历史古迹", "文化景点", "自然风光"};
        
        for (String keyword : keywords) {
            System.out.println("正在搜索关键词: " + keyword);
            
            for (int page = 1; page <= maxPages && totalImported < 500; page++) {
                try {
                    List<Spot> spots = amapService.searchAttractions("海口", keyword);
                    
                    if (spots != null && !spots.isEmpty()) {
                        // 设置默认值并保存到数据库
                        for (Spot spot : spots) {
                            if (spot.getSpotStatus() == null) {
                                spot.setSpotStatus(1); // 默认开放
                            }
                            if (spot.getViewNum() == null) {
                                spot.setViewNum(0);
                            }
                            if (spot.getFavourNum() == null) {
                                spot.setFavourNum(0);
                            }
                            
                            // 确保只添加500条以内
                            if (totalImported >= 500) {
                                break;
                            }
                            
                            totalImported++;
                        }
                        
                        // 批量保存
                        spotService.saveBatch(spots);
                        System.out.println("已导入 " + spots.size() + " 条数据，总计: " + totalImported);
                        
                        // 如果当前关键词搜索结果较少，可以提前进入下一个关键词
                        if (spots.size() < pageSize) {
                            break;
                        }
                    } else {
                        System.out.println("关键词 " + keyword + " 第 " + page + " 页没有更多数据");
                        break;
                    }
                    
                    // 控制请求频率
                    Thread.sleep(200);
                    
                    if (totalImported >= 500) {
                        break;
                    }
                } catch (Exception e) {
                    System.err.println("导入第 " + page + " 页数据时出错: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            
            if (totalImported >= 500) {
                break;
            }
        }
        
        System.out.println("海口景点数据导入完成，总计导入 " + totalImported + " 条数据");
    }
}