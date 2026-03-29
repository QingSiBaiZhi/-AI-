package com.xiaobaitiao.springbootinit.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xiaobaitiao.springbootinit.config.AmapConfig;
import com.xiaobaitiao.springbootinit.model.entity.Spot;
import com.xiaobaitiao.springbootinit.service.AmapService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 高德地图服务实现类
 */
@Service
public class AmapServiceImpl implements AmapService {

    private static final Logger log = LoggerFactory.getLogger(AmapServiceImpl.class);

    @Autowired
    private AmapConfig amapConfig;

    private final RestTemplate restTemplate = new RestTemplate();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public List<Spot> searchAttractions(String city, String keyword) {
        String url = "https://restapi.amap.com/v3/place/text";

        Map<String, Object> params = new HashMap<>();
        params.put("key", amapConfig.getKey());
        params.put("keywords", keyword);
        params.put("city", city);
        params.put("citylimit", "true");
        params.put("offset", 20);
        params.put("page", 1);
        params.put("extensions", "all");

        try {
            StringBuilder sb = new StringBuilder(url);
            sb.append("?");
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
            }
            String requestUrl = sb.substring(0, sb.length() - 1);

            ResponseEntity<String> response = restTemplate.getForEntity(requestUrl, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                String responseBody = response.getBody();
                JsonNode rootNode = objectMapper.readTree(responseBody);

                if ("1".equals(rootNode.get("status").asText())) {
                    JsonNode poisNode = rootNode.get("pois");
                    List<Spot> spots = new ArrayList<>();

                    if (poisNode.isArray()) {
                        for (JsonNode poiNode : poisNode) {
                            Spot spot = new Spot();
                            spot.setSpotName(poiNode.get("name").asText(""));
                            spot.setSpotLocation(poiNode.get("address").asText(""));
                            
                            String location = poiNode.get("location").asText("");
                            if (location.contains(",")) {
                                String[] coords = location.split(",");
                                if (coords.length == 2) {
                                    try {
                                        spot.setLongitude(Double.parseDouble(coords[0]));
                                        spot.setLatitude(Double.parseDouble(coords[1]));
                                    } catch (NumberFormatException e) {
                                        log.warn("无法解析坐标: {}", location);
                                    }
                                }
                            }
                            
                            // 将类型信息放入标签中
                            spot.setSpotTags(poiNode.get("type").asText(""));
                            spot.setSpotDescription(poiNode.get("intro").asText(""));
                            
                            // 设置评分和电话
                            String ratingStr = poiNode.path("rating").asText("0");
                            if (!ratingStr.isEmpty() && !ratingStr.equals("0")) {
                                try {
                                    spot.setRating(Double.parseDouble(ratingStr));
                                } catch (NumberFormatException e) {
                                    log.warn("无法解析评分: {}", ratingStr);
                                }
                            }
                            
                            spot.setPhone(poiNode.get("tel").asText(""));
                            
                            spots.add(spot);
                        }
                    }

                    return spots;
                } else {
                    log.error("高德地图API请求失败: {}", rootNode.get("info").asText());
                }
            } else {
                log.error("HTTP请求失败: {}", response.getStatusCode());
            }
        } catch (Exception e) {
            log.error("调用高德地图API异常", e);
        }

        return new ArrayList<>();
    }
}