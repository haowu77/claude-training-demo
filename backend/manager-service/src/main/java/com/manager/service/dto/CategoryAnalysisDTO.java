package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 品类分析DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "品类分析数据")
public class CategoryAnalysisDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "品类ID", example = "1")
    private Long categoryId;

    @Schema(description = "品类名称", example = "饮料")
    private String categoryName;

    @Schema(description = "品类编码", example = "CAT001")
    private String categoryCode;

    // ==================== 销售指标 ====================

    @Schema(description = "销售额", example = "125800.50")
    private BigDecimal salesAmount;

    @Schema(description = "销售占比(%)", example = "22.50")
    private BigDecimal salesRatio;

    @Schema(description = "销售量", example = "2580")
    private Integer salesQuantity;

    @Schema(description = "毛利额", example = "37740.15")
    private BigDecimal grossProfit;

    @Schema(description = "毛利率(%)", example = "30.00")
    private BigDecimal grossProfitRate;

    // ==================== 客户指标 ====================

    @Schema(description = "购买客户数", example = "1200")
    private Integer buyerCount;

    @Schema(description = "渗透率(%)", example = "45.50")
    private BigDecimal penetrationRate;

    @Schema(description = "复购率(%)", example = "32.00")
    private BigDecimal repurchaseRate;

    @Schema(description = "连带购买率(%)", example = "28.50")
    private BigDecimal crossSellRate;

    // ==================== 库存指标 ====================

    @Schema(description = "经营SKU数", example = "150")
    private Integer skuCount;

    @Schema(description = "有销SKU数", example = "120")
    private Integer activeSku;

    @Schema(description = "动销率(%)", example = "80.00")
    private BigDecimal sellThroughRate;

    @Schema(description = "库存成本", example = "50000.00")
    private BigDecimal inventoryCost;

    @Schema(description = "库存周转天数", example = "15.5")
    private BigDecimal inventoryTurnoverDays;

    // ==================== 废弃指标 ====================

    @Schema(description = "废弃额", example = "1580.00")
    private BigDecimal wasteAmount;

    @Schema(description = "废弃率(%)", example = "1.26")
    private BigDecimal wasteRate;

    // ==================== 同比环比 ====================

    @Schema(description = "销售额同比增长(%)", example = "12.50")
    private BigDecimal salesYoyGrowth;

    @Schema(description = "销售额环比增长(%)", example = "5.30")
    private BigDecimal salesMomGrowth;

    @Schema(description = "排名", example = "1")
    private Integer ranking;
}
