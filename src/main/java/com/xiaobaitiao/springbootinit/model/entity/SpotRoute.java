package com.xiaobaitiao.springbootinit.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.util.Date;

/**

 * spot_route table entity
 
 */
@TableName(value = "spot_route")
public class SpotRoute implements Serializable {

    /**

     * id
     
 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**

     * spot id list json
     
 */
    private String spotIds;

    /**

     * creator id
     
 */
    private Long adminId;

    /**

     * route cover
     
 */
    private String spotRouteAvatar;

    /**

     * route name
     
 */
    private String spotRouteName;

    /**

     * route description
     
 */
    private String spotRouteDescription;

    /**

     * create time
     
 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**

     * update time
     
 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**

     * logical delete
     
 */
    @TableLogic
    private Integer isDelete;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSpotIds() {
        return spotIds;
    }

    public void setSpotIds(String spotIds) {
        this.spotIds = spotIds;
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public String getSpotRouteAvatar() {
        return spotRouteAvatar;
    }

    public void setSpotRouteAvatar(String spotRouteAvatar) {
        this.spotRouteAvatar = spotRouteAvatar;
    }

    public String getSpotRouteName() {
        return spotRouteName;
    }

    public void setSpotRouteName(String spotRouteName) {
        this.spotRouteName = spotRouteName;
    }

    public String getSpotRouteDescription() {
        return spotRouteDescription;
    }

    public void setSpotRouteDescription(String spotRouteDescription) {
        this.spotRouteDescription = spotRouteDescription;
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
