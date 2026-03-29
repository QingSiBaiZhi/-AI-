package com.xiaobaitiao.springbootinit.model.dto.spot;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 创建景点表请求
 *
 * @author 程序员小白条
 * @from <a href="https://luoye6.github.io/"> 个人博客
 */
@Data
public class SpotAddRequest implements Serializable {

    /**
     * 景点名称
     */
    private String spotName;

    /**
     * 景点所在地
     */
    private String spotLocation;

    /**
     * 景点封面图
     */
    private String spotAvatar;

    /**
     * 景点介绍
     */
    private String spotDescription;

    /**
     * 标签列表
     */
    private List<String> spotTagList;

    private static final long serialVersionUID = 1L;
}