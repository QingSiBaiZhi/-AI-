package com.xiaobaitiao.springbootinit.controller;

import cn.hutool.core.date.StopWatch;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaobaitiao.springbootinit.annotation.AuthCheck;
import com.xiaobaitiao.springbootinit.common.BaseResponse;
import com.xiaobaitiao.springbootinit.common.DeleteRequest;
import com.xiaobaitiao.springbootinit.common.ErrorCode;
import com.xiaobaitiao.springbootinit.common.ResultUtils;
import com.xiaobaitiao.springbootinit.constant.UserConstant;
import com.xiaobaitiao.springbootinit.exception.BusinessException;
import com.xiaobaitiao.springbootinit.exception.ThrowUtils;
import com.xiaobaitiao.springbootinit.manager.SparkClient;
import com.xiaobaitiao.springbootinit.manager.constant.SparkApiVersion;
import com.xiaobaitiao.springbootinit.manager.model.SparkMessage;
import com.xiaobaitiao.springbootinit.manager.model.SparkSyncChatResponse;
import com.xiaobaitiao.springbootinit.manager.model.request.SparkRequest;
import com.xiaobaitiao.springbootinit.manager.model.response.SparkTextUsage;
import com.xiaobaitiao.springbootinit.model.dto.userAiMessage.UserAiMessageAddRequest;
import com.xiaobaitiao.springbootinit.model.dto.userAiMessage.UserAiMessageEditRequest;
import com.xiaobaitiao.springbootinit.model.dto.userAiMessage.UserAiMessageQueryRequest;
import com.xiaobaitiao.springbootinit.model.dto.userAiMessage.UserAiMessageUpdateRequest;
import com.xiaobaitiao.springbootinit.model.entity.Spot;
import com.xiaobaitiao.springbootinit.model.entity.User;
import com.xiaobaitiao.springbootinit.model.entity.UserAiMessage;
import com.xiaobaitiao.springbootinit.model.vo.UserAiMessageVO;
import com.xiaobaitiao.springbootinit.service.SpotService;
import com.xiaobaitiao.springbootinit.service.UserAiMessageService;
import com.xiaobaitiao.springbootinit.service.UserService;
import com.xiaobaitiao.springbootinit.utils.WordUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

/**

 * 用户对话接口
 
 */
@RestController
@RequestMapping("/userAiMessage")
public class UserAiMessageController {

    private static final Logger log = LoggerFactory.getLogger(UserAiMessageController.class);
    private static final int CONVERSATION_HISTORY_LIMIT = 10;
    private static final int AI_TIMEOUT_SECONDS = 40;

    @Resource
    private UserAiMessageService userAiMessageService;

    @Resource
    private SpotService spotService;

    @Resource
    private UserService userService;

    @Resource
    private ThreadPoolExecutor threadPoolExecutor;

    private final SparkClient sparkClient = new SparkClient();

    private static final Properties sparkProperties = loadSparkProperties();

    {
        sparkClient.appid = getSparkConfig("SPARK_AI_APPID");
        sparkClient.apiKey = getSparkConfig("SPARK_AI_API_KEY");
        sparkClient.apiSecret = getSparkConfig("SPARK_AI_API_SECRET");
    }

    /**

     * 创建用户对话
     
 */
    @PostMapping("/add")
    public BaseResponse<UserAiMessage> addUserAiMessage(@RequestBody UserAiMessageAddRequest userAiMessageAddRequest,
                                                        HttpServletRequest request) {
        ThrowUtils.throwIf(userAiMessageAddRequest == null, ErrorCode.PARAMS_ERROR);
        String userInputText = StringUtils.trimToEmpty(userAiMessageAddRequest.getUserInputText());
        ThrowUtils.throwIf(StringUtils.isBlank(userInputText), ErrorCode.PARAMS_ERROR, "输入内容不能为空");
        ThrowUtils.throwIf(WordUtils.containsForbiddenWords(userInputText), ErrorCode.WORD_FORBIDDEN_ERROR, "包含违禁词");

        User loginUser = userService.getLoginUser(request);
        Integer aiRemainNumber = loginUser.getAiRemainNumber();
        ThrowUtils.throwIf(aiRemainNumber == null || aiRemainNumber <= 0, ErrorCode.USER_BALANCE_NOT_ENOUGH);

        String conversationId = StringUtils.trimToEmpty(userAiMessageAddRequest.getConversationId());
        if (StringUtils.isBlank(conversationId)) {
            conversationId = UUID.randomUUID().toString().replace("-", "");
        }
        if (conversationId.length() > 64) {
            conversationId = conversationId.substring(0, 64);
        }

        ThrowUtils.throwIf(!isSparkConfigValid(), ErrorCode.OPERATION_ERROR,
                "AI 配置缺失，请配置 SPARK_AI_APPID / SPARK_AI_API_KEY / SPARK_AI_API_SECRET");

        StringBuilder presetInformation = new StringBuilder(
                "你是一个旅游景点推荐助手。请结合用户偏好推荐最多三个景点，给出简洁理由并规划路线。\n以下是数据库内可选景点：");
        List<String> spotNameList = spotService.list().stream().map(Spot::getSpotName).collect(Collectors.toList());
        for (String spotName : spotNameList) {
            presetInformation.append(spotName).append(" ");
        }

        List<SparkMessage> messages = new ArrayList<>();
        messages.add(SparkMessage.systemContent(presetInformation.toString()));

        List<UserAiMessage> recentHistory = userAiMessageService.lambdaQuery()
                .eq(UserAiMessage::getUserId, loginUser.getId())
                .eq(UserAiMessage::getConversationId, conversationId)
                .orderByDesc(UserAiMessage::getCreateTime)
                .last("limit " + CONVERSATION_HISTORY_LIMIT)
                .list();
        if (recentHistory != null && !recentHistory.isEmpty()) {
            Collections.reverse(recentHistory);
            for (UserAiMessage history : recentHistory) {
                if (StringUtils.isNotBlank(history.getUserInputText())) {
                    messages.add(SparkMessage.userContent(history.getUserInputText()));
                }
                if (StringUtils.isNotBlank(history.getAiGenerateText())) {
                    messages.add(SparkMessage.assistantContent(history.getAiGenerateText()));
                }
            }
        }
        messages.add(SparkMessage.userContent(userInputText));

        SparkRequest sparkRequest = SparkRequest.builder()
                .maxTokens(2048)
                .messages(messages)
                .temperature(0.2)
                .apiVersion(getSparkApiVersion())
                .build();

        Future<String> future = threadPoolExecutor.submit(() -> {
            try {
                StopWatch stopWatch = new StopWatch();
                stopWatch.start();
                SparkSyncChatResponse chatResponse = sparkClient.chatSync(sparkRequest);
                SparkTextUsage textUsage = chatResponse.getTextUsage();
                stopWatch.stop();
                long total = stopWatch.getTotal(TimeUnit.SECONDS);
                log.info("本次接口调用耗时:{}秒，提问 tokens:{},回答 tokens:{},总消耗 tokens:{}",
                        total,
                        textUsage.getPromptTokens(),
                        textUsage.getCompletionTokens(),
                        textUsage.getTotalTokens());
                return chatResponse.getContent();
            } catch (Exception exception) {
                throw new RuntimeException("AI 服务调用失败", exception);
            }
        });

        String response;
        try {
            response = future.get(AI_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            log.error("AI 服务调用超时", e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "AI 服务响应超时，请稍后重试");
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            log.error("AI 服务调用失败", cause);
            String causeMessage = cause.getMessage();
            if (StringUtils.isNotBlank(causeMessage) && causeMessage.contains("401")) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR,
                        "AI 服务鉴权失败，请检查 SPARK_AI_APPID / SPARK_AI_API_KEY / SPARK_AI_API_SECRET 配置");
            }
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "AI 服务调用失败，请稍后重试");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("AI 服务调用被中断", e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "AI 服务调用被中断，请稍后重试");
        }

        ThrowUtils.throwIf(StringUtils.isBlank(response), ErrorCode.OPERATION_ERROR,
                "AI 未返回有效内容，请检查模型配置后重试");

        UserAiMessage userAiMessage = new UserAiMessage();
        userAiMessage.setUserId(loginUser.getId());
        userAiMessage.setConversationId(conversationId);
        userAiMessage.setUserInputText(userInputText);
        userAiMessage.setAiGenerateText(response);

        userAiMessageService.validUserAiMessage(userAiMessage, true);
        boolean saveResult = userAiMessageService.save(userAiMessage);
        ThrowUtils.throwIf(!saveResult, ErrorCode.OPERATION_ERROR);

        loginUser.setAiRemainNumber(aiRemainNumber - 1);
        boolean updateResult = userService.updateById(loginUser);
        ThrowUtils.throwIf(!updateResult, ErrorCode.OPERATION_ERROR);

        UserAiMessage generateAnswer = userAiMessageService.getById(userAiMessage.getId());
        return ResultUtils.success(generateAnswer);
    }

    private static Properties loadSparkProperties() {
        Properties properties = new Properties();
        try (InputStream inputStream = UserAiMessageController.class.getClassLoader()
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
        if (StringUtils.isNotBlank(envValue)) {
            return envValue.trim();
        }
        String fileValue = sparkProperties.getProperty(key);
        return StringUtils.isBlank(fileValue) ? "" : fileValue.trim();
    }

    private boolean isSparkConfigValid() {
        return isNotPlaceholder(sparkClient.appid)
                && isNotPlaceholder(sparkClient.apiKey)
                && isNotPlaceholder(sparkClient.apiSecret);
    }

    private boolean isNotPlaceholder(String value) {
        return StringUtils.isNotBlank(value) && !value.toLowerCase().startsWith("xxxxxxxx");
    }

    private SparkApiVersion getSparkApiVersion() {
        String configured = getSparkConfig("SPARK_AI_API_VERSION");
        if (StringUtils.isBlank(configured)) {
            return SparkApiVersion.V3_5;
        }
        try {
            return SparkApiVersion.valueOf(configured.trim());
        } catch (Exception ignored) {
            log.warn("无效的 SPARK_AI_API_VERSION={}, 回退到默认 V3_5", configured);
            return SparkApiVersion.V3_5;
        }
    }

    /**

     * 删除用户对话
     
 */
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteUserAiMessage(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User user = userService.getLoginUser(request);
        long id = deleteRequest.getId();
        UserAiMessage oldUserAiMessage = userAiMessageService.getById(id);
        ThrowUtils.throwIf(oldUserAiMessage == null, ErrorCode.NOT_FOUND_ERROR);
        if (!oldUserAiMessage.getUserId().equals(user.getId()) && !userService.isAdmin(request)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        boolean result = userAiMessageService.removeById(id);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

    /**

     * 更新用户对话（仅管理员可用）
     
 */
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateUserAiMessage(@RequestBody UserAiMessageUpdateRequest userAiMessageUpdateRequest) {
        if (userAiMessageUpdateRequest == null || userAiMessageUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        UserAiMessage userAiMessage = new UserAiMessage();
        BeanUtils.copyProperties(userAiMessageUpdateRequest, userAiMessage);
        userAiMessageService.validUserAiMessage(userAiMessage, false);
        long id = userAiMessageUpdateRequest.getId();
        UserAiMessage oldUserAiMessage = userAiMessageService.getById(id);
        ThrowUtils.throwIf(oldUserAiMessage == null, ErrorCode.NOT_FOUND_ERROR);
        boolean result = userAiMessageService.updateById(userAiMessage);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

    /**

     * 根据 id 获取用户对话（封装类）
     
 */
    @GetMapping("/get/vo")
    public BaseResponse<UserAiMessageVO> getUserAiMessageVOById(long id, HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        UserAiMessage userAiMessage = userAiMessageService.getById(id);
        ThrowUtils.throwIf(userAiMessage == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(userAiMessageService.getUserAiMessageVO(userAiMessage, request));
    }

    /**

     * 分页获取用户对话列表（仅管理员可用）
     
 */
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<UserAiMessage>> listUserAiMessageByPage(@RequestBody UserAiMessageQueryRequest userAiMessageQueryRequest) {
        long current = userAiMessageQueryRequest.getCurrent();
        long size = userAiMessageQueryRequest.getPageSize();
        Page<UserAiMessage> userAiMessagePage = userAiMessageService.page(new Page<>(current, size),
                userAiMessageService.getQueryWrapper(userAiMessageQueryRequest));
        return ResultUtils.success(userAiMessagePage);
    }

    /**

     * 分页获取用户对话列表（封装类）
     
 */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<UserAiMessageVO>> listUserAiMessageVOByPage(@RequestBody UserAiMessageQueryRequest userAiMessageQueryRequest,
                                                                          HttpServletRequest request) {
        long current = userAiMessageQueryRequest.getCurrent();
        long size = userAiMessageQueryRequest.getPageSize();
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<UserAiMessage> userAiMessagePage = userAiMessageService.page(new Page<>(current, size),
                userAiMessageService.getQueryWrapper(userAiMessageQueryRequest));
        return ResultUtils.success(userAiMessageService.getUserAiMessageVOPage(userAiMessagePage, request));
    }

    /**

     * 分页获取当前登录用户创建的用户对话列表
     
 */
    @PostMapping("/my/list/page/vo")
    public BaseResponse<Page<UserAiMessageVO>> listMyUserAiMessageVOByPage(@RequestBody UserAiMessageQueryRequest userAiMessageQueryRequest,
                                                                            HttpServletRequest request) {
        ThrowUtils.throwIf(userAiMessageQueryRequest == null, ErrorCode.PARAMS_ERROR);
        User loginUser = userService.getLoginUser(request);
        userAiMessageQueryRequest.setUserId(loginUser.getId());
        long current = userAiMessageQueryRequest.getCurrent();
        long size = userAiMessageQueryRequest.getPageSize();
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<UserAiMessage> userAiMessagePage = userAiMessageService.page(new Page<>(current, size),
                userAiMessageService.getQueryWrapper(userAiMessageQueryRequest));
        return ResultUtils.success(userAiMessageService.getUserAiMessageVOPage(userAiMessagePage, request));
    }

    /**

     * 编辑用户对话（给用户使用）
     
 */
    @PostMapping("/edit")
    public BaseResponse<Boolean> editUserAiMessage(@RequestBody UserAiMessageEditRequest userAiMessageEditRequest,
                                                   HttpServletRequest request) {
        if (userAiMessageEditRequest == null || userAiMessageEditRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        UserAiMessage userAiMessage = new UserAiMessage();
        BeanUtils.copyProperties(userAiMessageEditRequest, userAiMessage);
        userAiMessageService.validUserAiMessage(userAiMessage, false);
        User loginUser = userService.getLoginUser(request);
        long id = userAiMessageEditRequest.getId();
        UserAiMessage oldUserAiMessage = userAiMessageService.getById(id);
        ThrowUtils.throwIf(oldUserAiMessage == null, ErrorCode.NOT_FOUND_ERROR);
        if (!oldUserAiMessage.getUserId().equals(loginUser.getId()) && !userService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        boolean result = userAiMessageService.updateById(userAiMessage);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }
}
