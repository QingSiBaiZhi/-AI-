package com.xiaobaitiao.springbootinit.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaobaitiao.springbootinit.annotation.AuthCheck;
import com.xiaobaitiao.springbootinit.common.BaseResponse;
import com.xiaobaitiao.springbootinit.common.ResultUtils;
import com.xiaobaitiao.springbootinit.constant.UserConstant;
import com.xiaobaitiao.springbootinit.exception.BusinessException;
import com.xiaobaitiao.springbootinit.model.dto.spot.SpotQueryRequest;
import com.xiaobaitiao.springbootinit.model.entity.Spot;
import com.xiaobaitiao.springbootinit.service.AmapService;
import com.xiaobaitiao.springbootinit.utils.AmapSpotImportUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 高德地图代理控制器
 */
@RestController
@RequestMapping("/amap")
@Api(tags = "高德地图接口")
public class AmapController {

    private static final Logger log = LoggerFactory.getLogger(AmapController.class);

    @Resource
    private AmapService amapService;

    @Resource
    private AmapSpotImportUtil amapSpotImportUtil;

    @GetMapping("/search-spots")
    @ApiOperation(value = "搜索景点")
    public BaseResponse<List<Spot>> searchSpots(SpotQueryRequest spotQueryRequest) {
        if (spotQueryRequest == null) {
            throw new BusinessException(400, "请求参数为空");
        }

        String city = spotQueryRequest.getCity();
        String keyword = spotQueryRequest.getKeyword();

        if (city == null || city.trim().isEmpty()) {
            city = "北京"; // 默认城市
        }
        if (keyword == null || keyword.trim().isEmpty()) {
            keyword = "景点"; // 默认关键词
        }

        try {
            List<Spot> spots = amapService.searchAttractions(city, keyword);
            return ResultUtils.success(spots);
        } catch (Exception e) {
            log.error("搜索景点失败", e);
            throw new BusinessException(500, "搜索景点失败");
        }
    }

    @PostMapping("/import-spots")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @ApiOperation(value = "导入城市景点数据")
    public BaseResponse<Map<String, Object>> importSpots(@RequestBody SpotQueryRequest spotQueryRequest) {
        if (spotQueryRequest == null) {
            throw new BusinessException(400, "请求参数为空");
        }

        String city = spotQueryRequest.getCity();
        Integer maxCount = spotQueryRequest.getMaxCount();

        if (city == null || city.trim().isEmpty()) {
            throw new BusinessException(400, "城市名称不能为空");
        }

        if (maxCount == null || maxCount <= 0) {
            maxCount = 100; // 默认导入 100 条
        }

        // 限制最大导入数量
        if (maxCount > 500) {
            maxCount = 500;
        }

        try {
            log.info("开始导入 {} 城市景点数据，最多 {} 条", city, maxCount);
            int importedCount = amapSpotImportUtil.importSpotsByCity(city, maxCount);
            
            Map<String, Object> result = new HashMap<>();
            result.put("importedCount", importedCount);
            result.put("city", city);
            result.put("maxCount", maxCount);
            
            return ResultUtils.success(result);
        } catch (Exception e) {
            log.error("导入景点数据失败", e);
            throw new BusinessException(500, "导入景点数据失败：" + e.getMessage());
        }
    }

    @PostMapping("/import-spots-by-keyword")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @ApiOperation(value = "根据关键词导入城市景点数据")
    public BaseResponse<Map<String, Object>> importSpotsByKeyword(@RequestBody SpotQueryRequest spotQueryRequest) {
        if (spotQueryRequest == null) {
            throw new BusinessException(400, "请求参数为空");
        }

        String city = spotQueryRequest.getCity();
        String keyword = spotQueryRequest.getKeyword();
        Integer maxCount = spotQueryRequest.getMaxCount();

        if (city == null || city.trim().isEmpty()) {
            throw new BusinessException(400, "城市名称不能为空");
        }

        if (maxCount == null || maxCount <= 0) {
            maxCount = 100;
        }

        if (maxCount > 500) {
            maxCount = 500;
        }

        try {
            log.info("开始导入 {} 城市 [{}] 景点数据，最多 {} 条", city, keyword, maxCount);
            int importedCount = amapSpotImportUtil.importSpotsByKeyword(city, keyword, maxCount);
            
            Map<String, Object> result = new HashMap<>();
            result.put("importedCount", importedCount);
            result.put("city", city);
            result.put("keyword", keyword);
            result.put("maxCount", maxCount);
            
            return ResultUtils.success(result);
        } catch (Exception e) {
            log.error("导入景点数据失败", e);
            throw new BusinessException(500, "导入景点数据失败：" + e.getMessage());
        }
    }
}