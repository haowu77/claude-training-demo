package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * 指标查询条件DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "指标查询条件")
public class MetricsQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "门店ID列表")
    private List<Long> storeIds;

    @Schema(description = "品类ID列表")
    private List<Long> categoryIds;

    @Schema(description = "开始日期", example = "2024-01-01")
    private LocalDate startDate;

    @Schema(description = "结束日期", example = "2024-01-31")
    private LocalDate endDate;

    @Schema(description = "时间粒度: DAY-按天, WEEK-按周, MONTH-按月", example = "DAY")
    private TimeRangeDTO.TimeGranularity granularity;

    @Schema(description = "聚合维度: TOTAL-汇总, STORE-按门店, CATEGORY-按品类", example = "TOTAL")
    private AggregatedDataDTO.AggregationDimension aggregationDimension;

    @Schema(description = "指标列表（指定要查询的指标）")
    private List<String> metricNames;

    @Schema(description = "是否包含同比数据", example = "true")
    @Builder.Default
    private Boolean includeYoy = false;

    @Schema(description = "是否包含环比数据", example = "true")
    @Builder.Default
    private Boolean includeMom = false;

    /**
     * 创建默认查询（今天全部门店全部品类）
     */
    public static MetricsQueryDTO defaultQuery() {
        LocalDate today = LocalDate.now();
        return MetricsQueryDTO.builder()
                .startDate(today)
                .endDate(today)
                .granularity(TimeRangeDTO.TimeGranularity.DAY)
                .aggregationDimension(AggregatedDataDTO.AggregationDimension.TOTAL)
                .includeYoy(false)
                .includeMom(false)
                .build();
    }

    /**
     * 创建本月查询
     */
    public static MetricsQueryDTO thisMonthQuery() {
        LocalDate today = LocalDate.now();
        return MetricsQueryDTO.builder()
                .startDate(today.withDayOfMonth(1))
                .endDate(today)
                .granularity(TimeRangeDTO.TimeGranularity.MONTH)
                .aggregationDimension(AggregatedDataDTO.AggregationDimension.TOTAL)
                .includeYoy(true)
                .includeMom(true)
                .build();
    }
}
