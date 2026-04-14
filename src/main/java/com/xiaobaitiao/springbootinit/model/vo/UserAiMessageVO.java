package com.xiaobaitiao.springbootinit.model.vo;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.xiaobaitiao.springbootinit.model.entity.UserAiMessage;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**

 * 用户对话表视图
 *
 
 */
public class UserAiMessageVO implements Serializable {

    
    private Long id;

    /**

     * 用户输入
     
 */
    private String userInputText;

    /**

     * AI 生成结果
     
 */
    private String aiGenerateText;

    /**

     * 用户ID
     
 */
    private Long userId;

    private String conversationId;

    /**

     * 创建时间
     
 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createTime;

    /**

     * 更新时间
     
 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date updateTime;


    // Getter and Setter methods
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserInputText() {
        return userInputText;
    }

    public void setUserInputText(String userInputText) {
        this.userInputText = userInputText;
    }

    public String getAiGenerateText() {
        return aiGenerateText;
    }

    public void setAiGenerateText(String aiGenerateText) {
        this.aiGenerateText = aiGenerateText;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    private static final long serialVersionUID = 1L;
    /**

     * 封装类转对象
     *
     * @param userAiMessageVO
     * @return
     
 */
    public static UserAiMessage voToObj(UserAiMessageVO userAiMessageVO) {
        if (userAiMessageVO == null) {
            return null;
        }
        UserAiMessage userAiMessage = new UserAiMessage();
        BeanUtils.copyProperties(userAiMessageVO, userAiMessage);
        return userAiMessage;
    }

    /**

     * 对象转封装类
     *
     * @param userAiMessage
     * @return
     
 */
    public static UserAiMessageVO objToVo(UserAiMessage userAiMessage) {
        if (userAiMessage == null) {
            return null;
        }
        UserAiMessageVO userAiMessageVO = new UserAiMessageVO();
        BeanUtils.copyProperties(userAiMessage, userAiMessageVO);
        return userAiMessageVO;
    }
}
