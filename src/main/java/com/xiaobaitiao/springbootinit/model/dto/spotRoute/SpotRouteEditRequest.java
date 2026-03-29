package com.xiaobaitiao.springbootinit.model.dto.spotRoute;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 编辑景点路线表请求
 *
 * @author 程序员小白条
 * @from <a href="https://luoye6.github.io/"> 个人博客
 */
public class SpotRouteEditRequest implements Serializable {

    /**
     * id
     */
    private Long id;
    /**
     * adminId
     */
    private Long adminId;
    /**
     * 景点 id（字符串数组，用逗号分割，顺序从前往后)
     */
    private List<String> spotIdList;

    /**
     * 路线封面图
     */
    private String spotRouteAvatar;

    /**
     * 路线描述
     */
    private String spotRouteDescription;



    private static final long serialVersionUID = 1L;

    // Getter and Setter methods
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public List<String> getSpotIdList() {
        return spotIdList;
    }

    public void setSpotIdList(List<String> spotIdList) {
        this.spotIdList = spotIdList;
    }

    public String getSpotRouteAvatar() {
        return spotRouteAvatar;
    }

    public void setSpotRouteAvatar(String spotRouteAvatar) {
        this.spotRouteAvatar = spotRouteAvatar;
    }

    public String getSpotRouteDescription() {
        return spotRouteDescription;
    }

    public void setSpotRouteDescription(String spotRouteDescription) {
        this.spotRouteDescription = spotRouteDescription;
    }
}