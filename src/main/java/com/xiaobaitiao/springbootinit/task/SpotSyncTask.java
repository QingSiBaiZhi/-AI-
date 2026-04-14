package com.xiaobaitiao.springbootinit.task;

import com.xiaobaitiao.springbootinit.model.entity.Spot;
import com.xiaobaitiao.springbootinit.service.AmapService;
import com.xiaobaitiao.springbootinit.service.SpotService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**

 * 景点数据同步定时任务
 
 */
@Component
public class SpotSyncTask {

    private static final Logger log = LoggerFactory.getLogger(SpotSyncTask.class);

    @Autowired
    private AmapService amapService;

    @Autowired
    private SpotService spotService;

    /**

     * 每天凌晨2点同步主要城市的景点数据
     * 注意：实际部署时可能需要考虑API调用频率限制
     
 */
    @Scheduled(cron = "0 0 2 * * ?")
    public void syncSpots() {
        log.info("开始同步景点数据...");

        // 主要城市列表
        List<String> cities = Arrays.asList(
            "北京", "上海", "广州", "深圳", "杭州", "成都", 
            "西安", "南京", "武汉", "重庆", "青岛", "大连",
            "厦门", "苏州", "宁波", "无锡", "长沙", "哈尔滨",
            "沈阳", "济南", "长春", "太原", "西安", "合肥",
            "海口", "三亚", "昆明", "大理", "丽江", "桂林", 
            "张家界", "九寨沟", "黄山", "泰山", "华山"
        );

        int totalSynced = 0;

        for (String city : cities) {
            log.info("正在同步 {} 的景点数据...", city);

            try {
                List<Spot> spots = amapService.searchAttractions(city, "景点");
                
                if (spots != null && !spots.isEmpty()) {
                    // 批量保存或更新景点数据
                    for (Spot spot : spots) {
                        // 设置默认值
                        if (spot.getSpotStatus() == null) {
                            spot.setSpotStatus(1); // 默认开放
                        }
                        if (spot.getViewNum() == null) {
                            spot.setViewNum(0);
                        }
                        if (spot.getFavourNum() == null) {
                            spot.setFavourNum(0);
                        }
                    }
                    
                    // 保存到数据库（这里可以根据需求决定是新增还是更新）
                    // 注意：实际实现时可能需要检查重复数据
                    spotService.saveBatch(spots); // 批量保存景点数据
                    int savedCount = spots.size();
                    totalSynced += savedCount;
                    
                    log.info("{} 景点数据同步完成，共获取 {} 条数据", city, savedCount);
                } else {
                    log.warn("{} 未获取到景点数据", city);
                }
            } catch (Exception e) {
                log.error("同步 {} 景点数据时发生异常: {}", city, e.getMessage(), e);
            }

            // 避免API调用过于频繁，暂停一段时间
            try {
                Thread.sleep(200); // 暂停200毫秒
            } catch (InterruptedException ie) {
                log.warn("线程被中断");
                Thread.currentThread().interrupt();
                break;
            }
        }

        log.info("景点数据同步任务完成，总计同步 {} 条数据", totalSynced);
    }
}