package com.xiaobaitiao.springbootinit.utils;

import com.xiaobaitiao.springbootinit.config.AmapConfig;
import com.xiaobaitiao.springbootinit.model.entity.Spot;
import com.xiaobaitiao.springbootinit.service.AmapService;
import com.xiaobaitiao.springbootinit.service.SpotService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 高德地图景点数据导入工具类
 * 支持从高德地图批量导入任意城市的景区数据
 */
@Component
public class AmapSpotImportUtil {

    private static final Logger log = LoggerFactory.getLogger(AmapSpotImportUtil.class);

    @Autowired
    private AmapService amapService;

    @Autowired
    private SpotService spotService;

    @Autowired
    private AmapConfig amapConfig;

    /**
     * 导入指定城市的景点数据
     * 
     * @param city 城市名称
     * @param maxCount 最大导入数量（默认最多 500 条）
     * @return 导入的景点数量
     */
    public int importSpotsByCity(String city, int maxCount) {
        if (city == null || city.trim().isEmpty()) {
            log.error("城市名称不能为空");
            return 0;
        }

        log.info("开始导入 {} 城市景点数据，最多导入 {} 条...", city, maxCount);
        
        int totalImported = 0;
        int maxPages = maxCount / 20 + 1; // 每页 20 条
        
        // 多个关键词搜索，获取更全面的数据
        String[] keywords = {"景点", "公园", "海滩", "度假村", "历史古迹", "文化景点", "自然风光", "风景区", "旅游区"};
        
        for (String keyword : keywords) {
            if (totalImported >= maxCount) {
                break;
            }
            
            log.info("正在搜索关键词：{} ({})", keyword, city);
            
            for (int page = 1; page <= maxPages && totalImported < maxCount; page++) {
                try {
                    List<Spot> spots = amapService.searchAttractions(city, keyword);
                    
                    if (spots != null && !spots.isEmpty()) {
                        log.info("关键词 {} 第 {} 页获取到 {} 条数据", keyword, page, spots.size());
                        
                        int savedCount = saveSpotsToDatabase(spots, city);
                        totalImported += savedCount;
                        
                        log.info("成功保存 {} 条数据，总计：{}", savedCount, totalImported);
                        
                        // 如果当前页面没有返回满 20 条数据，说明该关键词已无更多数据
                        if (spots.size() < 20) {
                            log.info("关键词 {} 在第 {} 页数据不足 20 条，停止搜索", keyword, page);
                            break;
                        }
                    } else {
                        log.info("关键词 {} 第 {} 页没有数据", keyword, page);
                        break;
                    }
                    
                    // 控制请求频率，避免触发 API 限流
                    Thread.sleep(300);
                    
                } catch (Exception e) {
                    log.error("导入第 {} 页数据时出错：{}", page, e.getMessage(), e);
                    // 继续处理下一页
                }
            }
        }
        
        log.info("{} 城市景点数据导入完成，总计导入 {} 条数据", city, totalImported);
        return totalImported;
    }

    /**
     * 导入指定城市的特定类型景点
     * 
     * @param city 城市名称
     * @param keyword 搜索关键词
     * @param maxCount 最大导入数量
     * @return 导入的景点数量
     */
    public int importSpotsByKeyword(String city, String keyword, int maxCount) {
        if (city == null || city.trim().isEmpty()) {
            log.error("城市名称不能为空");
            return 0;
        }
        
        if (keyword == null || keyword.trim().isEmpty()) {
            keyword = "景点";
        }

        log.info("开始导入 {} 城市 [{}] 景点数据，最多导入 {} 条...", city, keyword, maxCount);
        
        int totalImported = 0;
        int maxPages = maxCount / 20 + 1;
        
        for (int page = 1; page <= maxPages && totalImported < maxCount; page++) {
            try {
                List<Spot> spots = amapService.searchAttractions(city, keyword);
                
                if (spots != null && !spots.isEmpty()) {
                    log.info("第 {} 页获取到 {} 条数据", page, spots.size());
                    
                    int savedCount = saveSpotsToDatabase(spots, city);
                    totalImported += savedCount;
                    
                    log.info("成功保存 {} 条数据，总计：{}", savedCount, totalImported);
                    
                    if (spots.size() < 20) {
                        break;
                    }
                } else {
                    break;
                }
                
                Thread.sleep(300);
                
            } catch (Exception e) {
                log.error("导入第 {} 页数据时出错：{}", page, e.getMessage(), e);
            }
        }
        
        log.info("导入完成，总计导入 {} 条数据", totalImported);
        return totalImported;
    }

    /**
     * 保存景点列表到数据库
     * 
     * @param spots 景点列表
     * @param city 城市名称
     * @return 成功保存的数量
     */
    private int saveSpotsToDatabase(List<Spot> spots, String city) {
        int savedCount = 0;
        
        for (Spot spot : spots) {
            try {
                // 创建新的景点对象，只设置数据库字段
                Spot saveSpot = new Spot();
                saveSpot.setSpotName(spot.getSpotName());
                saveSpot.setSpotLocation(spot.getSpotLocation());
                saveSpot.setSpotDescription(spot.getSpotDescription());
                saveSpot.setSpotTags(spot.getSpotTags());
                
                // 设置默认头像图片
                if (spot.getLongitude() != null && spot.getLatitude() != null) {
                    saveSpot.setSpotAvatar("https://restapi.amap.com/v3/place/photo?markers=" + 
                        spot.getLongitude() + "," + spot.getLatitude() + "&key=" + amapConfig.getKey());
                } else {
                    saveSpot.setSpotAvatar("");
                }
                
                // 设置默认值
                saveSpot.setSpotStatus(1); // 默认开放
                saveSpot.setViewNum(0);
                saveSpot.setFavourNum(0);
                saveSpot.setAdminId(1L); // 设置默认管理员 ID
                
                spotService.save(saveSpot);
                savedCount++;
                
            } catch (Exception e) {
                log.error("保存景点失败：{}, 错误：{}", spot.getSpotName(), e.getMessage());
                // 跳过有问题的记录，继续处理下一条
            }
        }
        
        return savedCount;
    }

    // 为外部调用提供 setter 方法
    public void setAmapService(AmapService amapService) {
        this.amapService = amapService;
    }

    public void setSpotService(SpotService spotService) {
        this.spotService = spotService;
    }
}
