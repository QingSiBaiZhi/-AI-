package com.xiaobaitiao.springbootinit.model.dto.comment;

import java.io.Serializable;

/**
 * 创建请求
 *
 * @author <a href="https://github.com/jacffg">码羊</a>
 */
public class CommentAddRequest implements Serializable {


    /**
     * 面经帖子 ID
     */
    private Long postId;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 父评论 ID，支持多级嵌套回复
     */
    private Long parentId;


    private static final long serialVersionUID = 1L;

    // Getter and Setter methods
    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }
}