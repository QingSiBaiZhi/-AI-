package com.xiaobaitiao.springbootinit.model.dto.postfavour;

import java.io.Serializable;

/**
 * 帖子收藏 / 取消收藏请求
 *
 * @author 程序员小白条
 * @from <a href="https://luoye6.github.io/"> 个人博客
 */
public class PostFavourAddRequest implements Serializable {

    /**
     * 帖子 id
     */
    private Long postId;

    private static final long serialVersionUID = 1L;

    // Getter and Setter methods
    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }
}