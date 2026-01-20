package com.manager.service.component;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.manager.common.exception.BusinessException;
import com.manager.common.result.ResultCode;
import com.manager.dao.mapper.DashboardComponentMapper;
import com.manager.dao.mapper.DashboardMapper;
import com.manager.model.entity.Dashboard;
import com.manager.model.entity.DashboardComponent;
import com.manager.service.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 看板组件服务实现类
 * 提供组件的CRUD和数据查询功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ComponentServiceImpl implements ComponentService {

    private final DashboardComponentMapper componentMapper;
    private final DashboardMapper dashboardMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ComponentDTO createComponent(ComponentCreateDTO createDTO, Long userId, String operator) {
        log.info("创建组件, name={}, dashboardId={}, userId={}, operator={}",
                createDTO.getName(), createDTO.getDashboardId(), userId, operator);

        // 验证看板存在且用户有权限
        Dashboard dashboard = dashboardMapper.selectById(createDTO.getDashboardId());
        if (dashboard == null || dashboard.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "看板不存在");
        }
        if (!dashboard.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作此看板");
        }

        // 创建实体
        DashboardComponent component = new DashboardComponent();
        component.setDashboardId(createDTO.getDashboardId());
        component.setGroupId(createDTO.getGroupId());
        component.setName(createDTO.getName());
        component.setType(createDTO.getType());
        component.setConfig(createDTO.getConfig());
        component.setDataSource(createDTO.getDataSource());
        component.setQueryConfig(createDTO.getQueryConfig());
        component.setPositionX(createDTO.getPositionX() != null ? createDTO.getPositionX() : 0);
        component.setPositionY(createDTO.getPositionY() != null ? createDTO.getPositionY() : 0);
        component.setWidth(createDTO.getWidth() != null ? createDTO.getWidth() : 6);
        component.setHeight(createDTO.getHeight() != null ? createDTO.getHeight() : 4);
        component.setSortOrder(createDTO.getSortOrder() != null ? createDTO.getSortOrder() : 0);
        component.setStatus(1); // 默认启用
        component.setCreatedBy(operator);
        component.setUpdatedBy(operator);
        component.setCreatedAt(LocalDateTime.now());
        component.setUpdatedAt(LocalDateTime.now());
        component.setDeleted(0);

        // 保存到数据库
        componentMapper.insert(component);

        log.info("组件创建成功, id={}", component.getId());
        return convertToDTO(component);
    }

    @Override
    public Optional<ComponentDTO> getComponentById(Long id, Long userId) {
        log.debug("获取组件详情, id={}, userId={}", id, userId);

        DashboardComponent component = componentMapper.selectById(id);
        if (component == null || component.getDeleted() == 1) {
            return Optional.empty();
        }

        // 通过关联的看板进行权限隔离检查
        Dashboard dashboard = dashboardMapper.selectById(component.getDashboardId());
        if (dashboard == null || dashboard.getDeleted() == 1 || !dashboard.getUserId().equals(userId)) {
            log.warn("用户无权访问此组件, componentId={}, userId={}", id, userId);
            return Optional.empty();
        }

        return Optional.of(convertToDTO(component));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ComponentDTO updateComponent(ComponentUpdateDTO updateDTO, Long userId, String operator) {
        log.info("更新组件, id={}, userId={}, operator={}", updateDTO.getId(), userId, operator);

        DashboardComponent component = componentMapper.selectById(updateDTO.getId());
        if (component == null || component.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "组件不存在");
        }

        // 通过关联的看板进行权限隔离检查
        Dashboard dashboard = dashboardMapper.selectById(component.getDashboardId());
        if (dashboard == null || dashboard.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "看板不存在");
        }
        if (!dashboard.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作此组件");
        }

        // 更新字段
        if (updateDTO.getGroupId() != null) {
            component.setGroupId(updateDTO.getGroupId());
        }
        if (StringUtils.hasText(updateDTO.getName())) {
            component.setName(updateDTO.getName());
        }
        if (StringUtils.hasText(updateDTO.getType())) {
            component.setType(updateDTO.getType());
        }
        if (updateDTO.getConfig() != null) {
            component.setConfig(updateDTO.getConfig());
        }
        if (updateDTO.getDataSource() != null) {
            component.setDataSource(updateDTO.getDataSource());
        }
        if (updateDTO.getQueryConfig() != null) {
            component.setQueryConfig(updateDTO.getQueryConfig());
        }
        if (updateDTO.getPositionX() != null) {
            component.setPositionX(updateDTO.getPositionX());
        }
        if (updateDTO.getPositionY() != null) {
            component.setPositionY(updateDTO.getPositionY());
        }
        if (updateDTO.getWidth() != null) {
            component.setWidth(updateDTO.getWidth());
        }
        if (updateDTO.getHeight() != null) {
            component.setHeight(updateDTO.getHeight());
        }
        if (updateDTO.getStatus() != null) {
            component.setStatus(updateDTO.getStatus());
        }
        if (updateDTO.getSortOrder() != null) {
            component.setSortOrder(updateDTO.getSortOrder());
        }
        component.setUpdatedBy(operator);
        component.setUpdatedAt(LocalDateTime.now());

        componentMapper.updateById(component);

        log.info("组件更新成功, id={}", component.getId());
        return convertToDTO(component);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteComponent(Long id, Long userId, String operator) {
        log.info("删除组件, id={}, userId={}, operator={}", id, userId, operator);

        DashboardComponent component = componentMapper.selectById(id);
        if (component == null || component.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "组件不存在");
        }

        // 通过关联的看板进行权限隔离检查
        Dashboard dashboard = dashboardMapper.selectById(component.getDashboardId());
        if (dashboard == null || dashboard.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "看板不存在");
        }
        if (!dashboard.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作此组件");
        }

        // 逻辑删除
        LambdaUpdateWrapper<DashboardComponent> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(DashboardComponent::getId, id)
                .set(DashboardComponent::getDeleted, 1)
                .set(DashboardComponent::getUpdatedBy, operator)
                .set(DashboardComponent::getUpdatedAt, LocalDateTime.now());
        componentMapper.update(null, updateWrapper);

        log.info("组件删除成功, id={}", id);
        return true;
    }

    @Override
    public List<ComponentDTO> listComponentsByDashboard(Long dashboardId, Long userId) {
        log.debug("获取看板组件列表, dashboardId={}, userId={}", dashboardId, userId);

        // 验证看板存在且用户有权限
        Dashboard dashboard = dashboardMapper.selectById(dashboardId);
        if (dashboard == null || dashboard.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "看板不存在");
        }
        if (!dashboard.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权访问此看板");
        }

        List<DashboardComponent> components = componentMapper.selectList(
                new LambdaQueryWrapper<DashboardComponent>()
                        .eq(DashboardComponent::getDashboardId, dashboardId)
                        .eq(DashboardComponent::getDeleted, 0)
                        .orderByAsc(DashboardComponent::getSortOrder)
        );

        return components.stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    public List<ComponentDTO> listComponentsByGroup(Long groupId, Long userId) {
        log.debug("获取分组组件列表, groupId={}, userId={}", groupId, userId);

        List<DashboardComponent> components = componentMapper.selectList(
                new LambdaQueryWrapper<DashboardComponent>()
                        .eq(DashboardComponent::getGroupId, groupId)
                        .eq(DashboardComponent::getDeleted, 0)
                        .orderByAsc(DashboardComponent::getSortOrder)
        );

        // 如果没有组件，直接返回空列表
        if (components.isEmpty()) {
            return List.of();
        }

        // 验证用户权限（通过第一个组件的看板ID）
        Long dashboardId = components.get(0).getDashboardId();
        Dashboard dashboard = dashboardMapper.selectById(dashboardId);
        if (dashboard == null || dashboard.getDeleted() == 1 || !dashboard.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权访问此分组");
        }

        return components.stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdatePositions(List<Map<String, Object>> positions, Long userId, String operator) {
        log.info("批量更新组件位置, count={}, userId={}, operator={}", positions.size(), userId, operator);

        if (positions.isEmpty()) {
            return true;
        }

        LocalDateTime now = LocalDateTime.now();

        for (Map<String, Object> pos : positions) {
            Long id = ((Number) pos.get("id")).longValue();

            // 验证组件存在且用户有权限
            DashboardComponent component = componentMapper.selectById(id);
            if (component == null || component.getDeleted() == 1) {
                log.warn("组件不存在, id={}", id);
                continue;
            }

            Dashboard dashboard = dashboardMapper.selectById(component.getDashboardId());
            if (dashboard == null || dashboard.getDeleted() == 1 || !dashboard.getUserId().equals(userId)) {
                log.warn("用户无权更新此组件位置, id={}, userId={}", id, userId);
                continue;
            }

            // 更新位置
            LambdaUpdateWrapper<DashboardComponent> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(DashboardComponent::getId, id);

            if (pos.containsKey("positionX")) {
                updateWrapper.set(DashboardComponent::getPositionX, ((Number) pos.get("positionX")).intValue());
            }
            if (pos.containsKey("positionY")) {
                updateWrapper.set(DashboardComponent::getPositionY, ((Number) pos.get("positionY")).intValue());
            }
            if (pos.containsKey("width")) {
                updateWrapper.set(DashboardComponent::getWidth, ((Number) pos.get("width")).intValue());
            }
            if (pos.containsKey("height")) {
                updateWrapper.set(DashboardComponent::getHeight, ((Number) pos.get("height")).intValue());
            }

            updateWrapper.set(DashboardComponent::getUpdatedBy, operator)
                    .set(DashboardComponent::getUpdatedAt, now);

            componentMapper.update(null, updateWrapper);
        }

        log.info("批量更新组件位置成功");
        return true;
    }

    @Override
    public Map<String, Object> getComponentData(Long id, Long userId) {
        log.debug("获取组件数据, id={}, userId={}", id, userId);

        DashboardComponent component = componentMapper.selectById(id);
        if (component == null || component.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "组件不存在");
        }

        // 通过关联的看板进行权限隔离检查
        Dashboard dashboard = dashboardMapper.selectById(component.getDashboardId());
        if (dashboard == null || dashboard.getDeleted() == 1 || !dashboard.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权访问此组件数据");
        }

        // 根据queryConfig查询数据
        Map<String, Object> queryConfig = component.getQueryConfig();
        if (queryConfig == null || queryConfig.isEmpty()) {
            return Collections.emptyMap();
        }

        // TODO: 根据queryConfig调用对应的数据服务获取实际数据
        // 这里返回mock数据结构，实际实现需要根据组件类型和queryConfig查询数据
        Map<String, Object> result = new HashMap<>();
        result.put("componentId", id);
        result.put("componentType", component.getType());
        result.put("queryConfig", queryConfig);
        result.put("data", generateMockData(component.getType()));

        return result;
    }

    @Override
    public boolean hasPermission(Long componentId, Long userId) {
        log.debug("检查用户权限, componentId={}, userId={}", componentId, userId);

        DashboardComponent component = componentMapper.selectById(componentId);
        if (component == null || component.getDeleted() == 1) {
            return false;
        }

        Dashboard dashboard = dashboardMapper.selectById(component.getDashboardId());
        if (dashboard == null || dashboard.getDeleted() == 1) {
            return false;
        }

        return dashboard.getUserId().equals(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ComponentDTO copyComponent(Long componentId, Long targetDashboardId, Long userId, String operator) {
        log.info("复制组件, componentId={}, targetDashboardId={}, userId={}, operator={}",
                componentId, targetDashboardId, userId, operator);

        // 验证源组件存在且用户有权限
        DashboardComponent sourceComponent = componentMapper.selectById(componentId);
        if (sourceComponent == null || sourceComponent.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "源组件不存在");
        }

        Dashboard sourceDashboard = dashboardMapper.selectById(sourceComponent.getDashboardId());
        if (sourceDashboard == null || sourceDashboard.getDeleted() == 1 || !sourceDashboard.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权访问源组件");
        }

        // 验证目标看板存在且用户有权限
        Dashboard targetDashboard = dashboardMapper.selectById(targetDashboardId);
        if (targetDashboard == null || targetDashboard.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "目标看板不存在");
        }
        if (!targetDashboard.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作目标看板");
        }

        // 创建新组件
        DashboardComponent newComponent = new DashboardComponent();
        BeanUtils.copyProperties(sourceComponent, newComponent, "id", "createdAt", "updatedAt", "createdBy", "updatedBy");
        newComponent.setDashboardId(targetDashboardId);
        newComponent.setGroupId(null); // 复制到新看板时清除分组
        newComponent.setName(sourceComponent.getName() + " (副本)");
        newComponent.setCreatedBy(operator);
        newComponent.setUpdatedBy(operator);
        newComponent.setCreatedAt(LocalDateTime.now());
        newComponent.setUpdatedAt(LocalDateTime.now());

        componentMapper.insert(newComponent);

        log.info("组件复制成功, sourceId={}, newId={}", componentId, newComponent.getId());
        return convertToDTO(newComponent);
    }

    /**
     * 将实体转换为DTO
     */
    private ComponentDTO convertToDTO(DashboardComponent component) {
        ComponentDTO dto = new ComponentDTO();
        BeanUtils.copyProperties(component, dto);
        return dto;
    }

    /**
     * 生成mock数据（临时实现）
     */
    private Object generateMockData(String componentType) {
        return switch (componentType) {
            case "line_chart", "bar_chart" -> List.of(
                    Map.of("date", "2024-01-01", "value", 1200),
                    Map.of("date", "2024-01-02", "value", 1350),
                    Map.of("date", "2024-01-03", "value", 1100),
                    Map.of("date", "2024-01-04", "value", 1450),
                    Map.of("date", "2024-01-05", "value", 1300)
            );
            case "pie_chart" -> List.of(
                    Map.of("name", "分类A", "value", 335),
                    Map.of("name", "分类B", "value", 310),
                    Map.of("name", "分类C", "value", 234),
                    Map.of("name", "分类D", "value", 135)
            );
            case "metric_card" -> Map.of("value", 12580, "unit", "元", "trend", 5.2);
            case "table" -> List.of(
                    Map.of("name", "商品A", "sales", 1200, "profit", 360),
                    Map.of("name", "商品B", "sales", 980, "profit", 294),
                    Map.of("name", "商品C", "sales", 1560, "profit", 468)
            );
            default -> Collections.emptyMap();
        };
    }
}
