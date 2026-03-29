package com.xiaobaitiao.springbootinit.model.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 
 * @TableName comment
 */
public class MyCommentVO implements Serializable {
    /**
     * 评论 ID
     */
    private Long id;

    /**
     * 评论内容
     */
    private String content;


    /**
     * 面经帖子 ID
     */
    private Long postId;
    /**
     * 面经帖子标题
     */
    private String postTitle;
    /**
     * 面经帖子内容
     */
    private String postContent;


    /**
     * 更新时间
     */
    private Date updateTime;

    // Getter and Setter methods
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public String getPostTitle() {
        return postTitle;
    }

    public void setPostTitle(String postTitle) {
        this.postTitle = postTitle;
    }

    public String getPostContent() {
        return postContent;
    }

    public void setPostContent(String postContent) {
        this.postContent = postContent;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}