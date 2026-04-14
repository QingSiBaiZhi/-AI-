package com.xiaobaitiao.springbootinit.model.dto.spot;

import com.baomidou.mybatisplus.annotation.TableField;
import com.xiaobaitiao.springbootinit.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**

 * 景点查询请求封装类
 
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SpotQueryRequest extends PageRequest implements Serializable {

    /**

     * id
     
 */
    private Long id;

    /**

     * id
     
 */
    private Long notId;

    /**

     * 搜索词
     
 */
    private String searchText;

    /**

     * 标题
     
 */
    private String title;

    /**

     * 内容
     
 */
    private String content;

    /**

     * 标签列表
     
 */
    private List<String> tags;

    /**

     * 创建用户 id
     
 */
    private Long userId;

    /**

     * 景点名
     
 */
    private String spotName;

    /**

     * 景点所在地
     
 */
    private String spotLocation;

    /**

     * 景点标签
     
 */
    private String spotTags;

    /**

     * 景点标签列表
     
 */
    @TableField(exist = false)
    private List<String> spotTagList;

    /**

     * 搜索关键词
     
 */
    @TableField(exist = false)
    private String keyword;

    /**

     * 搜索城市
     
 */
    @TableField(exist = false)
    private String city;

    /**

     * 最大导入数量
     
 */
    @TableField(exist = false)
    private Integer maxCount;

    /**

     * adminId
     
 */
    private Long adminId;

    /**

     * 是否具备景点封面图（true=有，false=无）
     
 */
    @TableField(exist = false)
    private Boolean hasAvatar;
    
    private static final long serialVersionUID = 1L;
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getNotId() {
        return notId;
    }
    
    public void setNotId(Long notId) {
        this.notId = notId;
    }
    
    public String getSearchText() {
        return searchText;
    }
    
    public void setSearchText(String searchText) {
        this.searchText = searchText;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public List<String> getTags() {
        return tags;
    }
    
    public void setTags(List<String> tags) {
        this.tags = tags;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getSpotName() {
        return spotName;
    }
    
    public void setSpotName(String spotName) {
        this.spotName = spotName;
    }
    
    public String getSpotLocation() {
        return spotLocation;
    }
    
    public void setSpotLocation(String spotLocation) {
        this.spotLocation = spotLocation;
    }
    
    public String getSpotTags() {
        return spotTags;
    }
    
    public void setSpotTags(String spotTags) {
        this.spotTags = spotTags;
    }
    
    public List<String> getSpotTagList() {
        return spotTagList;
    }
    
    public void setSpotTagList(List<String> spotTagList) {
        this.spotTagList = spotTagList;
    }
    
    public String getKeyword() {
        return keyword;
    }
    
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
    
    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }
    
    public Long getAdminId() {
        return adminId;
    }
    
    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }
    
    public Integer getMaxCount() {
        return maxCount;
    }
    
    public void setMaxCount(Integer maxCount) {
        this.maxCount = maxCount;
    }

    public Boolean getHasAvatar() {
        return hasAvatar;
    }

    public void setHasAvatar(Boolean hasAvatar) {
        this.hasAvatar = hasAvatar;
    }
}
