package com.xiaobaitiao.springbootinit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiaobaitiao.springbootinit.model.entity.Post;
import com.xiaobaitiao.springbootinit.model.entity.SpotFee;

import java.util.Date;
import java.util.List;


public interface SpotFeeMapper extends BaseMapper<SpotFee> {
    /**

     * 根据 ID 查询门票信息并加锁
     
 */
     SpotFee selectByIdWithLock(Long id);
}




