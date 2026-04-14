package com.xiaobaitiao.springbootinit.model.vo;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.xiaobaitiao.springbootinit.model.entity.SpotRoute;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**

 * spot route view object
 
 */
public class SpotRouteVO implements Serializable {

    /**

     * id
     
 */
    private Long id;

    /**

     * spot id list
     
 */
    private List<String> spotIdList;

    /**

     * spot name list
     
 */
    private List<String> spotNameList;

    /**

     * distance list
     
 */
    private List<Double> spotDistanceList;

    /**

     * creator id
     
 */
    private Long adminId;

    /**

     * route cover url
     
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

     * logical delete flag
     
 */
    private Integer isDelete;

    private static final long serialVersionUID = 1L;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<String> getSpotIdList() {
        return spotIdList;
    }

    public void setSpotIdList(List<String> spotIdList) {
        this.spotIdList = spotIdList;
    }

    public List<String> getSpotNameList() {
        return spotNameList;
    }

    public void setSpotNameList(List<String> spotNameList) {
        this.spotNameList = spotNameList;
    }

    public List<Double> getSpotDistanceList() {
        return spotDistanceList;
    }

    public void setSpotDistanceList(List<Double> spotDistanceList) {
        this.spotDistanceList = spotDistanceList;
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

    public static SpotRoute voToObj(SpotRouteVO spotRouteVO) {
        if (spotRouteVO == null) {
            return null;
        }
        SpotRoute spotRoute = new SpotRoute();
        BeanUtils.copyProperties(spotRouteVO, spotRoute);
        spotRoute.setSpotIds(JSONUtil.toJsonStr(spotRouteVO.getSpotIdList()));
        return spotRoute;
    }

    public static SpotRouteVO objToVo(SpotRoute spotRoute) {
        if (spotRoute == null) {
            return null;
        }
        SpotRouteVO spotRouteVO = new SpotRouteVO();
        BeanUtils.copyProperties(spotRoute, spotRouteVO);
        spotRouteVO.setSpotIdList(JSONUtil.toList(spotRoute.getSpotIds(), String.class));
        return spotRouteVO;
    }
}
