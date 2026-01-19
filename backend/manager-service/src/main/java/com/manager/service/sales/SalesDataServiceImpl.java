package com.manager.service.sales;

import com.manager.service.dto.SalesDataDTO;
import com.manager.service.mock.MockDataGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 销售数据服务实现类
 *
 * TODO: 对接实际数据源 - 当前使用Mock数据
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalesDataServiceImpl implements SalesDataService {

    // TODO: 对接实际数据源 - 替换为SalesDataMapper或SalesDataRepository
    private final MockDataGenerator mockDataGenerator;

    @Override
    public List<SalesDataDTO> getSalesDataByStore(Long storeId, LocalDate startDate, LocalDate endDate) {
        log.debug("获取门店销售数据, storeId={}, startDate={}, endDate={}", storeId, startDate, endDate);
        // TODO: 对接实际数据源 - 替换为数据库查询
        return mockDataGenerator.getSalesDataByDateRange(storeId, startDate, endDate);
    }

    @Override
    public List<SalesDataDTO> getSalesDataByStores(List<Long> storeIds, LocalDate startDate, LocalDate endDate) {
        log.debug("获取多门店销售数据, storeIds={}, startDate={}, endDate={}", storeIds, startDate, endDate);
        // TODO: 对接实际数据源 - 替换为数据库批量查询

        if (storeIds == null || storeIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<SalesDataDTO> result = new ArrayList<>();
        for (Long storeId : storeIds) {
            result.addAll(mockDataGenerator.getSalesDataByDateRange(storeId, startDate, endDate));
        }
        return result;
    }

    @Override
    public List<SalesDataDTO> getAllSalesData(LocalDate startDate, LocalDate endDate) {
        log.debug("获取所有门店销售数据, startDate={}, endDate={}", startDate, endDate);
        // TODO: 对接实际数据源 - 替换为数据库全量查询

        return mockDataGenerator.getAllSalesData().stream()
                .filter(data -> !data.getDate().isBefore(startDate) && !data.getDate().isAfter(endDate))
                .toList();
    }

    @Override
    public List<SalesDataDTO> getSalesDataByDate(LocalDate date) {
        log.debug("获取指定日期销售数据, date={}", date);
        // TODO: 对接实际数据源 - 替换为数据库查询

        return mockDataGenerator.getAllSalesData().stream()
                .filter(data -> data.getDate().equals(date))
                .toList();
    }

    @Override
    public List<SalesDataDTO> getTodaySalesData() {
        log.debug("获取今日销售数据");
        // TODO: 对接实际数据源 - 替换为数据库查询
        return getSalesDataByDate(LocalDate.now());
    }

    @Override
    public List<SalesDataDTO> getThisWeekSalesData() {
        log.debug("获取本周销售数据");
        // TODO: 对接实际数据源 - 替换为数据库查询
        LocalDate today = LocalDate.now();
        LocalDate startOfWeek = today.minusDays(today.getDayOfWeek().getValue() - 1);
        return getAllSalesData(startOfWeek, today);
    }

    @Override
    public List<SalesDataDTO> getThisMonthSalesData() {
        log.debug("获取本月销售数据");
        // TODO: 对接实际数据源 - 替换为数据库查询
        LocalDate today = LocalDate.now();
        LocalDate startOfMonth = today.withDayOfMonth(1);
        return getAllSalesData(startOfMonth, today);
    }

    @Override
    public List<SalesDataDTO> getLastNDaysSalesData(int days) {
        log.debug("获取最近{}天销售数据", days);
        // TODO: 对接实际数据源 - 替换为数据库查询
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(days - 1);
        return getAllSalesData(startDate, today);
    }

    @Override
    public List<SalesDataDTO> getSalesDataGroupByDate(LocalDate startDate, LocalDate endDate) {
        log.debug("按日期汇总销售数据, startDate={}, endDate={}", startDate, endDate);
        // TODO: 对接实际数据源 - 替换为数据库GROUP BY查询

        List<SalesDataDTO> allData = getAllSalesData(startDate, endDate);

        // 按日期分组并汇总
        Map<LocalDate, List<SalesDataDTO>> groupedByDate = allData.stream()
                .collect(Collectors.groupingBy(SalesDataDTO::getDate));

        return groupedByDate.entrySet().stream()
                .map(entry -> aggregateSalesData(entry.getValue(), null, entry.getKey()))
                .sorted(Comparator.comparing(SalesDataDTO::getDate))
                .toList();
    }

    @Override
    public List<SalesDataDTO> getSalesDataGroupByStore(LocalDate startDate, LocalDate endDate) {
        log.debug("按门店汇总销售数据, startDate={}, endDate={}", startDate, endDate);
        // TODO: 对接实际数据源 - 替换为数据库GROUP BY查询

        List<SalesDataDTO> allData = getAllSalesData(startDate, endDate);

        // 按门店分组并汇总
        Map<Long, List<SalesDataDTO>> groupedByStore = allData.stream()
                .collect(Collectors.groupingBy(SalesDataDTO::getStoreId));

        return groupedByStore.entrySet().stream()
                .map(entry -> aggregateSalesData(entry.getValue(), entry.getKey(), null))
                .sorted(Comparator.comparing(SalesDataDTO::getStoreId))
                .toList();
    }

    /**
     * 聚合销售数据
     * TODO: 对接实际数据源 - 聚合逻辑应在数据库层面实现
     */
    private SalesDataDTO aggregateSalesData(List<SalesDataDTO> dataList, Long storeId, LocalDate date) {
        if (dataList == null || dataList.isEmpty()) {
            return SalesDataDTO.builder()
                    .storeId(storeId)
                    .date(date)
                    .salesAmount(BigDecimal.ZERO)
                    .orderCount(0)
                    .visitorCount(0)
                    .avgOrderAmount(BigDecimal.ZERO)
                    .conversionRate(BigDecimal.ZERO)
                    .yoyGrowth(BigDecimal.ZERO)
                    .momGrowth(BigDecimal.ZERO)
                    .build();
        }

        // 汇总数值
        BigDecimal totalSalesAmount = dataList.stream()
                .map(SalesDataDTO::getSalesAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalOrderCount = dataList.stream()
                .mapToInt(d -> d.getOrderCount() != null ? d.getOrderCount() : 0)
                .sum();

        int totalVisitorCount = dataList.stream()
                .mapToInt(d -> d.getVisitorCount() != null ? d.getVisitorCount() : 0)
                .sum();

        // 计算平均值
        BigDecimal avgOrderAmount = totalOrderCount > 0
                ? totalSalesAmount.divide(BigDecimal.valueOf(totalOrderCount), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal conversionRate = totalVisitorCount > 0
                ? BigDecimal.valueOf(totalOrderCount)
                        .divide(BigDecimal.valueOf(totalVisitorCount), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // 计算平均同比环比
        BigDecimal avgYoyGrowth = dataList.stream()
                .map(SalesDataDTO::getYoyGrowth)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(dataList.size()), 2, RoundingMode.HALF_UP);

        BigDecimal avgMomGrowth = dataList.stream()
                .map(SalesDataDTO::getMomGrowth)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(dataList.size()), 2, RoundingMode.HALF_UP);

        return SalesDataDTO.builder()
                .storeId(storeId != null ? storeId : dataList.get(0).getStoreId())
                .date(date != null ? date : dataList.get(0).getDate())
                .salesAmount(totalSalesAmount.setScale(2, RoundingMode.HALF_UP))
                .orderCount(totalOrderCount)
                .visitorCount(totalVisitorCount)
                .avgOrderAmount(avgOrderAmount)
                .conversionRate(conversionRate)
                .yoyGrowth(avgYoyGrowth)
                .momGrowth(avgMomGrowth)
                .build();
    }
}
