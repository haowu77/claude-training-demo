package com.manager.service.dashboard;

import com.manager.service.dto.*;

import java.util.List;
import java.util.Optional;

/**
 * 看板服务接口
 * BE-301: 看板CRUD服务
 * BE-302: 看板布局存储
 * BE-305: 用户看板关联
 */
public interface DashboardService {

    /**
     * 创建看板
     *
     * @param createDTO 创建参数
     * @param userId    用户ID
     * @param operator  操作人
     * @return 创建后的看板信息
     */
    DashboardDTO createDashboard(DashboardCreateDTO createDTO, Long userId, String operator);

    /**
     * 获取看板详情
     *
     * @param id     看板ID
     * @param userId 用户ID (用于权限隔离)
     * @return 看板详情
     */
    Optional<DashboardDTO> getDashboardById(Long id, Long userId);

    /**
     * 获取看板详情(包含分组和组件)
     *
     * @param id     看板ID
     * @param userId 用户ID (用于权限隔离)
     * @return 看板完整详情
     */
    Optional<DashboardDTO> getDashboardWithDetails(Long id, Long userId);

    /**
     * 更新看板
     *
     * @param updateDTO 更新参数
     * @param userId    用户ID (用于权限隔离)
     * @param operator  操作人
     * @return 更新后的看板信息
     */
    DashboardDTO updateDashboard(DashboardUpdateDTO updateDTO, Long userId, String operator);

    /**
     * 删除看板(逻辑删除)
     *
     * @param id       看板ID
     * @param userId   用户ID (用于权限隔离)
     * @param operator 操作人
     * @return 是否删除成功
     */
    boolean deleteDashboard(Long id, Long userId, String operator);

    /**
     * 获取用户的看板列表
     *
     * @param userId 用户ID
     * @return 看板列表
     */
    List<DashboardDTO> listDashboards(Long userId);

    /**
     * 获取用户的看板列表(带分页)
     *
     * @param userId   用户ID
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageDTO<DashboardDTO> listDashboardsPage(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取用户看板数量
     *
     * @param userId 用户ID
     * @return 看板数量
     */
    long countDashboards(Long userId);

    /**
     * 检查用户是否有权限访问该看板
     *
     * @param dashboardId 看板ID
     * @param userId      用户ID
     * @return 是否有权限
     */
    boolean hasPermission(Long dashboardId, Long userId);

    /**
     * 更新看板布局配置
     *
     * @param id           看板ID
     * @param layoutConfig 布局配置JSON
     * @param userId       用户ID
     * @param operator     操作人
     * @return 更新后的看板信息
     */
    DashboardDTO updateLayoutConfig(Long id, java.util.Map<String, Object> layoutConfig, Long userId, String operator);
}
