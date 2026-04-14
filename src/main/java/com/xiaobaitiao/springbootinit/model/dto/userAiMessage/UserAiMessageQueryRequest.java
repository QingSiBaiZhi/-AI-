package com.xiaobaitiao.springbootinit.model.dto.userAiMessage;

import com.xiaobaitiao.springbootinit.common.PageRequest;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**

 * 查询用户对话表请求
 *
 
 */
public class UserAiMessageQueryRequest extends PageRequest implements Serializable {

    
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
    private Date createTime;

    /**

     * 更新时间
     
 */
    private Date updateTime;


    private static final long serialVersionUID = 1L;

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
}
