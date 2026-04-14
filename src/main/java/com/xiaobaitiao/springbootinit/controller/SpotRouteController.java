package com.xiaobaitiao.springbootinit.controller;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiaobaitiao.springbootinit.annotation.AuthCheck;
import com.xiaobaitiao.springbootinit.common.BaseResponse;
import com.xiaobaitiao.springbootinit.common.DeleteRequest;
import com.xiaobaitiao.springbootinit.common.ErrorCode;
import com.xiaobaitiao.springbootinit.common.ResultUtils;
import com.xiaobaitiao.springbootinit.constant.UserConstant;
import com.xiaobaitiao.springbootinit.exception.BusinessException;
import com.xiaobaitiao.springbootinit.exception.ThrowUtils;
import com.xiaobaitiao.springbootinit.model.dto.spotRoute.SpotRouteAddRequest;
import com.xiaobaitiao.springbootinit.model.dto.spotRoute.SpotRouteQueryRequest;
import com.xiaobaitiao.springbootinit.model.dto.spotRoute.SpotRouteUpdateRequest;
import com.xiaobaitiao.springbootinit.model.entity.SpotRoute;
import com.xiaobaitiao.springbootinit.model.entity.User;
import com.xiaobaitiao.springbootinit.model.vo.SpotRouteVO;
import com.xiaobaitiao.springbootinit.service.SpotRouteService;
import com.xiaobaitiao.springbootinit.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**

 * 景点路线接口
 
 */
@RestController
@RequestMapping("/spotRoute")
@Slf4j
public class SpotRouteController {

    @Resource
    private SpotRouteService spotRouteService;

    @Resource
    private UserService userService;

    /**

     * 管理员创建景点路线
     
 */
    @PostMapping("/add")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Long> addSpotRoute(@RequestBody SpotRouteAddRequest spotRouteAddRequest,
                                           HttpServletRequest request) {
        return ResultUtils.success(createSpotRoute(spotRouteAddRequest, request));
    }

    /**

     * 用户分享景点路线
     
 */
    @PostMapping("/share/add")
    public BaseResponse<Long> addSharedSpotRoute(@RequestBody SpotRouteAddRequest spotRouteAddRequest,
                                                 HttpServletRequest request) {
        return ResultUtils.success(createSpotRoute(spotRouteAddRequest, request));
    }

    /**

     * 删除景点路线
     
 */
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteSpotRoute(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        long id = deleteRequest.getId();
        SpotRoute oldSpotRoute = spotRouteService.getById(id);
        ThrowUtils.throwIf(oldSpotRoute == null, ErrorCode.NOT_FOUND_ERROR);
        if (!userService.isAdmin(request)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        boolean result = spotRouteService.removeById(id);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

    /**

     * 更新景点路线（仅管理员可用）
     
 */
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateSpotRoute(@RequestBody SpotRouteUpdateRequest spotRouteUpdateRequest) {
        if (spotRouteUpdateRequest == null || spotRouteUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        SpotRoute spotRoute = new SpotRoute();
        BeanUtils.copyProperties(spotRouteUpdateRequest, spotRoute);
        List<String> tags = spotRouteUpdateRequest.getSpotIdList();
        if (tags != null) {
            spotRoute.setSpotIds(JSONUtil.toJsonStr(tags));
        }
        spotRouteService.validSpotRoute(spotRoute, false);
        long id = spotRouteUpdateRequest.getId();
        SpotRoute oldSpotRoute = spotRouteService.getById(id);
        ThrowUtils.throwIf(oldSpotRoute == null, ErrorCode.NOT_FOUND_ERROR);
        boolean result = spotRouteService.updateById(spotRoute);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(true);
    }

    /**

     * 根据 id 获取景点路线（封装类）
     
 */
    @GetMapping("/get/vo")
    public BaseResponse<SpotRouteVO> getSpotRouteVOById(long id, HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        SpotRoute spotRoute = spotRouteService.getById(id);
        ThrowUtils.throwIf(spotRoute == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(spotRouteService.getSpotRouteVO(spotRoute, request));
    }

    /**

     * 分页获取景点路线列表（仅管理员可用）
     
 */
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<SpotRoute>> listSpotRouteByPage(@RequestBody SpotRouteQueryRequest spotRouteQueryRequest) {
        long current = spotRouteQueryRequest.getCurrent();
        long size = spotRouteQueryRequest.getPageSize();
        Page<SpotRoute> spotRoutePage = spotRouteService.page(new Page<>(current, size),
                spotRouteService.getQueryWrapper(spotRouteQueryRequest));
        return ResultUtils.success(spotRoutePage);
    }

    /**

     * 分页获取景点路线列表（封装类）
     
 */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<SpotRouteVO>> listSpotRouteVOByPage(@RequestBody SpotRouteQueryRequest spotRouteQueryRequest,
                                                                 HttpServletRequest request) {
        long current = spotRouteQueryRequest.getCurrent();
        long size = spotRouteQueryRequest.getPageSize();
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<SpotRoute> spotRoutePage = spotRouteService.page(new Page<>(current, size),
                spotRouteService.getQueryWrapper(spotRouteQueryRequest));
        return ResultUtils.success(spotRouteService.getSpotRouteVOPage(spotRoutePage, request));
    }

    /**

     * 分页获取当前登录用户创建的路线
     
 */
    @PostMapping("/my/list/page/vo")
    public BaseResponse<Page<SpotRouteVO>> listMySpotRouteVOByPage(@RequestBody SpotRouteQueryRequest spotRouteQueryRequest,
                                                                   HttpServletRequest request) {
        ThrowUtils.throwIf(spotRouteQueryRequest == null, ErrorCode.PARAMS_ERROR);
        User loginUser = userService.getLoginUser(request);
        spotRouteQueryRequest.setAdminId(loginUser.getId());
        long current = spotRouteQueryRequest.getCurrent();
        long size = spotRouteQueryRequest.getPageSize();
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<SpotRoute> spotRoutePage = spotRouteService.page(new Page<>(current, size),
                spotRouteService.getQueryWrapper(spotRouteQueryRequest));
        return ResultUtils.success(spotRouteService.getSpotRouteVOPage(spotRoutePage, request));
    }

    /**

     * 路线创建公共逻辑：管理员与普通用户共享。
     
 */
    private long createSpotRoute(SpotRouteAddRequest spotRouteAddRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(spotRouteAddRequest == null, ErrorCode.PARAMS_ERROR);
        SpotRoute spotRoute = new SpotRoute();
        BeanUtils.copyProperties(spotRouteAddRequest, spotRoute);
        List<String> tags = spotRouteAddRequest.getSpotIdList();
        if (tags != null) {
            spotRoute.setSpotIds(JSONUtil.toJsonStr(tags));
        }
        spotRouteService.validSpotRoute(spotRoute, true);
        User loginUser = userService.getLoginUser(request);
        spotRoute.setAdminId(loginUser.getId());
        boolean result = spotRouteService.save(spotRoute);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return spotRoute.getId();
    }
}
