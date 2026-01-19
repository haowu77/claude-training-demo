package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 指标数据DTO
 * 包含经理人看板的16个核心指标
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "指标数据")
public class MetricsDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    // ==================== 销售相关指标 ====================

    @Schema(description = "销售额", example = "125800.50")
    private BigDecimal salesAmount;

    @Schema(description = "毛利额", example = "37740.15")
    private BigDecimal grossProfit;

    @Schema(description = "毛利率(%)", example = "30.00")
    private BigDecimal grossProfitRate;

    @Schema(description = "净毛额（扣除促销后的毛利）", example = "35000.00")
    private BigDecimal netGrossProfit;

    @Schema(description = "销售量（件数）", example = "2580")
    private Integer salesQuantity;

    // ==================== 客户相关指标 ====================

    @Schema(description = "客单数（交易笔数）", example = "156")
    private Integer customerCount;

    @Schema(description = "客单价", example = "806.41")
    private BigDecimal avgCustomerPrice;

    // ==================== 废弃相关指标 ====================

    @Schema(description = "废弃额", example = "1580.00")
    private BigDecimal wasteAmount;

    @Schema(description = "废弃量（件数）", example = "32")
    private Integer wasteQuantity;

    @Schema(description = "废弃率(%)", example = "1.26")
    private BigDecimal wasteRate;

    // ==================== 库存相关指标 ====================

    @Schema(description = "库存成本额", example = "258000.00")
    private BigDecimal inventoryCost;

    @Schema(description = "库存周转天数", example = "15.5")
    private BigDecimal inventoryTurnoverDays;

    // ==================== 经营相关指标 ====================

    @Schema(description = "渗透率(%)（购买该品类的客户占比）", example = "45.50")
    private BigDecimal penetrationRate;

    @Schema(description = "复购率(%)（重复购买的客户占比）", example = "32.00")
    private BigDecimal repurchaseRate;

    @Schema(description = "连带购买率(%)（同时购买多个品类的比例）", example = "28.50")
    private BigDecimal crossSellRate;

    @Schema(description = "经营SKU数", example = "1580")
    private Integer skuCount;

    // ==================== 同比环比 ====================

    @Schema(description = "销售额同比增长(%)", example = "12.50")
    private BigDecimal salesYoyGrowth;

    @Schema(description = "销售额环比增长(%)", example = "5.30")
    private BigDecimal salesMomGrowth;

    @Schema(description = "毛利额同比增长(%)", example = "10.20")
    private BigDecimal grossProfitYoyGrowth;

    @Schema(description = "毛利额环比增长(%)", example = "3.80")
    private BigDecimal grossProfitMomGrowth;
}
