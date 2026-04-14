package com.xiaobaitiao.springbootinit.model.dto.userAiMessage;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**

 * 创建用户对话表请求
 *
 
 */
public class UserAiMessageAddRequest implements Serializable {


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




    private static final long serialVersionUID = 1L;

    // Getter and Setter methods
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
}
