package com.xiaobaitiao.springbootinit.model.dto.comment;

import java.io.Serializable;

/**
 * 编辑请求
 *
 * @author <a href="https://github.com/jacffg">码羊</a>
 */
public class CommentEditRequest implements Serializable {

    /**
     * 评论 ID
     */
    private Long id;


    /**
     * 评论内容
     */
    private String content;



    private static final long serialVersionUID = 1L;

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
}