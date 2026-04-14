package com.xiaobaitiao.springbootinit.model.dto.spot;

import java.io.Serializable;
import java.util.List;

/**

 * 景点批量删除请求
 
 */
public class SpotBatchDeleteRequest implements Serializable {

    /**

     * 景点 id 列表
     
 */
    private List<Long> idList;

    private static final long serialVersionUID = 1L;

    public List<Long> getIdList() {
        return idList;
    }

    public void setIdList(List<Long> idList) {
        this.idList = idList;
    }
}
