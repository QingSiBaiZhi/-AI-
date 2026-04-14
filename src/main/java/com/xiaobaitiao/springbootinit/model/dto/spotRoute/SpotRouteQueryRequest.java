package com.xiaobaitiao.springbootinit.model.dto.spotRoute;

import com.xiaobaitiao.springbootinit.common.PageRequest;

import java.io.Serializable;
import java.util.List;

/**

 * query spot route request
 
 */
public class SpotRouteQueryRequest extends PageRequest implements Serializable {

    /**

     * id
     
 */
    private Long id;

    /**

     * creator id
     
 */
    private Long adminId;

    /**

     * spot ids
     
 */
    private List<String> spotIdList;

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

    private static final long serialVersionUID = 1L;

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
}
