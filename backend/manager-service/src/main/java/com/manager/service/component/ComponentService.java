package com.manager.service.component;

import com.manager.service.dto.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 看板组件服务接口
 * 提供组件的CRUD和数据查询功能
 */
public interface ComponentService {

    /**
     * 创建组件
     *
     * @param createDTO 创建参数
     * @param userId    用户ID
     * @param operator  操作人
     * @return 创建后的组件信息
     */
    ComponentDTO createComponent(ComponentCreateDTO createDTO, Long userId, String operator);

    /**
     * 获取组件详情
     *
     * @param id     组件ID
     * @param userId 用户ID (用于权限隔离)
     * @return 组件详情
     */
    Optional<ComponentDTO> getComponentById(Long id, Long userId);

    /**
     * 更新组件
     *
     * @param updateDTO 更新参数
     * @param userId    用户ID (用于权限隔离)
     * @param operator  操作人
     * @return 更新后的组件信息
     */
    ComponentDTO updateComponent(ComponentUpdateDTO updateDTO, Long userId, String operator);

    /**
     * 删除组件(逻辑删除)
     *
     * @param id       组件ID
     * @param userId   用户ID (用于权限隔离)
     * @param operator 操作人
     * @return 是否删除成功
     */
    boolean deleteComponent(Long id, Long userId, String operator);

    /**
     * 获取看板的所有组件
     *
     * @param dashboardId 看板ID
     * @param userId      用户ID
     * @return 组件列表
     */
    List<ComponentDTO> listComponentsByDashboard(Long dashboardId, Long userId);

    /**
     * 获取分组的所有组件
     *
     * @param groupId 分组ID
     * @param userId  用户ID
     * @return 组件列表
     */
    List<ComponentDTO> listComponentsByGroup(Long groupId, Long userId);

    /**
     * 批量更新组件位置
     *
     * @param positions  位置信息列表 [{id, positionX, positionY, width, height}]
     * @param userId     用户ID
     * @param operator   操作人
     * @return 是否更新成功
     */
    boolean batchUpdatePositions(List<Map<String, Object>> positions, Long userId, String operator);

    /**
     * 获取组件数据
     * 根据组件的queryConfig查询对应的数据
     *
     * @param id     组件ID
     * @param userId 用户ID
     * @return 组件数据
     */
    Map<String, Object> getComponentData(Long id, Long userId);

    /**
     * 检查用户是否有权限访问该组件
     *
     * @param componentId 组件ID
     * @param userId      用户ID
     * @return 是否有权限
     */
    boolean hasPermission(Long componentId, Long userId);

    /**
     * 复制组件到指定看板
     *
     * @param componentId      源组件ID
     * @param targetDashboardId 目标看板ID
     * @param userId           用户ID
     * @param operator         操作人
     * @return 新组件信息
     */
    ComponentDTO copyComponent(Long componentId, Long targetDashboardId, Long userId, String operator);
}
