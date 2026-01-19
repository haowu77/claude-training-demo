package com.manager.service.dashboard;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.manager.common.exception.BusinessException;
import com.manager.common.result.ResultCode;
import com.manager.dao.mapper.DashboardComponentMapper;
import com.manager.dao.mapper.DashboardGroupMapper;
import com.manager.dao.mapper.DashboardMapper;
import com.manager.model.entity.Dashboard;
import com.manager.model.entity.DashboardComponent;
import com.manager.model.entity.DashboardGroup;
import com.manager.service.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 看板服务实现类
 * BE-301: 看板CRUD服务
 * BE-302: 看板布局存储 (使用MySQL JSON类型)
 * BE-305: 用户看板关联 (权限隔离)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final DashboardMapper dashboardMapper;
    private final DashboardGroupMapper dashboardGroupMapper;
    private final DashboardComponentMapper dashboardComponentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DashboardDTO createDashboard(DashboardCreateDTO createDTO, Long userId, String operator) {
        log.info("创建看板, name={}, userId={}, operator={}", createDTO.getName(), userId, operator);

        // 创建实体
        Dashboard dashboard = new Dashboard();
        dashboard.setName(createDTO.getName());
        dashboard.setDescription(createDTO.getDescription());
        dashboard.setLayoutConfig(createDTO.getLayoutConfig());
        dashboard.setSortOrder(createDTO.getSortOrder() != null ? createDTO.getSortOrder() : 0);
        dashboard.setStatus(1); // 默认启用
        dashboard.setUserId(userId);
        dashboard.setCreatedBy(operator);
        dashboard.setUpdatedBy(operator);
        dashboard.setCreatedAt(LocalDateTime.now());
        dashboard.setUpdatedAt(LocalDateTime.now());
        dashboard.setDeleted(0);

        // 保存到数据库
        dashboardMapper.insert(dashboard);

        log.info("看板创建成功, id={}", dashboard.getId());
        return convertToDTO(dashboard);
    }

    @Override
    public Optional<DashboardDTO> getDashboardById(Long id, Long userId) {
        log.debug("获取看板详情, id={}, userId={}", id, userId);

        Dashboard dashboard = dashboardMapper.selectById(id);
        if (dashboard == null || dashboard.getDeleted() == 1) {
            return Optional.empty();
        }

        // 权限隔离检查
        if (!dashboard.getUserId().equals(userId)) {
            log.warn("用户无权访问此看板, dashboardId={}, dashboardUserId={}, requestUserId={}",
                    id, dashboard.getUserId(), userId);
            return Optional.empty();
        }

        return Optional.of(convertToDTO(dashboard));
    }

    @Override
    public Optional<DashboardDTO> getDashboardWithDetails(Long id, Long userId) {
        log.debug("获取看板完整详情, id={}, userId={}", id, userId);

        Optional<DashboardDTO> dashboardOpt = getDashboardById(id, userId);
        if (dashboardOpt.isEmpty()) {
            return Optional.empty();
        }

        DashboardDTO dashboard = dashboardOpt.get();

        // 获取分组列表
        List<DashboardGroup> groups = dashboardGroupMapper.selectList(
                new LambdaQueryWrapper<DashboardGroup>()
                        .eq(DashboardGroup::getDashboardId, id)
                        .eq(DashboardGroup::getDeleted, 0)
                        .orderByAsc(DashboardGroup::getSortOrder)
        );

        // 获取组件列表
        List<DashboardComponent> components = dashboardComponentMapper.selectList(
                new LambdaQueryWrapper<DashboardComponent>()
                        .eq(DashboardComponent::getDashboardId, id)
                        .eq(DashboardComponent::getDeleted, 0)
                        .orderByAsc(DashboardComponent::getSortOrder)
        );

        // 转换分组DTO
        List<GroupDTO> groupDTOs = groups.stream()
                .map(this::convertGroupToDTO)
                .toList();

        // 转换组件DTO
        List<ComponentDTO> componentDTOs = components.stream()
                .map(this::convertComponentToDTO)
                .toList();

        // 将组件分配到对应的分组
        Map<Long, List<ComponentDTO>> componentsByGroup = componentDTOs.stream()
                .filter(c -> c.getGroupId() != null)
                .collect(Collectors.groupingBy(ComponentDTO::getGroupId));

        for (GroupDTO group : groupDTOs) {
            group.setComponents(componentsByGroup.getOrDefault(group.getId(), new ArrayList<>()));
        }

        // 设置未分组的组件
        List<ComponentDTO> ungroupedComponents = componentDTOs.stream()
                .filter(c -> c.getGroupId() == null)
                .toList();

        dashboard.setGroups(groupDTOs);
        dashboard.setComponents(ungroupedComponents);

        return Optional.of(dashboard);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DashboardDTO updateDashboard(DashboardUpdateDTO updateDTO, Long userId, String operator) {
        log.info("更新看板, id={}, userId={}, operator={}", updateDTO.getId(), userId, operator);

        Dashboard dashboard = dashboardMapper.selectById(updateDTO.getId());
        if (dashboard == null || dashboard.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "看板不存在");
        }

        // 权限隔离检查
        if (!dashboard.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作此看板");
        }

        // 更新字段
        if (StringUtils.hasText(updateDTO.getName())) {
            dashboard.setName(updateDTO.getName());
        }
        if (updateDTO.getDescription() != null) {
            dashboard.setDescription(updateDTO.getDescription());
        }
        if (updateDTO.getLayoutConfig() != null) {
            dashboard.setLayoutConfig(updateDTO.getLayoutConfig());
        }
        if (updateDTO.getStatus() != null) {
            dashboard.setStatus(updateDTO.getStatus());
        }
        if (updateDTO.getSortOrder() != null) {
            dashboard.setSortOrder(updateDTO.getSortOrder());
        }
        dashboard.setUpdatedBy(operator);
        dashboard.setUpdatedAt(LocalDateTime.now());

        dashboardMapper.updateById(dashboard);

        log.info("看板更新成功, id={}", dashboard.getId());
        return convertToDTO(dashboard);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteDashboard(Long id, Long userId, String operator) {
        log.info("删除看板, id={}, userId={}, operator={}", id, userId, operator);

        Dashboard dashboard = dashboardMapper.selectById(id);
        if (dashboard == null || dashboard.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "看板不存在");
        }

        // 权限隔离检查
        if (!dashboard.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作此看板");
        }

        // 逻辑删除看板
        LambdaUpdateWrapper<Dashboard> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Dashboard::getId, id)
                .set(Dashboard::getDeleted, 1)
                .set(Dashboard::getUpdatedBy, operator)
                .set(Dashboard::getUpdatedAt, LocalDateTime.now());
        dashboardMapper.update(null, updateWrapper);

        // 逻辑删除关联的分组
        LambdaUpdateWrapper<DashboardGroup> groupUpdateWrapper = new LambdaUpdateWrapper<>();
        groupUpdateWrapper.eq(DashboardGroup::getDashboardId, id)
                .set(DashboardGroup::getDeleted, 1)
                .set(DashboardGroup::getUpdatedBy, operator)
                .set(DashboardGroup::getUpdatedAt, LocalDateTime.now());
        dashboardGroupMapper.update(null, groupUpdateWrapper);

        // 逻辑删除关联的组件
        LambdaUpdateWrapper<DashboardComponent> componentUpdateWrapper = new LambdaUpdateWrapper<>();
        componentUpdateWrapper.eq(DashboardComponent::getDashboardId, id)
                .set(DashboardComponent::getDeleted, 1)
                .set(DashboardComponent::getUpdatedBy, operator)
                .set(DashboardComponent::getUpdatedAt, LocalDateTime.now());
        dashboardComponentMapper.update(null, componentUpdateWrapper);

        log.info("看板删除成功, id={}", id);
        return true;
    }

    @Override
    public List<DashboardDTO> listDashboards(Long userId) {
        log.debug("获取用户看板列表, userId={}", userId);

        List<Dashboard> dashboards = dashboardMapper.selectList(
                new LambdaQueryWrapper<Dashboard>()
                        .eq(Dashboard::getUserId, userId)
                        .eq(Dashboard::getDeleted, 0)
                        .orderByAsc(Dashboard::getSortOrder)
                        .orderByDesc(Dashboard::getCreatedAt)
        );

        return dashboards.stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    public PageDTO<DashboardDTO> listDashboardsPage(Long userId, Integer pageNum, Integer pageSize) {
        log.debug("分页获取用户看板列表, userId={}, pageNum={}, pageSize={}", userId, pageNum, pageSize);

        Page<Dashboard> page = new Page<>(pageNum, pageSize);
        Page<Dashboard> result = dashboardMapper.selectPage(page,
                new LambdaQueryWrapper<Dashboard>()
                        .eq(Dashboard::getUserId, userId)
                        .eq(Dashboard::getDeleted, 0)
                        .orderByAsc(Dashboard::getSortOrder)
                        .orderByDesc(Dashboard::getCreatedAt)
        );

        List<DashboardDTO> dtoList = result.getRecords().stream()
                .map(this::convertToDTO)
                .toList();

        return PageDTO.of(dtoList, pageNum, pageSize, result.getTotal());
    }

    @Override
    public long countDashboards(Long userId) {
        log.debug("获取用户看板数量, userId={}", userId);

        return dashboardMapper.selectCount(
                new LambdaQueryWrapper<Dashboard>()
                        .eq(Dashboard::getUserId, userId)
                        .eq(Dashboard::getDeleted, 0)
        );
    }

    @Override
    public boolean hasPermission(Long dashboardId, Long userId) {
        log.debug("检查用户权限, dashboardId={}, userId={}", dashboardId, userId);

        Dashboard dashboard = dashboardMapper.selectById(dashboardId);
        if (dashboard == null || dashboard.getDeleted() == 1) {
            return false;
        }
        return dashboard.getUserId().equals(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DashboardDTO updateLayoutConfig(Long id, Map<String, Object> layoutConfig, Long userId, String operator) {
        log.info("更新看板布局配置, id={}, userId={}, operator={}", id, userId, operator);

        Dashboard dashboard = dashboardMapper.selectById(id);
        if (dashboard == null || dashboard.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "看板不存在");
        }

        // 权限隔离检查
        if (!dashboard.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作此看板");
        }

        dashboard.setLayoutConfig(layoutConfig);
        dashboard.setUpdatedBy(operator);
        dashboard.setUpdatedAt(LocalDateTime.now());

        dashboardMapper.updateById(dashboard);

        log.info("看板布局配置更新成功, id={}", id);
        return convertToDTO(dashboard);
    }

    /**
     * 将实体转换为DTO
     */
    private DashboardDTO convertToDTO(Dashboard dashboard) {
        DashboardDTO dto = new DashboardDTO();
        BeanUtils.copyProperties(dashboard, dto);
        return dto;
    }

    /**
     * 将分组实体转换为DTO
     */
    private GroupDTO convertGroupToDTO(DashboardGroup group) {
        GroupDTO dto = new GroupDTO();
        BeanUtils.copyProperties(group, dto);
        return dto;
    }

    /**
     * 将组件实体转换为DTO
     */
    private ComponentDTO convertComponentToDTO(DashboardComponent component) {
        ComponentDTO dto = new ComponentDTO();
        BeanUtils.copyProperties(component, dto);
        return dto;
    }
}
