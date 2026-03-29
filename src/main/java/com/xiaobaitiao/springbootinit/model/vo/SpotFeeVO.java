package com.xiaobaitiao.springbootinit.model.vo;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.xiaobaitiao.springbootinit.model.entity.SpotFee;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 景点门票表视图
 *
 * @author 程序员小白条
 * @from <a href="https://luoye6.github.io/"> 个人博客
 */
public class SpotFeeVO implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 景点id
     */
    private Long spotId;
    /**
     * 景点名
     */
    private String spotName;
    /**
     * 管理员ID
     */
    private Long adminId;

    /**
     * 门票描述
     */
    private String spotFeeDescription;

    /**
     * 门票价格
     */
    private BigDecimal spotFeePrice;

    /**
     * 景点门票数量
     */
    private Integer spotFeeNumber;

    /**
     * 门票可用状态 1可用 0不可用 默认 0
     */
    private Integer spotFeeStatus;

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

    public Long getSpotId() {
        return spotId;
    }

    public void setSpotId(Long spotId) {
        this.spotId = spotId;
    }

    public String getSpotName() {
        return spotName;
    }

    public void setSpotName(String spotName) {
        this.spotName = spotName;
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public String getSpotFeeDescription() {
        return spotFeeDescription;
    }

    public void setSpotFeeDescription(String spotFeeDescription) {
        this.spotFeeDescription = spotFeeDescription;
    }

    public BigDecimal getSpotFeePrice() {
        return spotFeePrice;
    }

    public void setSpotFeePrice(BigDecimal spotFeePrice) {
        this.spotFeePrice = spotFeePrice;
    }

    public Integer getSpotFeeNumber() {
        return spotFeeNumber;
    }

    public void setSpotFeeNumber(Integer spotFeeNumber) {
        this.spotFeeNumber = spotFeeNumber;
    }

    public Integer getSpotFeeStatus() {
        return spotFeeStatus;
    }

    public void setSpotFeeStatus(Integer spotFeeStatus) {
        this.spotFeeStatus = spotFeeStatus;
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
     * @param spotFeeVO
     * @return
     */
    public static SpotFee voToObj(SpotFeeVO spotFeeVO) {
        if (spotFeeVO == null) {
            return null;
        }
        SpotFee spotFee = new SpotFee();
        BeanUtils.copyProperties(spotFeeVO, spotFee);
        return spotFee;
    }

    /**
     * 对象转封装类
     *
     * @param spotFee
     * @return
     */
    public static SpotFeeVO objToVo(SpotFee spotFee) {
        if (spotFee == null) {
            return null;
        }
        SpotFeeVO spotFeeVO = new SpotFeeVO();
        BeanUtils.copyProperties(spotFee, spotFeeVO);
        return spotFeeVO;
    }
}