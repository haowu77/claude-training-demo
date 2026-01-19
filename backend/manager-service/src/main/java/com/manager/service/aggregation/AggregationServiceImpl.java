package com.manager.service.aggregation;

import com.manager.common.util.DateRangeUtil;
import com.manager.service.dto.AggregatedDataDTO;
import com.manager.service.dto.AggregatedDataDTO.AggregationDimension;
import com.manager.service.dto.SalesDataDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据聚合服务实现类
 * 提供求和、日均、店均、店均日均等多种聚合方式
 */
@Slf4j
@Service
public class AggregationServiceImpl implements AggregationService {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    @Override
    public AggregatedDataDTO calculateTotal(List<SalesDataDTO> salesDataList, int storeCount) {
        if (salesDataList == null || salesDataList.isEmpty()) {
            return createEmptyResult(AggregationDimension.TOTAL, "全部", storeCount, 0);
        }

        // 计算天数（去重日期）
        Set<LocalDate> uniqueDates = salesDataList.stream()
                .map(SalesDataDTO::getDate)
                .collect(Collectors.toSet());
        int dayCount = uniqueDates.size();

        // 汇总值
        BigDecimal sumSalesAmount = sumBigDecimal(salesDataList, SalesDataDTO::getSalesAmount);
        Integer sumOrderCount = sumInteger(salesDataList, SalesDataDTO::getOrderCount);
        Integer sumVisitorCount = sumInteger(salesDataList, SalesDataDTO::getVisitorCount);

        // 日均值
        BigDecimal dailyAvgSalesAmount = divide(sumSalesAmount, dayCount);
        BigDecimal dailyAvgOrderCount = divide(BigDecimal.valueOf(sumOrderCount), dayCount);

        // 店均值
        BigDecimal storeAvgSalesAmount = divide(sumSalesAmount, storeCount);
        BigDecimal storeAvgOrderCount = divide(BigDecimal.valueOf(sumOrderCount), storeCount);

        // 店均日均值
        int totalStoreDays = storeCount * dayCount;
        BigDecimal storeDailyAvgSalesAmount = divide(sumSalesAmount, totalStoreDays);
        BigDecimal storeDailyAvgOrderCount = divide(BigDecimal.valueOf(sumOrderCount), totalStoreDays);

        return AggregatedDataDTO.builder()
                .dimension(AggregationDimension.TOTAL)
                .dimensionValue("ALL")
                .dimensionName("全部门店")
                .storeCount(storeCount)
                .dayCount(dayCount)
                // 汇总值
                .sumSalesAmount(sumSalesAmount)
                .sumCustomerCount(sumOrderCount)
                // 日均值
                .dailyAvgSalesAmount(dailyAvgSalesAmount)
                .dailyAvgCustomerCount(dailyAvgOrderCount)
                // 店均值
                .storeAvgSalesAmount(storeAvgSalesAmount)
                .storeAvgCustomerCount(storeAvgOrderCount)
                // 店均日均值
                .storeDailyAvgSalesAmount(storeDailyAvgSalesAmount)
                .storeDailyAvgCustomerCount(storeDailyAvgOrderCount)
                .build();
    }

    @Override
    public List<AggregatedDataDTO> aggregateByStore(List<SalesDataDTO> salesDataList) {
        if (salesDataList == null || salesDataList.isEmpty()) {
            return Collections.emptyList();
        }

        // 按门店ID分组
        Map<Long, List<SalesDataDTO>> groupedByStore = salesDataList.stream()
                .collect(Collectors.groupingBy(SalesDataDTO::getStoreId));

        List<AggregatedDataDTO> results = new ArrayList<>();

        for (Map.Entry<Long, List<SalesDataDTO>> entry : groupedByStore.entrySet()) {
            Long storeId = entry.getKey();
            List<SalesDataDTO> storeData = entry.getValue();

            Set<LocalDate> uniqueDates = storeData.stream()
                    .map(SalesDataDTO::getDate)
                    .collect(Collectors.toSet());
            int dayCount = uniqueDates.size();

            BigDecimal sumSalesAmount = sumBigDecimal(storeData, SalesDataDTO::getSalesAmount);
            Integer sumOrderCount = sumInteger(storeData, SalesDataDTO::getOrderCount);

            BigDecimal dailyAvgSalesAmount = divide(sumSalesAmount, dayCount);
            BigDecimal dailyAvgOrderCount = divide(BigDecimal.valueOf(sumOrderCount), dayCount);

            AggregatedDataDTO dto = AggregatedDataDTO.builder()
                    .dimension(AggregationDimension.STORE)
                    .dimensionValue(String.valueOf(storeId))
                    .dimensionName("门店" + storeId)
                    .storeCount(1)
                    .dayCount(dayCount)
                    .sumSalesAmount(sumSalesAmount)
                    .sumCustomerCount(sumOrderCount)
                    .dailyAvgSalesAmount(dailyAvgSalesAmount)
                    .dailyAvgCustomerCount(dailyAvgOrderCount)
                    .storeAvgSalesAmount(sumSalesAmount)
                    .storeAvgCustomerCount(BigDecimal.valueOf(sumOrderCount))
                    .storeDailyAvgSalesAmount(dailyAvgSalesAmount)
                    .storeDailyAvgCustomerCount(dailyAvgOrderCount)
                    .build();

            results.add(dto);
        }

        // 按销售额降序排序
        results.sort((a, b) -> b.getSumSalesAmount().compareTo(a.getSumSalesAmount()));

        return results;
    }

    @Override
    public List<AggregatedDataDTO> aggregateByDate(List<SalesDataDTO> salesDataList, int storeCount) {
        if (salesDataList == null || salesDataList.isEmpty()) {
            return Collections.emptyList();
        }

        // 按日期分组
        Map<LocalDate, List<SalesDataDTO>> groupedByDate = salesDataList.stream()
                .collect(Collectors.groupingBy(SalesDataDTO::getDate));

        List<AggregatedDataDTO> results = new ArrayList<>();

        for (Map.Entry<LocalDate, List<SalesDataDTO>> entry : groupedByDate.entrySet()) {
            LocalDate date = entry.getKey();
            List<SalesDataDTO> dateData = entry.getValue();

            int actualStoreCount = (int) dateData.stream()
                    .map(SalesDataDTO::getStoreId)
                    .distinct()
                    .count();

            BigDecimal sumSalesAmount = sumBigDecimal(dateData, SalesDataDTO::getSalesAmount);
            Integer sumOrderCount = sumInteger(dateData, SalesDataDTO::getOrderCount);

            BigDecimal storeAvgSalesAmount = divide(sumSalesAmount, actualStoreCount);
            BigDecimal storeAvgOrderCount = divide(BigDecimal.valueOf(sumOrderCount), actualStoreCount);

            AggregatedDataDTO dto = AggregatedDataDTO.builder()
                    .dimension(AggregationDimension.DATE)
                    .dimensionValue(DateRangeUtil.formatDate(date))
                    .dimensionName(DateRangeUtil.formatDate(date))
                    .date(date)
                    .storeCount(actualStoreCount)
                    .dayCount(1)
                    .sumSalesAmount(sumSalesAmount)
                    .sumCustomerCount(sumOrderCount)
                    .dailyAvgSalesAmount(sumSalesAmount)
                    .dailyAvgCustomerCount(BigDecimal.valueOf(sumOrderCount))
                    .storeAvgSalesAmount(storeAvgSalesAmount)
                    .storeAvgCustomerCount(storeAvgOrderCount)
                    .storeDailyAvgSalesAmount(storeAvgSalesAmount)
                    .storeDailyAvgCustomerCount(storeAvgOrderCount)
                    .build();

            results.add(dto);
        }

        // 按日期正序排序
        results.sort(Comparator.comparing(AggregatedDataDTO::getDate));

        return results;
    }

    @Override
    public List<AggregatedDataDTO> aggregateByWeek(List<SalesDataDTO> salesDataList, int storeCount) {
        if (salesDataList == null || salesDataList.isEmpty()) {
            return Collections.emptyList();
        }

        // 按周分组
        Map<String, List<SalesDataDTO>> groupedByWeek = salesDataList.stream()
                .collect(Collectors.groupingBy(data ->
                        DateRangeUtil.getWeekLabel(data.getDate())));

        List<AggregatedDataDTO> results = new ArrayList<>();

        for (Map.Entry<String, List<SalesDataDTO>> entry : groupedByWeek.entrySet()) {
            String weekLabel = entry.getKey();
            List<SalesDataDTO> weekData = entry.getValue();

            Set<LocalDate> uniqueDates = weekData.stream()
                    .map(SalesDataDTO::getDate)
                    .collect(Collectors.toSet());
            int dayCount = uniqueDates.size();

            int actualStoreCount = (int) weekData.stream()
                    .map(SalesDataDTO::getStoreId)
                    .distinct()
                    .count();

            BigDecimal sumSalesAmount = sumBigDecimal(weekData, SalesDataDTO::getSalesAmount);
            Integer sumOrderCount = sumInteger(weekData, SalesDataDTO::getOrderCount);

            BigDecimal dailyAvgSalesAmount = divide(sumSalesAmount, dayCount);
            BigDecimal storeAvgSalesAmount = divide(sumSalesAmount, actualStoreCount);
            int totalStoreDays = actualStoreCount * dayCount;
            BigDecimal storeDailyAvgSalesAmount = divide(sumSalesAmount, totalStoreDays);

            AggregatedDataDTO dto = AggregatedDataDTO.builder()
                    .dimension(AggregationDimension.WEEK)
                    .dimensionValue(weekLabel)
                    .dimensionName(weekLabel)
                    .weekLabel(weekLabel)
                    .storeCount(actualStoreCount)
                    .dayCount(dayCount)
                    .sumSalesAmount(sumSalesAmount)
                    .sumCustomerCount(sumOrderCount)
                    .dailyAvgSalesAmount(dailyAvgSalesAmount)
                    .dailyAvgCustomerCount(divide(BigDecimal.valueOf(sumOrderCount), dayCount))
                    .storeAvgSalesAmount(storeAvgSalesAmount)
                    .storeAvgCustomerCount(divide(BigDecimal.valueOf(sumOrderCount), actualStoreCount))
                    .storeDailyAvgSalesAmount(storeDailyAvgSalesAmount)
                    .storeDailyAvgCustomerCount(divide(BigDecimal.valueOf(sumOrderCount), totalStoreDays))
                    .build();

            results.add(dto);
        }

        // 按周标签排序
        results.sort(Comparator.comparing(AggregatedDataDTO::getWeekLabel));

        return results;
    }

    @Override
    public List<AggregatedDataDTO> aggregateByMonth(List<SalesDataDTO> salesDataList, int storeCount) {
        if (salesDataList == null || salesDataList.isEmpty()) {
            return Collections.emptyList();
        }

        // 按月分组
        Map<String, List<SalesDataDTO>> groupedByMonth = salesDataList.stream()
                .collect(Collectors.groupingBy(data ->
                        DateRangeUtil.getMonthLabel(data.getDate())));

        List<AggregatedDataDTO> results = new ArrayList<>();

        for (Map.Entry<String, List<SalesDataDTO>> entry : groupedByMonth.entrySet()) {
            String monthLabel = entry.getKey();
            List<SalesDataDTO> monthData = entry.getValue();

            Set<LocalDate> uniqueDates = monthData.stream()
                    .map(SalesDataDTO::getDate)
                    .collect(Collectors.toSet());
            int dayCount = uniqueDates.size();

            int actualStoreCount = (int) monthData.stream()
                    .map(SalesDataDTO::getStoreId)
                    .distinct()
                    .count();

            BigDecimal sumSalesAmount = sumBigDecimal(monthData, SalesDataDTO::getSalesAmount);
            Integer sumOrderCount = sumInteger(monthData, SalesDataDTO::getOrderCount);

            BigDecimal dailyAvgSalesAmount = divide(sumSalesAmount, dayCount);
            BigDecimal storeAvgSalesAmount = divide(sumSalesAmount, actualStoreCount);
            int totalStoreDays = actualStoreCount * dayCount;
            BigDecimal storeDailyAvgSalesAmount = divide(sumSalesAmount, totalStoreDays);

            AggregatedDataDTO dto = AggregatedDataDTO.builder()
                    .dimension(AggregationDimension.MONTH)
                    .dimensionValue(monthLabel)
                    .dimensionName(monthLabel)
                    .monthLabel(monthLabel)
                    .storeCount(actualStoreCount)
                    .dayCount(dayCount)
                    .sumSalesAmount(sumSalesAmount)
                    .sumCustomerCount(sumOrderCount)
                    .dailyAvgSalesAmount(dailyAvgSalesAmount)
                    .dailyAvgCustomerCount(divide(BigDecimal.valueOf(sumOrderCount), dayCount))
                    .storeAvgSalesAmount(storeAvgSalesAmount)
                    .storeAvgCustomerCount(divide(BigDecimal.valueOf(sumOrderCount), actualStoreCount))
                    .storeDailyAvgSalesAmount(storeDailyAvgSalesAmount)
                    .storeDailyAvgCustomerCount(divide(BigDecimal.valueOf(sumOrderCount), totalStoreDays))
                    .build();

            results.add(dto);
        }

        // 按月标签排序
        results.sort(Comparator.comparing(AggregatedDataDTO::getMonthLabel));

        return results;
    }

    @Override
    public List<AggregatedDataDTO> aggregateByTimeGranularity(
            List<SalesDataDTO> salesDataList,
            int storeCount,
            DateRangeUtil.TimeGranularity granularity) {
        switch (granularity) {
            case DAY:
                return aggregateByDate(salesDataList, storeCount);
            case WEEK:
                return aggregateByWeek(salesDataList, storeCount);
            case MONTH:
                return aggregateByMonth(salesDataList, storeCount);
            default:
                return aggregateByDate(salesDataList, storeCount);
        }
    }

    @Override
    public AggregatedDataDTO calculateYoyComparison(AggregatedDataDTO currentData, AggregatedDataDTO lastYearData) {
        if (currentData == null) {
            return null;
        }
        if (lastYearData == null) {
            return currentData;
        }

        // 计算同比增长率
        BigDecimal salesYoyRate = calculateGrowthRate(
                currentData.getSumSalesAmount(),
                lastYearData.getSumSalesAmount());

        // 创建新对象，添加同比数据（这里简化处理，实际应扩展DTO）
        AggregatedDataDTO result = AggregatedDataDTO.builder()
                .dimension(currentData.getDimension())
                .dimensionValue(currentData.getDimensionValue())
                .dimensionName(currentData.getDimensionName())
                .date(currentData.getDate())
                .weekLabel(currentData.getWeekLabel())
                .monthLabel(currentData.getMonthLabel())
                .storeCount(currentData.getStoreCount())
                .dayCount(currentData.getDayCount())
                .sumSalesAmount(currentData.getSumSalesAmount())
                .sumCustomerCount(currentData.getSumCustomerCount())
                .dailyAvgSalesAmount(currentData.getDailyAvgSalesAmount())
                .dailyAvgCustomerCount(currentData.getDailyAvgCustomerCount())
                .storeAvgSalesAmount(currentData.getStoreAvgSalesAmount())
                .storeAvgCustomerCount(currentData.getStoreAvgCustomerCount())
                .storeDailyAvgSalesAmount(currentData.getStoreDailyAvgSalesAmount())
                .storeDailyAvgCustomerCount(currentData.getStoreDailyAvgCustomerCount())
                .build();

        log.debug("同比增长率: {}%", salesYoyRate);
        return result;
    }

    @Override
    public AggregatedDataDTO calculateMomComparison(AggregatedDataDTO currentData, AggregatedDataDTO lastPeriodData) {
        if (currentData == null) {
            return null;
        }
        if (lastPeriodData == null) {
            return currentData;
        }

        // 计算环比增长率
        BigDecimal salesMomRate = calculateGrowthRate(
                currentData.getSumSalesAmount(),
                lastPeriodData.getSumSalesAmount());

        // 创建新对象，添加环比数据
        AggregatedDataDTO result = AggregatedDataDTO.builder()
                .dimension(currentData.getDimension())
                .dimensionValue(currentData.getDimensionValue())
                .dimensionName(currentData.getDimensionName())
                .date(currentData.getDate())
                .weekLabel(currentData.getWeekLabel())
                .monthLabel(currentData.getMonthLabel())
                .storeCount(currentData.getStoreCount())
                .dayCount(currentData.getDayCount())
                .sumSalesAmount(currentData.getSumSalesAmount())
                .sumCustomerCount(currentData.getSumCustomerCount())
                .dailyAvgSalesAmount(currentData.getDailyAvgSalesAmount())
                .dailyAvgCustomerCount(currentData.getDailyAvgCustomerCount())
                .storeAvgSalesAmount(currentData.getStoreAvgSalesAmount())
                .storeAvgCustomerCount(currentData.getStoreAvgCustomerCount())
                .storeDailyAvgSalesAmount(currentData.getStoreDailyAvgSalesAmount())
                .storeDailyAvgCustomerCount(currentData.getStoreDailyAvgCustomerCount())
                .build();

        log.debug("环比增长率: {}%", salesMomRate);
        return result;
    }

    @Override
    public List<SalesDataDTO> filterByDateRange(List<SalesDataDTO> salesDataList, LocalDate startDate, LocalDate endDate) {
        if (salesDataList == null || salesDataList.isEmpty()) {
            return Collections.emptyList();
        }
        return salesDataList.stream()
                .filter(data -> !data.getDate().isBefore(startDate) && !data.getDate().isAfter(endDate))
                .collect(Collectors.toList());
    }

    @Override
    public List<SalesDataDTO> filterByStores(List<SalesDataDTO> salesDataList, List<Long> storeIds) {
        if (salesDataList == null || salesDataList.isEmpty()) {
            return Collections.emptyList();
        }
        if (storeIds == null || storeIds.isEmpty()) {
            return salesDataList;
        }
        Set<Long> storeIdSet = new HashSet<>(storeIds);
        return salesDataList.stream()
                .filter(data -> storeIdSet.contains(data.getStoreId()))
                .collect(Collectors.toList());
    }

    // ==================== 私有工具方法 ====================

    private AggregatedDataDTO createEmptyResult(AggregationDimension dimension, String name, int storeCount, int dayCount) {
        return AggregatedDataDTO.builder()
                .dimension(dimension)
                .dimensionValue("EMPTY")
                .dimensionName(name)
                .storeCount(storeCount)
                .dayCount(dayCount)
                .sumSalesAmount(BigDecimal.ZERO)
                .sumCustomerCount(0)
                .dailyAvgSalesAmount(BigDecimal.ZERO)
                .dailyAvgCustomerCount(BigDecimal.ZERO)
                .storeAvgSalesAmount(BigDecimal.ZERO)
                .storeAvgCustomerCount(BigDecimal.ZERO)
                .storeDailyAvgSalesAmount(BigDecimal.ZERO)
                .storeDailyAvgCustomerCount(BigDecimal.ZERO)
                .build();
    }

    private BigDecimal sumBigDecimal(List<SalesDataDTO> list, java.util.function.Function<SalesDataDTO, BigDecimal> mapper) {
        return list.stream()
                .map(mapper)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Integer sumInteger(List<SalesDataDTO> list, java.util.function.Function<SalesDataDTO, Integer> mapper) {
        return list.stream()
                .map(mapper)
                .filter(Objects::nonNull)
                .reduce(0, Integer::sum);
    }

    private BigDecimal divide(BigDecimal numerator, int denominator) {
        if (denominator == 0) {
            return BigDecimal.ZERO;
        }
        return numerator.divide(BigDecimal.valueOf(denominator), SCALE, ROUNDING_MODE);
    }

    private BigDecimal calculateGrowthRate(BigDecimal current, BigDecimal previous) {
        if (previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }
        return current.subtract(previous)
                .divide(previous, 4, ROUNDING_MODE)
                .multiply(BigDecimal.valueOf(100))
                .setScale(SCALE, ROUNDING_MODE);
    }
}
