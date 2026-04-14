package com.xiaobaitiao.springbootinit.controller;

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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**

 * 高德地图接口
 
 */
@RestController
@RequestMapping("/amap")
@Api(tags = "高德地图接口")
public class AmapController {

    private static final Logger log = LoggerFactory.getLogger(AmapController.class);
    private static final int MAX_IMPORT_COUNT = 500;
    private static final int DEFAULT_PAGE_SIZE = 25;

    @Resource
    private AmapService amapService;

    @Resource
    private AmapSpotImportUtil amapSpotImportUtil;

    @GetMapping("/search-spots")
    @ApiOperation(value = "搜索景点")
    public BaseResponse<List<Spot>> searchSpots(SpotQueryRequest spotQueryRequest) {
        if (spotQueryRequest == null) {
            throw new BusinessException(400, "请求参数不能为空");
        }

        String city = trimOrDefault(spotQueryRequest.getCity(), "北京");
        String keyword = trimOrDefault(spotQueryRequest.getKeyword(), "景点");
        int maxCount = normalizeMaxCount(spotQueryRequest.getMaxCount(), 100);

        try {
            int maxPages = Math.max(1, (maxCount + DEFAULT_PAGE_SIZE - 1) / DEFAULT_PAGE_SIZE);
            Map<String, Spot> dedupMap = new LinkedHashMap<>();
            List<String> keywordsToSearch = buildSearchKeywords(keyword);

            for (String currentKeyword : keywordsToSearch) {
                for (int page = 1; page <= maxPages && dedupMap.size() < maxCount; page++) {
                    List<Spot> pageSpots = amapService.searchAttractions(city, currentKeyword, page, DEFAULT_PAGE_SIZE);
                    if (pageSpots == null || pageSpots.isEmpty()) {
                        break;
                    }

                    for (Spot spot : pageSpots) {
                        String key = (spot.getSpotName() == null ? "" : spot.getSpotName().trim())
                                + "||"
                                + (spot.getSpotLocation() == null ? "" : spot.getSpotLocation().trim());
                        dedupMap.putIfAbsent(key, spot);
                        if (dedupMap.size() >= maxCount) {
                            break;
                        }
                    }

                    if (pageSpots.size() < DEFAULT_PAGE_SIZE) {
                        break;
                    }
                }
                if (dedupMap.size() >= maxCount) {
                    break;
                }
            }

            return ResultUtils.success(new ArrayList<>(dedupMap.values()));
        } catch (Exception e) {
            log.error("搜索景点失败, city={}, keyword={}", city, keyword, e);
            throw new BusinessException(500, "搜索景点失败: " + e.getMessage());
        }
    }

    @PostMapping("/import-spots")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @ApiOperation(value = "导入城市景点数据")
    public BaseResponse<Map<String, Object>> importSpots(@RequestBody SpotQueryRequest spotQueryRequest) {
        if (spotQueryRequest == null) {
            throw new BusinessException(400, "请求参数不能为空");
        }

        String city = trimOrDefault(spotQueryRequest.getCity(), "");
        if (city.isEmpty()) {
            throw new BusinessException(400, "城市名称不能为空");
        }
        int maxCount = normalizeMaxCount(spotQueryRequest.getMaxCount(), 100);

        try {
            int importedCount = amapSpotImportUtil.importSpotsByCity(city, maxCount);

            Map<String, Object> result = new HashMap<>();
            result.put("importedCount", importedCount);
            result.put("city", city);
            result.put("maxCount", maxCount);
            return ResultUtils.success(result);
        } catch (Exception e) {
            log.error("导入景点数据失败, city={}", city, e);
            throw new BusinessException(500, "导入景点数据失败: " + e.getMessage());
        }
    }

    @PostMapping("/import-spots-by-keyword")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    @ApiOperation(value = "根据关键词导入城市景点数据")
    public BaseResponse<Map<String, Object>> importSpotsByKeyword(@RequestBody SpotQueryRequest spotQueryRequest) {
        if (spotQueryRequest == null) {
            throw new BusinessException(400, "请求参数不能为空");
        }

        String city = trimOrDefault(spotQueryRequest.getCity(), "");
        if (city.isEmpty()) {
            throw new BusinessException(400, "城市名称不能为空");
        }
        String keyword = trimOrDefault(spotQueryRequest.getKeyword(), "景点");
        int maxCount = normalizeMaxCount(spotQueryRequest.getMaxCount(), 100);

        try {
            int importedCount = amapSpotImportUtil.importSpotsByKeyword(city, keyword, maxCount);

            Map<String, Object> result = new HashMap<>();
            result.put("importedCount", importedCount);
            result.put("city", city);
            result.put("keyword", keyword);
            result.put("maxCount", maxCount);
            return ResultUtils.success(result);
        } catch (Exception e) {
            log.error("导入景点数据失败, city={}, keyword={}", city, keyword, e);
            throw new BusinessException(500, "导入景点数据失败: " + e.getMessage());
        }
    }

    private String trimOrDefault(String value, String defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? defaultValue : trimmed;
    }

    private int normalizeMaxCount(Integer maxCount, int defaultValue) {
        if (maxCount == null || maxCount <= 0) {
            return defaultValue;
        }
        return Math.min(maxCount, MAX_IMPORT_COUNT);
    }

    private List<String> buildSearchKeywords(String keyword) {
        List<String> keywords = new ArrayList<>();
        keywords.add(keyword);

        String lower = keyword.toLowerCase(Locale.ROOT);
        if (lower.contains("景点") || lower.contains("旅游") || lower.contains("景区") || lower.contains("风景")) {
            keywords.add("旅游景点");
            keywords.add("风景名胜");
            keywords.add("公园");
            keywords.add("博物馆");
            keywords.add("文物古迹");
        }
        if (lower.contains("公园")) {
            keywords.add("游园");
            keywords.add("湿地公园");
        }
        if (lower.contains("博物馆")) {
            keywords.add("展览馆");
            keywords.add("纪念馆");
        }

        return keywords.stream().distinct().collect(Collectors.toList());
    }
}
