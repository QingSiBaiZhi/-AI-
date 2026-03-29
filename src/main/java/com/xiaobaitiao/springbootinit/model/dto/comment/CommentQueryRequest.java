package com.xiaobaitiao.springbootinit.model.dto.comment;

import com.xiaobaitiao.springbootinit.common.PageRequest;

import java.io.Serializable;

/**
 * 查询请求
 *
 * @author <a href="https://github.com/jacffg">码羊</a>
 */
public class CommentQueryRequest extends PageRequest implements Serializable {

    /**
     * 评论 ID
     */
    private Long id;


    /**
     * 面经帖子 ID
     */
    private Long postId;

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 父评论 ID，支持多级嵌套回复
     */
    private Long parentId;
    /**
     * 顶级父 ID，支持多级嵌套回复
     */
    private Long ancestorId;


    private static final long serialVersionUID = 1L;

    // Getter and Setter methods
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public Long getAncestorId() {
        return ancestorId;
    }

    public void setAncestorId(Long ancestorId) {
        this.ancestorId = ancestorId;
    }
}