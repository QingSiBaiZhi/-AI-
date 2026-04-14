package com.xiaobaitiao.springbootinit.controller;

import com.xiaobaitiao.springbootinit.common.BaseResponse;
import com.xiaobaitiao.springbootinit.common.ResultUtils;
import com.xiaobaitiao.springbootinit.service.AmapService;
import com.xiaobaitiao.springbootinit.service.SpotService;
import com.xiaobaitiao.springbootinit.utils.HaikouSpotImportUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**

 * 海口景点数据导入控制器
 
 */
@RestController
@RequestMapping("/spot-import")
@Api(tags = "景点数据导入接口")
public class SpotImportController {

    private static final Logger log = LoggerFactory.getLogger(SpotImportController.class);

    @Autowired
    private HaikouSpotImportUtil haikouSpotImportUtil;

    @PostMapping("/import-haikou-spots")
    @ApiOperation(value = "导入海口景点数据")
    public BaseResponse<String> importHaikouSpots() {
        try {
            log.info("开始导入海口景点数据...");
            
            // 启动一个新的线程来执行导入任务，避免长时间阻塞
            Thread importThread = new Thread(() -> {
                haikouSpotImportUtil.importHaikouSpots();
            });
            importThread.start();
            
            return ResultUtils.success("海口景点数据导入任务已启动");
        } catch (Exception e) {
            log.error("导入海口景点数据失败", e);
            return ResultUtils.error(500, "导入失败: " + e.getMessage());
        }
    }
}