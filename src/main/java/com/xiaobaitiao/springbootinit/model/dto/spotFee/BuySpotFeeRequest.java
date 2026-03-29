package com.xiaobaitiao.springbootinit.model.dto.spotFee;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 购买景点门票表请求
 *
 * @author 程序员小白条
 * @from <a href="https://luoye6.github.io/"> 个人博客
 */
public class BuySpotFeeRequest implements Serializable {
    /**
     * 景点门票 ID
     */
    private Long spotFeeId;

    /**
     * 联系人
     */
    private String userName;

    /**
     * 联系电话
     */
    private String userPhone;

    /**
     * 支付金额
     */
    private BigDecimal paymentAmount;

    /**
     * 支付状态（1已支付，0未支付）默认0
     */
    private Integer payStatus;

    /**
     * 购买门票的数量
     */
    private Integer spotFeeQuantity;
    private static final long serialVersionUID = 1L;

    // Getter and Setter methods
    public Long getSpotFeeId() {
        return spotFeeId;
    }

    public void setSpotFeeId(Long spotFeeId) {
        this.spotFeeId = spotFeeId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserPhone() {
        return userPhone;
    }

    public void setUserPhone(String userPhone) {
        this.userPhone = userPhone;
    }

    public BigDecimal getPaymentAmount() {
        return paymentAmount;
    }

    public void setPaymentAmount(BigDecimal paymentAmount) {
        this.paymentAmount = paymentAmount;
    }

    public Integer getPayStatus() {
        return payStatus;
    }

    public void setPayStatus(Integer payStatus) {
        this.payStatus = payStatus;
    }

    public Integer getSpotFeeQuantity() {
        return spotFeeQuantity;
    }

    public void setSpotFeeQuantity(Integer spotFeeQuantity) {
        this.spotFeeQuantity = spotFeeQuantity;
    }
}