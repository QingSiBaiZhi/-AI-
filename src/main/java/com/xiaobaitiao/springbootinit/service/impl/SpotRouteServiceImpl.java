package com.xiaobaitiao.springbootinit.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiaobaitiao.springbootinit.common.ErrorCode;
import com.xiaobaitiao.springbootinit.constant.CommonConstant;
import com.xiaobaitiao.springbootinit.exception.ThrowUtils;
import com.xiaobaitiao.springbootinit.mapper.SpotRouteMapper;
import com.xiaobaitiao.springbootinit.model.dto.spotRoute.SpotRouteQueryRequest;
import com.xiaobaitiao.springbootinit.model.entity.Spot;
import com.xiaobaitiao.springbootinit.model.entity.SpotRoute;
import com.xiaobaitiao.springbootinit.model.vo.SpotRouteVO;
import com.xiaobaitiao.springbootinit.service.SpotRouteService;
import com.xiaobaitiao.springbootinit.service.SpotService;
import com.xiaobaitiao.springbootinit.utils.PositionUtil;
import com.xiaobaitiao.springbootinit.utils.SqlUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**

 * spot route service implementation
 
 */
@Service
@Slf4j
public class SpotRouteServiceImpl extends ServiceImpl<SpotRouteMapper, SpotRoute> implements SpotRouteService {

    @Resource
    private SpotService spotService;

    @Override
    public void validSpotRoute(SpotRoute spotRoute, boolean add) {
        ThrowUtils.throwIf(spotRoute == null, ErrorCode.PARAMS_ERROR);
        String spotIds = spotRoute.getSpotIds();
        String spotRouteAvatar = spotRoute.getSpotRouteAvatar();
        String spotRouteName = spotRoute.getSpotRouteName();
        String spotRouteDescription = spotRoute.getSpotRouteDescription();
        ThrowUtils.throwIf(StringUtils.isBlank(spotIds), ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(StringUtils.isBlank(spotRouteAvatar), ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(StringUtils.isBlank(spotRouteName), ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(StringUtils.isBlank(spotRouteDescription), ErrorCode.PARAMS_ERROR);
        List<String> spotIdList = JSONUtil.toList(spotIds, String.class);
        ThrowUtils.throwIf(CollUtil.isEmpty(spotIdList), ErrorCode.PARAMS_ERROR);
    }

    @Override
    public QueryWrapper<SpotRoute> getQueryWrapper(SpotRouteQueryRequest spotRouteQueryRequest) {
        QueryWrapper<SpotRoute> queryWrapper = new QueryWrapper<>();
        if (spotRouteQueryRequest == null) {
            return queryWrapper;
        }
        Long id = spotRouteQueryRequest.getId();
        Long adminId = spotRouteQueryRequest.getAdminId();
        List<String> spotIdList = spotRouteQueryRequest.getSpotIdList();
        String spotRouteName = spotRouteQueryRequest.getSpotRouteName();
        String spotRouteDescription = spotRouteQueryRequest.getSpotRouteDescription();
        String sortField = spotRouteQueryRequest.getSortField();
        String sortOrder = spotRouteQueryRequest.getSortOrder();

        queryWrapper.like(StringUtils.isNotBlank(spotRouteName), "spotRouteName", spotRouteName);
        queryWrapper.like(StringUtils.isNotBlank(spotRouteDescription), "spotRouteDescription", spotRouteDescription);

        if (CollUtil.isNotEmpty(spotIdList)) {
            for (String spotId : spotIdList) {
                queryWrapper.like("spotIds", "\"" + spotId + "\"");
            }
        }

        queryWrapper.eq(ObjectUtils.isNotEmpty(id), "id", id);
        queryWrapper.eq(ObjectUtils.isNotEmpty(adminId), "adminId", adminId);

        boolean isAsc = CommonConstant.SORT_ORDER_ASC.equals(sortOrder);
        queryWrapper.orderBy(SqlUtils.validSortField(sortField), isAsc, sortField);
        return queryWrapper;
    }

    @Override
    public SpotRouteVO getSpotRouteVO(SpotRoute spotRoute, HttpServletRequest request) {
        SpotRouteVO spotRouteVO = SpotRouteVO.objToVo(spotRoute);
        fillSpotNamesAndDistances(spotRouteVO);
        return spotRouteVO;
    }

    @Override
    public Page<SpotRouteVO> getSpotRouteVOPage(Page<SpotRoute> spotRoutePage, HttpServletRequest request) {
        List<SpotRoute> spotRouteList = spotRoutePage.getRecords();
        Page<SpotRouteVO> spotRouteVOPage = new Page<>(spotRoutePage.getCurrent(), spotRoutePage.getSize(), spotRoutePage.getTotal());
        if (CollUtil.isEmpty(spotRouteList)) {
            return spotRouteVOPage;
        }
        List<SpotRouteVO> spotRouteVOList = spotRouteList.stream()
                .map(SpotRouteVO::objToVo)
                .peek(this::fillSpotNamesAndDistances)
                .collect(Collectors.toList());
        spotRouteVOPage.setRecords(spotRouteVOList);
        return spotRouteVOPage;
    }

    private void fillSpotNamesAndDistances(SpotRouteVO spotRouteVO) {
        List<String> spotIdList = spotRouteVO.getSpotIdList();
        if (CollUtil.isEmpty(spotIdList)) {
            return;
        }

        List<String> spotNameList = spotIdList.stream()
                .map(spotId -> {
                    Spot spot = spotService.getById(spotId);
                    return spot != null ? spot.getSpotName() : "Unknown Spot";
                })
                .collect(Collectors.toList());
        spotRouteVO.setSpotNameList(spotNameList);

        List<Double> spotDistanceList = new ArrayList<>();
        for (int i = 0; i < spotIdList.size() - 1; i++) {
            String currentSpotId = spotIdList.get(i);
            String nextSpotId = spotIdList.get(i + 1);

            Spot currentSpot = spotService.getById(currentSpotId);
            Spot nextSpot = spotService.getById(nextSpotId);
            if (currentSpot == null || nextSpot == null) {
                spotDistanceList.add(0.0);
                continue;
            }

            double[] currentCoords = parseLocation(currentSpot.getSpotLocation());
            double[] nextCoords = parseLocation(nextSpot.getSpotLocation());
            if (currentCoords == null || nextCoords == null) {
                spotDistanceList.add(0.0);
                continue;
            }

            double distance = PositionUtil.getDistance(
                    currentCoords[1], currentCoords[0],
                    nextCoords[1], nextCoords[0]
            );
            spotDistanceList.add(distance);
        }
        spotRouteVO.setSpotDistanceList(spotDistanceList);
    }

    /**

     * Parse coordinate string to [latitude, longitude].
     * Example: "30.1670° N, 118.0500° E"
     
 */
    private double[] parseLocation(String location) {
        if (StrUtil.isBlank(location)) {
            return null;
        }
        try {
            String[] parts = location.split(",");
            if (parts.length != 2) {
                return null;
            }
            double latitude = parseCoordinate(parts[0].trim());
            double longitude = parseCoordinate(parts[1].trim());
            return new double[]{latitude, longitude};
        } catch (Exception e) {
            return null;
        }
    }

    /**

     * Parse one coordinate value like "30.1670° N".
     
 */
    private double parseCoordinate(String coordinate) {
        if (StrUtil.isBlank(coordinate)) {
            throw new IllegalArgumentException("Coordinate is blank");
        }
        String normalized = coordinate.replace("掳", "°");
        String[] parts = normalized.split("°");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid coordinate format");
        }
        double value = Double.parseDouble(parts[0].trim());
        String direction = parts[1].trim();
        if ("S".equalsIgnoreCase(direction) || "W".equalsIgnoreCase(direction)) {
            value = -value;
        }
        return value;
    }
}
