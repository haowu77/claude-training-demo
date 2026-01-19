package com.manager.web.controller;

import com.manager.common.result.Result;
import com.manager.common.util.DateRangeUtil;
import com.manager.service.aggregation.AggregationService;
import com.manager.service.dto.AggregatedDataDTO;
import com.manager.service.dto.MetricsDTO;
import com.manager.service.dto.SalesDataDTO;
import com.manager.service.metrics.MetricsCalculator;
import com.manager.service.sales.SalesDataService;
import com.manager.service.store.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 销售数据Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
@Tag(name = "销售数据", description = "销售数据查询和统计接口")
public class SalesDataController {

    private final SalesDataService salesDataService;
    private final AggregationService aggregationService;
    private final MetricsCalculator metricsCalculator;
    private final StoreService storeService;

    /**
     * 获取销售汇总数据
     */
    @GetMapping("/summary")
    @Operation(summary = "获取销售汇总", description = "获取指定时间范围的销售汇总数据")
    public Result<AggregatedDataDTO> getSummary(
            @Parameter(description = "开始日期 (yyyy-MM-dd)")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期 (yyyy-MM-dd)")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @Parameter(description = "门店ID列表，逗号分隔")
            @RequestParam(required = false) List<Long> storeIds) {

        log.info("获取销售汇总, startDate={}, endDate={}, storeIds={}", startDate, endDate, storeIds);

        // 默认最近7天
        if (startDate == null || endDate == null) {
            DateRangeUtil.DateRange range = DateRangeUtil.lastNDaysIncludeToday(7);
            startDate = range.getStartDate();
            endDate = range.getEndDate();
        }

        List<SalesDataDTO> salesData;
        if (storeIds != null && !storeIds.isEmpty()) {
            salesData = salesDataService.getSalesDataByStores(storeIds, startDate, endDate);
        } else {
            salesData = salesDataService.getAllSalesData(startDate, endDate);
        }

        int storeCount = storeService.getAllStores().size();
        AggregatedDataDTO summary = aggregationService.calculateTotal(salesData, storeCount);

        return Result.success(summary);
    }

    /**
     * 获取销售趋势数据
     */
    @GetMapping("/trend")
    @Operation(summary = "获取销售趋势", description = "获取按时间粒度聚合的销售趋势数据")
    public Result<List<AggregatedDataDTO>> getTrend(
            @Parameter(description = "开始日期 (yyyy-MM-dd)")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期 (yyyy-MM-dd)")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @Parameter(description = "时间粒度: DAY-按天, WEEK-按周, MONTH-按月")
            @RequestParam(defaultValue = "DAY") String granularity,
            @Parameter(description = "门店ID列表，逗号分隔")
            @RequestParam(required = false) List<Long> storeIds) {

        log.info("获取销售趋势, startDate={}, endDate={}, granularity={}, storeIds={}",
                startDate, endDate, granularity, storeIds);

        // 默认最近30天
        if (startDate == null || endDate == null) {
            DateRangeUtil.DateRange range = DateRangeUtil.lastNDaysIncludeToday(30);
            startDate = range.getStartDate();
            endDate = range.getEndDate();
        }

        List<SalesDataDTO> salesData;
        if (storeIds != null && !storeIds.isEmpty()) {
            salesData = salesDataService.getSalesDataByStores(storeIds, startDate, endDate);
        } else {
            salesData = salesDataService.getAllSalesData(startDate, endDate);
        }

        int storeCount = storeService.getAllStores().size();
        DateRangeUtil.TimeGranularity timeGranularity = DateRangeUtil.TimeGranularity.valueOf(granularity.toUpperCase());
        List<AggregatedDataDTO> trend = aggregationService.aggregateByTimeGranularity(salesData, storeCount, timeGranularity);

        return Result.success(trend);
    }

    /**
     * 按门店排名
     */
    @GetMapping("/rank/store")
    @Operation(summary = "门店销售排名", description = "获取门店销售排名数据")
    public Result<List<AggregatedDataDTO>> getStoreRanking(
            @Parameter(description = "开始日期 (yyyy-MM-dd)")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期 (yyyy-MM-dd)")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @Parameter(description = "返回数量限制")
            @RequestParam(defaultValue = "10") Integer limit) {

        log.info("获取门店销售排名, startDate={}, endDate={}, limit={}", startDate, endDate, limit);

        // 默认最近7天
        if (startDate == null || endDate == null) {
            DateRangeUtil.DateRange range = DateRangeUtil.lastNDaysIncludeToday(7);
            startDate = range.getStartDate();
            endDate = range.getEndDate();
        }

        List<SalesDataDTO> salesData = salesDataService.getAllSalesData(startDate, endDate);
        List<AggregatedDataDTO> ranking = aggregationService.aggregateByStore(salesData);

        // 限制返回数量
        if (ranking.size() > limit) {
            ranking = ranking.subList(0, limit);
        }

        return Result.success(ranking);
    }

    /**
     * 获取指标数据
     */
    @GetMapping("/metrics")
    @Operation(summary = "获取指标数据", description = "获取16个核心指标数据")
    public Result<MetricsDTO> getMetrics(
            @Parameter(description = "开始日期 (yyyy-MM-dd)")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期 (yyyy-MM-dd)")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @Parameter(description = "门店ID列表，逗号分隔")
            @RequestParam(required = false) List<Long> storeIds) {

        log.info("获取指标数据, startDate={}, endDate={}, storeIds={}", startDate, endDate, storeIds);

        // 默认最近7天
        if (startDate == null || endDate == null) {
            DateRangeUtil.DateRange range = DateRangeUtil.lastNDaysIncludeToday(7);
            startDate = range.getStartDate();
            endDate = range.getEndDate();
        }

        List<SalesDataDTO> salesData;
        if (storeIds != null && !storeIds.isEmpty()) {
            salesData = salesDataService.getSalesDataByStores(storeIds, startDate, endDate);
        } else {
            salesData = salesDataService.getAllSalesData(startDate, endDate);
        }

        MetricsDTO metrics = metricsCalculator.calculateMetrics(salesData);

        return Result.success(metrics);
    }

    /**
     * 获取今日销售数据
     */
    @GetMapping("/today")
    @Operation(summary = "获取今日销售", description = "获取今日销售数据列表")
    public Result<List<SalesDataDTO>> getTodaySales() {
        log.info("获取今日销售数据");
        List<SalesDataDTO> salesData = salesDataService.getTodaySalesData();
        return Result.success(salesData);
    }

    /**
     * 获取本周销售数据
     */
    @GetMapping("/this-week")
    @Operation(summary = "获取本周销售", description = "获取本周销售数据列表")
    public Result<List<SalesDataDTO>> getThisWeekSales() {
        log.info("获取本周销售数据");
        List<SalesDataDTO> salesData = salesDataService.getThisWeekSalesData();
        return Result.success(salesData);
    }

    /**
     * 获取本月销售数据
     */
    @GetMapping("/this-month")
    @Operation(summary = "获取本月销售", description = "获取本月销售数据列表")
    public Result<List<SalesDataDTO>> getThisMonthSales() {
        log.info("获取本月销售数据");
        List<SalesDataDTO> salesData = salesDataService.getThisMonthSalesData();
        return Result.success(salesData);
    }

    /**
     * 按日期查询销售明细
     */
    @GetMapping("/detail")
    @Operation(summary = "查询销售明细", description = "按日期范围查询销售明细数据")
    public Result<List<SalesDataDTO>> getDetail(
            @Parameter(description = "开始日期 (yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期 (yyyy-MM-dd)", required = true)
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @Parameter(description = "门店ID")
            @RequestParam(required = false) Long storeId) {

        log.info("查询销售明细, startDate={}, endDate={}, storeId={}", startDate, endDate, storeId);

        List<SalesDataDTO> salesData;
        if (storeId != null) {
            salesData = salesDataService.getSalesDataByStore(storeId, startDate, endDate);
        } else {
            salesData = salesDataService.getAllSalesData(startDate, endDate);
        }

        return Result.success(salesData);
    }
}
