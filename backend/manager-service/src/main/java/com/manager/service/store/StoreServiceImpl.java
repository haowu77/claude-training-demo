package com.manager.service.store;

import com.manager.service.dto.PageDTO;
import com.manager.service.dto.StoreDTO;
import com.manager.service.dto.StoreQueryDTO;
import com.manager.service.mock.MockDataGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 门店服务实现类
 *
 * TODO: 对接实际数据源 - 当前使用Mock数据
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StoreServiceImpl implements StoreService {

    // TODO: 对接实际数据源 - 替换为StoreMapper或StoreRepository
    private final MockDataGenerator mockDataGenerator;

    @Override
    public List<StoreDTO> getAllStores() {
        log.debug("获取所有门店列表");
        // TODO: 对接实际数据源 - 替换为数据库查询
        return mockDataGenerator.getAllStores();
    }

    @Override
    public Optional<StoreDTO> getStoreById(Long id) {
        log.debug("根据ID获取门店: {}", id);
        // TODO: 对接实际数据源 - 替换为数据库查询
        return mockDataGenerator.getStoreById(id);
    }

    @Override
    public List<StoreDTO> getStoresByStatus(Integer status) {
        log.debug("根据状态获取门店列表: {}", status);
        // TODO: 对接实际数据源 - 替换为数据库查询
        return mockDataGenerator.getAllStores().stream()
                .filter(store -> store.getStatus().equals(status))
                .toList();
    }

    @Override
    public PageDTO<StoreDTO> queryStoresPage(StoreQueryDTO queryDTO) {
        log.debug("分页查询门店, queryDTO={}", queryDTO);
        // TODO: 对接实际数据源 - 替换为数据库分页查询

        List<StoreDTO> allStores = mockDataGenerator.getAllStores();

        // 1. 应用筛选条件
        List<StoreDTO> filteredStores = allStores.stream()
                .filter(store -> {
                    // 关键字搜索
                    if (StringUtils.hasText(queryDTO.getKeyword())) {
                        String keyword = queryDTO.getKeyword().toLowerCase();
                        boolean matches = (store.getStoreName() != null && store.getStoreName().toLowerCase().contains(keyword))
                                || (store.getStoreCode() != null && store.getStoreCode().toLowerCase().contains(keyword))
                                || (store.getAddress() != null && store.getAddress().toLowerCase().contains(keyword));
                        if (!matches) return false;
                    }
                    // 状态筛选
                    if (queryDTO.getStatus() != null && !queryDTO.getStatus().equals(store.getStatus())) {
                        return false;
                    }
                    // 区域筛选
                    if (StringUtils.hasText(queryDTO.getRegion())) {
                        if (store.getAddress() == null || !store.getAddress().contains(queryDTO.getRegion())) {
                            return false;
                        }
                    }
                    return true;
                })
                .collect(Collectors.toList());

        // 2. 排序
        if (StringUtils.hasText(queryDTO.getSortField())) {
            Comparator<StoreDTO> comparator = getComparator(queryDTO.getSortField());
            if ("asc".equalsIgnoreCase(queryDTO.getSortOrder())) {
                filteredStores.sort(comparator);
            } else {
                filteredStores.sort(comparator.reversed());
            }
        }

        // 3. 分页
        int pageNum = queryDTO.getPageNum() != null ? queryDTO.getPageNum() : 1;
        int pageSize = queryDTO.getPageSize() != null ? queryDTO.getPageSize() : 10;
        int fromIndex = (pageNum - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, filteredStores.size());

        List<StoreDTO> pageData = fromIndex < filteredStores.size()
                ? filteredStores.subList(fromIndex, toIndex)
                : Collections.emptyList();

        return PageDTO.of(pageData, pageNum, pageSize, (long) filteredStores.size());
    }

    @Override
    public List<StoreDTO> searchStores(String keyword) {
        log.debug("搜索门店, keyword={}", keyword);
        // TODO: 对接实际数据源 - 替换为数据库全文搜索
        if (!StringUtils.hasText(keyword)) {
            return mockDataGenerator.getAllStores();
        }

        String lowerKeyword = keyword.toLowerCase();
        return mockDataGenerator.getAllStores().stream()
                .filter(store ->
                        (store.getStoreName() != null && store.getStoreName().toLowerCase().contains(lowerKeyword))
                                || (store.getStoreCode() != null && store.getStoreCode().toLowerCase().contains(lowerKeyword))
                                || (store.getAddress() != null && store.getAddress().toLowerCase().contains(lowerKeyword))
                                || (store.getManagerName() != null && store.getManagerName().toLowerCase().contains(lowerKeyword)))
                .toList();
    }

    @Override
    public List<StoreDTO> getStoresByRegion(String region) {
        log.debug("根据区域获取门店列表, region={}", region);
        // TODO: 对接实际数据源 - 替换为数据库区域查询
        if (!StringUtils.hasText(region)) {
            return mockDataGenerator.getAllStores();
        }

        return mockDataGenerator.getAllStores().stream()
                .filter(store -> store.getAddress() != null && store.getAddress().contains(region))
                .toList();
    }

    @Override
    public List<String> getAllRegions() {
        log.debug("获取所有区域列表");
        // TODO: 对接实际数据源 - 替换为数据库区域去重查询

        // 从地址中提取区域信息（简化实现，实际应从数据库区域表获取）
        Pattern pattern = Pattern.compile("(\\S+区)");
        return mockDataGenerator.getAllStores().stream()
                .map(StoreDTO::getAddress)
                .filter(Objects::nonNull)
                .map(address -> {
                    var matcher = pattern.matcher(address);
                    return matcher.find() ? matcher.group(1) : null;
                })
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    public List<StoreDTO> getStoresByIds(List<Long> ids) {
        log.debug("根据ID列表获取门店, ids={}", ids);
        // TODO: 对接实际数据源 - 替换为数据库批量查询
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> idSet = new HashSet<>(ids);
        return mockDataGenerator.getAllStores().stream()
                .filter(store -> idSet.contains(store.getId()))
                .toList();
    }

    @Override
    public long getStoreCount() {
        log.debug("获取门店总数");
        // TODO: 对接实际数据源 - 替换为数据库count查询
        return mockDataGenerator.getAllStores().size();
    }

    @Override
    public long getActiveStoreCount() {
        log.debug("获取营业中门店数量");
        // TODO: 对接实际数据源 - 替换为数据库count查询
        return mockDataGenerator.getAllStores().stream()
                .filter(store -> store.getStatus() != null && store.getStatus() == 1)
                .count();
    }

    /**
     * 获取排序比较器
     */
    private Comparator<StoreDTO> getComparator(String sortField) {
        // TODO: 对接实际数据源 - 排序应在数据库层面实现
        return switch (sortField) {
            case "todaySales" -> Comparator.comparing(
                    StoreDTO::getTodaySales,
                    Comparator.nullsLast(BigDecimal::compareTo)
            );
            case "todayOrders" -> Comparator.comparing(
                    StoreDTO::getTodayOrders,
                    Comparator.nullsLast(Integer::compareTo)
            );
            case "todayVisitors" -> Comparator.comparing(
                    StoreDTO::getTodayVisitors,
                    Comparator.nullsLast(Integer::compareTo)
            );
            case "storeName" -> Comparator.comparing(
                    StoreDTO::getStoreName,
                    Comparator.nullsLast(String::compareTo)
            );
            case "createTime" -> Comparator.comparing(
                    StoreDTO::getCreateTime,
                    Comparator.nullsLast(Comparator.naturalOrder())
            );
            default -> Comparator.comparing(
                    StoreDTO::getId,
                    Comparator.nullsLast(Long::compareTo)
            );
        };
    }
}
