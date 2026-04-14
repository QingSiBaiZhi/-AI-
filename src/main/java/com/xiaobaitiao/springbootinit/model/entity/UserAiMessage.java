package com.xiaobaitiao.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;


@TableName(value ="user_ai_message")
public class UserAiMessage implements Serializable {
    
    @TableId(type= IdType.ASSIGN_ID)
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

    /**

     * 逻辑删除
     
 */
    @TableLogic
    private Integer isDelete;

    @TableField(exist = false)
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

    public Integer getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(Integer isDelete) {
        this.isDelete = isDelete;
    }
}
