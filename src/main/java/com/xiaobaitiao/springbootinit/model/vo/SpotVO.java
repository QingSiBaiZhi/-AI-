package com.xiaobaitiao.springbootinit.model.vo;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.xiaobaitiao.springbootinit.model.entity.Spot;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 景点表视图
 *
 * @author 程序员小白条
 * @from <a href="https://luoye6.github.io/"> 个人博客
 */
public class SpotVO implements Serializable {

    /**
     * id
     */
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
    private List<String> spotTagList;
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
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date updateTime;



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

    public List<String> getSpotTagList() {
        return spotTagList;
    }

    public void setSpotTagList(List<String> spotTagList) {
        this.spotTagList = spotTagList;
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

    /**
     * 封装类转对象
     *
     * @param spotVO
     * @return
     */
    public static Spot voToObj(SpotVO spotVO) {
        if (spotVO == null) {
            return null;
        }
        Spot spot = new Spot();
        BeanUtils.copyProperties(spotVO, spot);
        List<String> tagList = spotVO.getSpotTagList();
        spot.setSpotTags(JSONUtil.toJsonStr(tagList));
        return spot;
    }

    /**
     * 对象转封装类
     *
     * @param spot
     * @return
     */
    public static SpotVO objToVo(Spot spot) {
        if (spot == null) {
            return null;
        }
        SpotVO spotVO = new SpotVO();
        BeanUtils.copyProperties(spot, spotVO);
        String spotTags = spot.getSpotTags();
        if (spotTags != null && !spotTags.isEmpty()) {
            // 如果是 JSON 数组格式
            if (spotTags.startsWith("[")) {
                spotVO.setSpotTagList(JSONUtil.toList(spotTags, String.class));
            } else {
                // 如果是分号分隔的字符串格式
                String[] tags = spotTags.split(";");
                spotVO.setSpotTagList(java.util.Arrays.asList(tags));
            }
        }
        return spotVO;
    }
}