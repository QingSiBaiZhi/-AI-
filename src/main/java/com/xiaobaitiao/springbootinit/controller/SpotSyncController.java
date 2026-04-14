package com.xiaobaitiao.springbootinit.controller;

import com.xiaobaitiao.springbootinit.common.BaseResponse;
import com.xiaobaitiao.springbootinit.common.ResultUtils;
import com.xiaobaitiao.springbootinit.exception.BusinessException;
import com.xiaobaitiao.springbootinit.model.dto.spot.SpotSyncRequest;
import com.xiaobaitiao.springbootinit.service.AmapService;
import com.xiaobaitiao.springbootinit.service.SpotService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**

 * 景点数据同步控制器
 
 */
@RestController
@RequestMapping("/spot-sync")
@Api(tags = "景点数据同步接口")
public class SpotSyncController {

    private static final Logger log = LoggerFactory.getLogger(SpotSyncController.class);

    @Resource
    private AmapService amapService;

    @Resource
    private SpotService spotService;

    @PostMapping("/sync-by-city")
    @ApiOperation(value = "按城市同步景点数据")
    public BaseResponse<Integer> syncSpotsByCity(@RequestBody SpotSyncRequest request) {
        if (request == null || request.getCity() == null || request.getCity().trim().isEmpty()) {
            throw new BusinessException(400, "城市名称不能为空");
        }

        String city = request.getCity();
        String keyword = request.getKeyword();
        if (keyword == null || keyword.trim().isEmpty()) {
            keyword = "景点";
        }

        try {
            log.info("开始同步 {} 的 {} 数据", city, keyword);
            List<com.xiaobaitiao.springbootinit.model.entity.Spot> spots = 
                amapService.searchAttractions(city, keyword);

            if (spots != null && !spots.isEmpty()) {
                // 设置默认值
                for (com.xiaobaitiao.springbootinit.model.entity.Spot spot : spots) {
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
                
                // 批量保存
                spotService.saveBatch(spots);
                log.info("成功同步 {} 条 {} 数据", spots.size(), city);
                return ResultUtils.success(spots.size());
            } else {
                log.warn("未获取到 {} 的 {} 数据", city, keyword);
                return ResultUtils.success(0);
            }
        } catch (Exception e) {
            log.error("同步 {} 景点数据失败", city, e);
            throw new BusinessException(500, "同步景点数据失败: " + e.getMessage());
        }
    }
}