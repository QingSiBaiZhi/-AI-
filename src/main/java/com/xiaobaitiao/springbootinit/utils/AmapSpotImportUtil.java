package com.xiaobaitiao.springbootinit.utils;

import com.xiaobaitiao.springbootinit.manager.SparkClient;
import com.xiaobaitiao.springbootinit.manager.constant.SparkApiVersion;
import com.xiaobaitiao.springbootinit.manager.model.SparkMessage;
import com.xiaobaitiao.springbootinit.manager.model.SparkSyncChatResponse;
import com.xiaobaitiao.springbootinit.manager.model.request.SparkRequest;
import com.xiaobaitiao.springbootinit.model.entity.Spot;
import com.xiaobaitiao.springbootinit.service.AmapService;
import com.xiaobaitiao.springbootinit.service.SpotService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**

 * 高德景点导入工具
 
 */
@Component
public class AmapSpotImportUtil {

    private static final Logger log = LoggerFactory.getLogger(AmapSpotImportUtil.class);
    private static final int PAGE_SIZE = 25;
    private static final String[] EXCLUDED_NAME_KEYWORDS = {"\u51FA\u5165\u53E3", "\u5165\u53E3", "\u51FA\u53E3"};
    private static final int AI_TIMEOUT_SECONDS = 20;
    private static final Properties sparkProperties = loadSparkProperties();

    private final SparkClient sparkClient = new SparkClient();

    {
        sparkClient.appid = getSparkConfig("SPARK_AI_APPID");
        sparkClient.apiKey = getSparkConfig("SPARK_AI_API_KEY");
        sparkClient.apiSecret = getSparkConfig("SPARK_AI_API_SECRET");
    }

    @Resource
    private AmapService amapService;

    @Resource
    private SpotService spotService;

    @Resource
    private ThreadPoolExecutor threadPoolExecutor;

    /**

     * 按城市批量导入
     
 */
    public int importSpotsByCity(String city, int maxCount) {
        if (!StringUtils.hasText(city) || maxCount <= 0) {
            return 0;
        }

        String safeCity = city.trim();
        int targetCount = Math.min(maxCount, 500);
        int totalImported = 0;
        Set<String> seen = new HashSet<>();

        List<String> cityKeywords = buildCityKeywords();
        for (String keyword : cityKeywords) {
            if (totalImported >= targetCount) {
                break;
            }
            totalImported += importByKeywordInternal(
                    safeCity,
                    keyword,
                    targetCount - totalImported,
                    seen
            );
        }

        log.info("城市导入完成, city={}, imported={}, target={}", safeCity, totalImported, targetCount);
        return totalImported;
    }

    /**

     * 按城市 + 关键词导入
     
 */
    public int importSpotsByKeyword(String city, String keyword, int maxCount) {
        if (!StringUtils.hasText(city) || maxCount <= 0) {
            return 0;
        }

        String safeKeyword = StringUtils.hasText(keyword) ? keyword.trim() : "景点";
        int targetCount = Math.min(maxCount, 500);
        int imported = importByKeywordInternal(city.trim(), safeKeyword, targetCount, new HashSet<>());
        log.info("关键词导入完成, city={}, keyword={}, imported={}, target={}", city, safeKeyword, imported, targetCount);
        return imported;
    }

    private int importByKeywordInternal(String city, String keyword, int maxNeed, Set<String> seen) {
        int imported = 0;
        int maxPages = (maxNeed + PAGE_SIZE - 1) / PAGE_SIZE + 2;

        for (int page = 1; page <= maxPages && imported < maxNeed; page++) {
            List<Spot> spots;
            try {
                spots = amapService.searchAttractions(city, keyword, page, PAGE_SIZE);
            } catch (Exception e) {
                log.warn("分页搜索失败, city={}, keyword={}, page={}, error={}", city, keyword, page, e.getMessage());
                break;
            }

            if (spots == null || spots.isEmpty()) {
                break;
            }

            int saved = saveSpotsToDatabase(spots, seen, maxNeed - imported);
            imported += saved;

            if (spots.size() < PAGE_SIZE) {
                break;
            }

            try {
                Thread.sleep(120);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        return imported;
    }

    private int saveSpotsToDatabase(List<Spot> spots, Set<String> seen, int remain) {
        int savedCount = 0;
        for (Spot source : spots) {
            if (savedCount >= remain) {
                break;
            }
            if (!StringUtils.hasText(source.getSpotName()) || !StringUtils.hasText(source.getSpotLocation())) {
                continue;
            }
            String spotName = source.getSpotName().trim();
            // Filter 3: skip POIs that look like entrances/exits
            if (containsExcludedNameKeyword(spotName)) {
                continue;
            }

            // Filter 2: skip spots that have no Amap cover image
            String amapAvatar = normalizeUrl(source.getSpotAvatar());
            if (!StringUtils.hasText(amapAvatar)) {
                continue;
            }

            String key = buildKey(source.getSpotName(), source.getSpotLocation());
            if (!seen.add(key)) {
                continue;
            }

            Spot saveSpot = new Spot();
            saveSpot.setSpotName(limitLength(spotName, 255));
            saveSpot.setSpotLocation(limitLength(source.getSpotLocation().trim(), 255));
            saveSpot.setSpotDescription(limitLength(generateAiSpotDescription(source), 4096));
            saveSpot.setSpotTags(limitLength(source.getSpotTags(), 2048));
            saveSpot.setLongitude(source.getLongitude());
            saveSpot.setLatitude(source.getLatitude());
            saveSpot.setRating(source.getRating());
            saveSpot.setPhone(limitLength(source.getPhone(), 32));
            saveSpot.setSpotAvatar(limitLength(amapAvatar, 1024));
            saveSpot.setSpotStatus(1);
            saveSpot.setViewNum(0);
            saveSpot.setFavourNum(0);
            saveSpot.setAdminId(1L);

            if (spotService.save(saveSpot)) {
                savedCount++;
            }
        }
        return savedCount;
    }

    private boolean containsExcludedNameKeyword(String spotName) {
        if (!StringUtils.hasText(spotName)) {
            return false;
        }
        for (String keyword : EXCLUDED_NAME_KEYWORDS) {
            if (spotName.contains(keyword)) {
                return true;
            }
        }
        return false;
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

    private String limitLength(String value, int maxLength) {
        if (!StringUtils.hasText(value)) {
            return value;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }

    /**

     * Filter 1: de-duplicate by normalized scenic name.
     * Example: "XX scenic east gate" / "XX scenic west gate" / "XX scenic (south gate)"
     * will map to the same key.
     
 */
    private String buildKey(String name, String location) {
        String normalizedName = normalizeSpotName(name);
        if (StringUtils.hasText(normalizedName)) {
            return normalizedName;
        }
        String safeName = StringUtils.hasText(name) ? name.trim() : "";
        String safeLocation = StringUtils.hasText(location) ? location.trim() : "";
        return safeName + "||" + safeLocation;
    }

    private String normalizeSpotName(String rawName) {
        if (!StringUtils.hasText(rawName)) {
            return "";
        }
        String name = rawName.trim();
        // Normalize full-width brackets for regex stability
        name = name.replace('\uFF08', '(')
                .replace('\uFF09', ')')
                .replace('\u3010', '[')
                .replace('\u3011', ']');
        // Remove common whitespace and join symbols
        name = name.replaceAll("\\s+", "");
        name = name.replaceAll("[-_]+", "");

        String gateOrFacility = "(\\u4E1C\\u95E8|\\u897F\\u95E8|\\u5357\\u95E8|\\u5317\\u95E8|\\u6B63\\u95E8|\\u5927\\u95E8|\\u5165\\u53E3|\\u51FA\\u53E3|\\u6E38\\u5BA2\\u4E2D\\u5FC3|\\u505C\\u8F66\\u573A|\\u552E\\u7968\\u5904|\\u68C0\\u7968\\u53E3)";
        String direction = "(\\u4E1C|\\u897F|\\u5357|\\u5317|\\u4E1C\\u5317|\\u4E1C\\u5357|\\u897F\\u5317|\\u897F\\u5357)";

        // Remove ending bracket suffixes like "(east gate)" or "[ticket office]"
        name = name.replaceAll("\\(([^)]*" + gateOrFacility + ")\\)$", "");
        name = name.replaceAll("\\[([^\\]]*" + gateOrFacility + ")\\]$", "");
        // Remove ending suffixes like "east gate", "entrance", "visitor center"
        name = name.replaceAll(direction + "?(\\u95E8|\\u5165\\u53E3|\\u51FA\\u53E3)$", "");
        name = name.replaceAll("(\\u6E38\\u5BA2\\u4E2D\\u5FC3|\\u505C\\u8F66\\u573A|\\u552E\\u7968\\u5904|\\u68C0\\u7968\\u53E3)$", "");
        // Keep only Chinese, English and digits
        name = name.replaceAll("[^\\p{IsHan}A-Za-z0-9]", "");
        return name.toLowerCase(Locale.ROOT);
    }

    private List<String> buildCityKeywords() {
        List<String> keywords = new ArrayList<>();
        keywords.add("\u666F\u70B9");
        keywords.add("\u65C5\u6E38\u666F\u70B9");
        keywords.add("\u98CE\u666F\u540D\u80DC");
        keywords.add("\u516C\u56ED");
        keywords.add("\u535A\u7269\u9986");
        keywords.add("\u6587\u7269\u53E4\u8FF9");
        keywords.add("\u6E38\u4E50\u56ED");
        keywords.add("\u6D77\u6EE8\u6D74\u573A");
        return keywords;
    }

    private String generateAiSpotDescription(Spot source) {
        String fallbackDescription = buildFallbackDescription(source);
        if (!isSparkConfigValid()) {
            return fallbackDescription;
        }

        String prompt = buildDescriptionPrompt(source);
        Future<String> future = threadPoolExecutor.submit(() -> {
            List<SparkMessage> messages = new ArrayList<>();
            messages.add(SparkMessage.systemContent("你是旅游景点文案助手，只输出可直接用于APP展示的中文简介。"));
            messages.add(SparkMessage.userContent(prompt));
            SparkRequest sparkRequest = SparkRequest.builder()
                    .messages(messages)
                    .maxTokens(256)
                    .temperature(0.4)
                    .apiVersion(getSparkApiVersion())
                    .build();
            SparkSyncChatResponse chatResponse = sparkClient.chatSync(sparkRequest);
            return chatResponse == null ? "" : chatResponse.getContent();
        });

        try {
            String aiDescription = future.get(AI_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!StringUtils.hasText(aiDescription)) {
                return fallbackDescription;
            }
            return aiDescription.trim().replaceAll("[\\r\\n]+", " ");
        } catch (TimeoutException e) {
            future.cancel(true);
            log.warn("AI 生成景点描述超时, spotName={}", source.getSpotName());
            return fallbackDescription;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("AI 生成景点描述被中断, spotName={}", source.getSpotName());
            return fallbackDescription;
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() == null ? e : e.getCause();
            log.warn("AI 生成景点描述失败, spotName={}, error={}", source.getSpotName(), cause.getMessage());
            return fallbackDescription;
        } catch (Exception e) {
            log.warn("AI 生成景点描述异常, spotName={}, error={}", source.getSpotName(), e.getMessage());
            return fallbackDescription;
        }
    }

    private String buildDescriptionPrompt(Spot source) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请根据以下景点信息，生成 80-120 字的中文景点简介。");
        prompt.append("要求：1）语气自然、客观；2）可读性强；3）不要输出标题、序号、引号、Markdown；");
        prompt.append("4）不要出现“根据提供信息”之类措辞；5）不要编造无法确定的具体数据。");
        prompt.append("\n景点名称：").append(safeValue(source.getSpotName()));
        prompt.append("\n位置：").append(safeValue(source.getSpotLocation()));
        prompt.append("\n类型：").append(safeValue(source.getSpotTags()));
        prompt.append("\n评分：").append(source.getRating() == null ? "未知" : source.getRating());
        prompt.append("\n电话：").append(safeValue(source.getPhone()));
        prompt.append("\n请仅输出最终简介正文。");
        return prompt.toString();
    }

    private String buildFallbackDescription(Spot source) {
        String name = safeValue(source.getSpotName());
        String location = safeValue(source.getSpotLocation());
        String tags = safeValue(source.getSpotTags());
        String rating = source.getRating() == null ? "" : String.format(Locale.ROOT, "，评分约 %.1f", source.getRating());

        StringBuilder fallback = new StringBuilder();
        fallback.append(name).append("位于").append(location).append("，");
        if (StringUtils.hasText(tags) && !"未知".equals(tags)) {
            fallback.append("属于").append(tags).append("类型景点，");
        } else {
            fallback.append("是当地值得一游的景点，");
        }
        fallback.append("整体环境与游览体验较佳").append(rating).append("，适合休闲观光、拍照打卡与城市文化体验。");
        return fallback.toString();
    }

    private String safeValue(String value) {
        if (!StringUtils.hasText(value)) {
            return "未知";
        }
        String trimmed = value.trim();
        return trimmed.length() > 200 ? trimmed.substring(0, 200) : trimmed;
    }

    private static Properties loadSparkProperties() {
        Properties properties = new Properties();
        try (InputStream inputStream = AmapSpotImportUtil.class.getClassLoader()
                .getResourceAsStream("spark-ai-config.properties")) {
            if (inputStream != null) {
                properties.load(inputStream);
            }
        } catch (IOException e) {
            log.warn("读取 spark-ai-config.properties 失败，将仅使用环境变量", e);
        }
        return properties;
    }

    private static String getSparkConfig(String key) {
        String envValue = System.getenv(key);
        if (StringUtils.hasText(envValue)) {
            return envValue.trim();
        }
        String fileValue = sparkProperties.getProperty(key);
        return StringUtils.hasText(fileValue) ? fileValue.trim() : "";
    }

    private boolean isSparkConfigValid() {
        return isNotPlaceholder(sparkClient.appid)
                && isNotPlaceholder(sparkClient.apiKey)
                && isNotPlaceholder(sparkClient.apiSecret);
    }

    private boolean isNotPlaceholder(String value) {
        return StringUtils.hasText(value) && !value.toLowerCase(Locale.ROOT).startsWith("xxxxxxxx");
    }

    private SparkApiVersion getSparkApiVersion() {
        String configured = getSparkConfig("SPARK_AI_API_VERSION");
        if (!StringUtils.hasText(configured)) {
            return SparkApiVersion.V3_5;
        }
        try {
            return SparkApiVersion.valueOf(configured.trim());
        } catch (Exception ignored) {
            log.warn("无效的 SPARK_AI_API_VERSION={}, 回退到默认 V3_5", configured);
            return SparkApiVersion.V3_5;
        }
    }
}
