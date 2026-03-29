package com.xiaobaitiao.springbootinit.model.dto.postfavour;

import com.xiaobaitiao.springbootinit.common.PageRequest;
import com.xiaobaitiao.springbootinit.model.dto.post.PostQueryRequest;
import java.io.Serializable;

/**
 * 帖子收藏查询请求
 *
 * @author 程序员小白条
 * @from <a href="https://luoye6.github.io/"> 个人博客
 */
public class PostFavourQueryRequest extends PageRequest implements Serializable {

    /**
     * 帖子查询请求
     */
    private PostQueryRequest postQueryRequest;

    /**
     * 用户 id
     */
    private Long userId;

    private static final long serialVersionUID = 1L;

    // Getter and Setter methods
    public PostQueryRequest getPostQueryRequest() {
        return postQueryRequest;
    }

    public void setPostQueryRequest(PostQueryRequest postQueryRequest) {
        this.postQueryRequest = postQueryRequest;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}