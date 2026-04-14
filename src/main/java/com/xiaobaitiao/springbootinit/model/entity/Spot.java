package com.xiaobaitiao.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;


@TableName(value ="spot")
public class Spot implements Serializable {
    /**

     * id
     
 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**

     * adminId
     
 */
    private Long adminId;

    /**

     * 景点名
     
 */
    private String spotName;

    /**

     * 景点封面图
     
 */
    private String spotAvatar;

    /**

     * 景点所在地
     
 */
    private String spotLocation;
    /**

     * 景点介绍
     
 */
    private String spotDescription;
    /**

     * 景点标签（JSON字符串数组）
     
 */
    private String spotTags;

    /**

     * 收藏量
     
 */
    private Integer favourNum;

    /**

     * 浏览量
     
 */
    private Integer viewNum;

    /**

     * 景点状态（1开放，0关闭，默认关闭）
     
 */
    private Integer spotStatus;
    
    /**

     * 经度
     
 */
    private Double longitude;
    
    /**

     * 纬度
     
 */
    private Double latitude;
    
    /**

     * 评分
     
 */
    private Double rating;
    
    /**

     * 电话
     
 */
    private String phone;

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

     * 是否删除
     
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

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public String getSpotName() {
        return spotName;
    }

    public void setSpotName(String spotName) {
        this.spotName = spotName;
    }

    public String getSpotAvatar() {
        return spotAvatar;
    }

    public void setSpotAvatar(String spotAvatar) {
        this.spotAvatar = spotAvatar;
    }

    public String getSpotLocation() {
        return spotLocation;
    }

    public void setSpotLocation(String spotLocation) {
        this.spotLocation = spotLocation;
    }

    public String getSpotDescription() {
        return spotDescription;
    }

    public void setSpotDescription(String spotDescription) {
        this.spotDescription = spotDescription;
    }

    public String getSpotTags() {
        return spotTags;
    }

    public void setSpotTags(String spotTags) {
        this.spotTags = spotTags;
    }

    public Integer getFavourNum() {
        return favourNum;
    }

    public void setFavourNum(Integer favourNum) {
        this.favourNum = favourNum;
    }

    public Integer getViewNum() {
        return viewNum;
    }

    public void setViewNum(Integer viewNum) {
        this.viewNum = viewNum;
    }

    public Integer getSpotStatus() {
        return spotStatus;
    }

    public void setSpotStatus(Integer spotStatus) {
        this.spotStatus = spotStatus;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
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