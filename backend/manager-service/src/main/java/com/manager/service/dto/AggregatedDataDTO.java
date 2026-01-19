package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 聚合数据DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "聚合数据")
public class AggregatedDataDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    // ==================== 维度信息 ====================

    @Schema(description = "聚合维度", example = "STORE")
    private AggregationDimension dimension;

    @Schema(description = "维度值（门店ID/品类ID等）", example = "1")
    private String dimensionValue;

    @Schema(description = "维度名称", example = "朝阳区旗舰店")
    private String dimensionName;

    @Schema(description = "日期（按天聚合时）")
    private LocalDate date;

    @Schema(description = "周次（按周聚合时）", example = "2024-W03")
    private String weekLabel;

    @Schema(description = "月份（按月聚合时）", example = "2024-01")
    private String monthLabel;

    // ==================== 汇总值 ====================

    @Schema(description = "汇总-销售额", example = "125800.50")
    private BigDecimal sumSalesAmount;

    @Schema(description = "汇总-销售量", example = "2580")
    private Integer sumSalesQuantity;

    @Schema(description = "汇总-毛利额", example = "37740.15")
    private BigDecimal sumGrossProfit;

    @Schema(description = "汇总-客单数", example = "1560")
    private Integer sumCustomerCount;

    @Schema(description = "汇总-废弃额", example = "1580.00")
    private BigDecimal sumWasteAmount;

    // ==================== 日均值 ====================

    @Schema(description = "日均-销售额", example = "4193.35")
    private BigDecimal dailyAvgSalesAmount;

    @Schema(description = "日均-销售量", example = "86")
    private BigDecimal dailyAvgSalesQuantity;

    @Schema(description = "日均-毛利额", example = "1258.01")
    private BigDecimal dailyAvgGrossProfit;

    @Schema(description = "日均-客单数", example = "52")
    private BigDecimal dailyAvgCustomerCount;

    // ==================== 店均值 ====================

    @Schema(description = "店均-销售额", example = "12580.05")
    private BigDecimal storeAvgSalesAmount;

    @Schema(description = "店均-销售量", example = "258")
    private BigDecimal storeAvgSalesQuantity;

    @Schema(description = "店均-毛利额", example = "3774.02")
    private BigDecimal storeAvgGrossProfit;

    @Schema(description = "店均-客单数", example = "156")
    private BigDecimal storeAvgCustomerCount;

    // ==================== 店均日均值 ====================

    @Schema(description = "店均日均-销售额", example = "419.34")
    private BigDecimal storeDailyAvgSalesAmount;

    @Schema(description = "店均日均-销售量", example = "8.6")
    private BigDecimal storeDailyAvgSalesQuantity;

    @Schema(description = "店均日均-毛利额", example = "125.80")
    private BigDecimal storeDailyAvgGrossProfit;

    @Schema(description = "店均日均-客单数", example = "5.2")
    private BigDecimal storeDailyAvgCustomerCount;

    // ==================== 门店数和天数 ====================

    @Schema(description = "门店数", example = "10")
    private Integer storeCount;

    @Schema(description = "统计天数", example = "30")
    private Integer dayCount;

    /**
     * 聚合维度枚举
     */
    public enum AggregationDimension {
        TOTAL,      // 汇总
        STORE,      // 按门店
        CATEGORY,   // 按品类
        DATE,       // 按日期
        WEEK,       // 按周
        MONTH       // 按月
    }
}
