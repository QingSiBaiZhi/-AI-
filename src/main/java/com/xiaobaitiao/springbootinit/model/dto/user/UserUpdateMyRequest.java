package com.xiaobaitiao.springbootinit.model.dto.user;

import java.io.Serializable;

/**

 * 用户更新个人信息请求
 *
 
 */
public class UserUpdateMyRequest implements Serializable {

    /**

     * 用户昵称
     
 */
    private String userName;

    /**

     * 用户头像
     
 */
    private String userAvatar;

    /**

     * 简介
     
 */
    private String userProfile;
    /**

     * 联系方式
     
 */
    private String userPhone;
    private static final long serialVersionUID = 1L;

    // Getter and Setter methods
    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserAvatar() {
        return userAvatar;
    }

    public void setUserAvatar(String userAvatar) {
        this.userAvatar = userAvatar;
    }

    public String getUserProfile() {
        return userProfile;
    }

    public void setUserProfile(String userProfile) {
        this.userProfile = userProfile;
    }

    public String getUserPhone() {
        return userPhone;
    }

    public void setUserPhone(String userPhone) {
        this.userPhone = userPhone;
    }
}