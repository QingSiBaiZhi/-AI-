package com.xiaobaitiao.springbootinit.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiaobaitiao.springbootinit.model.entity.Spot;
import org.apache.ibatis.annotations.Select;

import java.util.List;


public interface SpotMapper extends BaseMapper<Spot> {
    @Select("SELECT * FROM spot where isDelete = 0 ORDER BY viewNum DESC LIMIT 10")
    List<Spot> selectTop10SpotsByViews();
}




