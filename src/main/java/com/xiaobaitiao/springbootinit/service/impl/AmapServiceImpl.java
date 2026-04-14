package com.xiaobaitiao.springbootinit.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xiaobaitiao.springbootinit.config.AmapConfig;
import com.xiaobaitiao.springbootinit.model.entity.Spot;
import com.xiaobaitiao.springbootinit.service.AmapService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import javax.annotation.Resource;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**

 * 高德地图服务实现
 
 */
@Service
public class AmapServiceImpl implements AmapService {

    private static final Logger log = LoggerFactory.getLogger(AmapServiceImpl.class);
    private static final String PLACE_TEXT_API = "https://restapi.amap.com/v3/place/text";
    private static final String PLACE_AROUND_API = "https://restapi.amap.com/v3/place/around";
    private static final String GEOCODE_API = "https://restapi.amap.com/v3/geocode/geo";

    @Resource
    private AmapConfig amapConfig;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, CityGeo> cityGeoCache = new ConcurrentHashMap<>();

    @Override
    public List<Spot> searchAttractions(String city, String keyword) {
        return searchAttractions(city, keyword, 1, 20);
    }

    @Override
    public List<Spot> searchAttractions(String city, String keyword, int page, int offset) {
        String apiKey = amapConfig.getKey();
        validateApiKey(apiKey);

        String safeCity = StringUtils.hasText(city) ? city.trim() : "";
        String safeKeyword = StringUtils.hasText(keyword) ? keyword.trim() : "景点";
        int safePage = Math.max(page, 1);
        int safeOffset = Math.min(Math.max(offset, 1), 25);

        try {
            List<String> keywordsToTry = buildKeywordsToTry(safeCity, safeKeyword);
            for (String currentKeyword : keywordsToTry) {
                List<Spot> spots = new ArrayList<>();

                if (StringUtils.hasText(safeCity)) {
                    spots = queryAmapAround(apiKey, safeCity, currentKeyword, safePage, safeOffset);
                }
                if (spots.isEmpty()) {
                    spots = queryAmapText(apiKey, safeCity, currentKeyword, safePage, safeOffset);
                }

                if (!spots.isEmpty()) {
                    return spots;
                }
            }
            return new ArrayList<>();
        } catch (Exception e) {
            log.error("调用高德地图 API 异常, city={}, keyword={}, page={}", safeCity, safeKeyword, safePage, e);
            throw new RuntimeException("调用高德地图服务失败: " + e.getMessage(), e);
        }
    }

    private List<String> buildKeywordsToTry(String city, String keyword) {
        List<String> keywords = new ArrayList<>();
        if (StringUtils.hasText(city) && !keyword.contains(city)) {
            keywords.add(city + keyword);
        }
        keywords.add(keyword);
        if (isScenicKeyword(keyword)) {
            if (StringUtils.hasText(city)) {
                keywords.add(city + "旅游景点");
                keywords.add(city + "风景名胜");
            }
            keywords.add("旅游景点");
            keywords.add("风景名胜");
        }
        return keywords.stream().distinct().collect(Collectors.toList());
    }

    private boolean isScenicKeyword(String keyword) {
        String lower = keyword.toLowerCase(Locale.ROOT);
        return lower.contains("景点")
                || lower.contains("旅游")
                || lower.contains("风景")
                || lower.contains("景区")
                || lower.contains("名胜");
    }

    private void validateApiKey(String apiKey) {
        if (!StringUtils.hasText(apiKey) || apiKey.contains("${") || apiKey.contains("}")) {
            throw new IllegalStateException("AMAP_API_KEY 未正确配置，请在环境变量或 .env 文件中设置");
        }
    }

    private List<Spot> queryAmapAround(String apiKey, String city, String keyword, int page, int offset) {
        try {
            CityGeo cityGeo = resolveCityGeo(apiKey, city);
            if (cityGeo == null || !StringUtils.hasText(cityGeo.location)) {
                return new ArrayList<>();
            }
            String aroundKeyword = normalizeAroundKeyword(keyword, city);

            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(PLACE_AROUND_API)
                    .queryParam("key", apiKey)
                    .queryParam("location", cityGeo.location)
                    .queryParam("keywords", aroundKeyword)
                    .queryParam("radius", 100000)
                    .queryParam("offset", offset)
                    .queryParam("page", page)
                    .queryParam("extensions", "all")
                    .queryParam("sortrule", "distance");

            URI requestUri = builder.build().encode().toUri();
            JsonNode rootNode = requestAndCheck(requestUri);
            return parsePois(rootNode.path("pois"), city, keyword);
        } catch (Exception e) {
            log.warn("around 搜索失败, city={}, keyword={}, page={}, error={}", city, keyword, page, e.getMessage());
            return new ArrayList<>();
        }
    }

    private String normalizeAroundKeyword(String keyword, String city) {
        if (!StringUtils.hasText(keyword) || !StringUtils.hasText(city)) {
            return keyword;
        }
        String normalized = keyword.trim();
        if (normalized.startsWith(city)) {
            normalized = normalized.substring(city.length()).trim();
        }
        return StringUtils.hasText(normalized) ? normalized : keyword;
    }

    private List<Spot> queryAmapText(String apiKey, String city, String keyword, int page, int offset) throws Exception {
        URI requestUri = UriComponentsBuilder.fromHttpUrl(PLACE_TEXT_API)
                .queryParam("key", apiKey)
                .queryParam("keywords", keyword)
                .queryParam("city", city)
                .queryParam("citylimit", true)
                .queryParam("offset", offset)
                .queryParam("page", page)
                .queryParam("extensions", "all")
                .build()
                .encode()
                .toUri();

        JsonNode rootNode = requestAndCheck(requestUri);
        return parsePois(rootNode.path("pois"), city, keyword);
    }

    private JsonNode requestAndCheck(URI requestUri) throws Exception {
        ResponseEntity<String> response = restTemplate.getForEntity(requestUri, String.class);
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException("高德接口 HTTP 状态异常: " + response.getStatusCode());
        }

        JsonNode rootNode = objectMapper.readTree(response.getBody());
        if (!"1".equals(rootNode.path("status").asText())) {
            String info = rootNode.path("info").asText("未知错误");
            String infoCode = rootNode.path("infocode").asText("");
            String message = StringUtils.hasText(infoCode) ? info + " (" + infoCode + ")" : info;
            throw new IllegalStateException("高德接口返回异常: " + message);
        }
        return rootNode;
    }

    private CityGeo resolveCityGeo(String apiKey, String city) throws Exception {
        if (!StringUtils.hasText(city)) {
            return null;
        }
        CityGeo cached = cityGeoCache.get(city);
        if (cached != null && StringUtils.hasText(cached.location)) {
            return cached;
        }

        URI requestUri = UriComponentsBuilder.fromHttpUrl(GEOCODE_API)
                .queryParam("key", apiKey)
                .queryParam("address", city)
                .build()
                .encode()
                .toUri();

        JsonNode rootNode = requestAndCheck(requestUri);
        JsonNode geocodes = rootNode.path("geocodes");
        if (!geocodes.isArray() || geocodes.isEmpty()) {
            return null;
        }

        JsonNode first = geocodes.get(0);
        CityGeo geo = new CityGeo(first.path("location").asText(""), first.path("adcode").asText(""));
        cityGeoCache.put(city, geo);
        return geo;
    }

    private List<Spot> parsePois(JsonNode poisNode, String city, String keyword) {
        List<Spot> raw = new ArrayList<>();
        List<Spot> keywordMatched = new ArrayList<>();
        List<Spot> cityAndKeywordMatched = new ArrayList<>();
        if (!poisNode.isArray()) {
            return raw;
        }

        for (JsonNode poiNode : poisNode) {
            Spot spot = mapPoiToSpot(poiNode);
            raw.add(spot);

            boolean keywordOk = matchesKeyword(keyword, spot);
            if (keywordOk) {
                keywordMatched.add(spot);
                if (matchesCity(city, poiNode, spot)) {
                    cityAndKeywordMatched.add(spot);
                }
            }
        }

        if (!cityAndKeywordMatched.isEmpty()) {
            return cityAndKeywordMatched;
        }
        if (!keywordMatched.isEmpty()) {
            return keywordMatched;
        }
        return raw;
    }

    private Spot mapPoiToSpot(JsonNode poiNode) {
        Spot spot = new Spot();
        spot.setSpotName(poiNode.path("name").asText(""));
        spot.setSpotLocation(buildSpotLocation(poiNode));
        spot.setSpotTags(poiNode.path("type").asText(""));
        spot.setSpotDescription(buildSpotDescription(poiNode));
        spot.setPhone(poiNode.path("tel").asText(""));
        spot.setSpotAvatar(extractPhotoUrl(poiNode.path("photos")));

        String ratingStr = poiNode.path("rating").asText("");
        if (StringUtils.hasText(ratingStr) && !"0".equals(ratingStr)) {
            try {
                spot.setRating(Double.parseDouble(ratingStr));
            } catch (NumberFormatException ignored) {
                log.warn("无法解析评分: {}", ratingStr);
            }
        }

        String location = poiNode.path("location").asText("");
        if (location.contains(",")) {
            String[] coords = location.split(",");
            if (coords.length == 2) {
                try {
                    spot.setLongitude(Double.parseDouble(coords[0]));
                    spot.setLatitude(Double.parseDouble(coords[1]));
                } catch (NumberFormatException ignored) {
                    log.warn("无法解析坐标: {}", location);
                }
            }
        }
        return spot;
    }

    private String extractPhotoUrl(JsonNode photosNode) {
        if (!photosNode.isArray() || photosNode.isEmpty()) {
            return "";
        }
        for (JsonNode photoNode : photosNode) {
            String url = photoNode.path("url").asText("");
            if (!StringUtils.hasText(url)) {
                continue;
            }
            return normalizeUrl(url);
        }
        return "";
    }

    private String normalizeUrl(String rawUrl) {
        if (!StringUtils.hasText(rawUrl)) {
            return "";
        }
        String url = rawUrl.trim();
        if (url.startsWith("//")) {
            return "https:" + url;
        }
        if (url.startsWith("http://")) {
            return "https://" + url.substring("http://".length());
        }
        return url;
    }

    private boolean matchesCity(String city, JsonNode poiNode, Spot spot) {
        if (!StringUtils.hasText(city)) {
            return true;
        }
        String cityText = (poiNode.path("pname").asText("")
                + poiNode.path("cityname").asText("")
                + poiNode.path("adname").asText("")
                + spot.getSpotLocation()
                + spot.getSpotName()).replace(" ", "");

        if (cityText.contains(city)) {
            return true;
        }
        return city.endsWith("市") && cityText.contains(city.substring(0, city.length() - 1));
    }

    private boolean matchesKeyword(String keyword, Spot spot) {
        if (!StringUtils.hasText(keyword)) {
            return true;
        }
        String lowerKeyword = keyword.toLowerCase(Locale.ROOT);
        String all = ((spot.getSpotName() == null ? "" : spot.getSpotName())
                + (spot.getSpotTags() == null ? "" : spot.getSpotTags())
                + (spot.getSpotLocation() == null ? "" : spot.getSpotLocation())
                + (spot.getSpotDescription() == null ? "" : spot.getSpotDescription()))
                .toLowerCase(Locale.ROOT);

        if (all.contains(lowerKeyword)) {
            return true;
        }
        if (isScenicKeyword(keyword)) {
            String tags = spot.getSpotTags() == null ? "" : spot.getSpotTags();
            return tags.contains("风景名胜")
                    || tags.contains("公园广场")
                    || tags.contains("文物古迹")
                    || tags.contains("博物馆")
                    || tags.contains("宗教场所")
                    || tags.contains("海滨浴场")
                    || tags.contains("游乐园");
        }
        return false;
    }

    private String buildSpotLocation(JsonNode poiNode) {
        String address = poiNode.path("address").asText("");
        if (StringUtils.hasText(address)) {
            return address;
        }

        StringBuilder locationBuilder = new StringBuilder();
        appendIfPresent(locationBuilder, poiNode.path("pname").asText(""));
        appendIfPresent(locationBuilder, poiNode.path("cityname").asText(""));
        appendIfPresent(locationBuilder, poiNode.path("adname").asText(""));
        return locationBuilder.toString();
    }

    private String buildSpotDescription(JsonNode poiNode) {
        StringBuilder desc = new StringBuilder();
        appendIfPresent(desc, poiNode.path("type").asText(""));
        appendIfPresent(desc, poiNode.path("address").asText(""));
        appendIfPresent(desc, poiNode.path("business_area").asText(""));
        return desc.toString();
    }

    private void appendIfPresent(StringBuilder builder, String part) {
        if (!StringUtils.hasText(part)) {
            return;
        }
        if (builder.length() > 0) {
            builder.append(" ");
        }
        builder.append(part.trim());
    }

    private static class CityGeo {
        private final String location;
        private final String adcode;

        CityGeo(String location, String adcode) {
            this.location = location;
            this.adcode = adcode;
        }
    }
}
