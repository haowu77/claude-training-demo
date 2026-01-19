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
 * 销售数据DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "销售数据信息")
public class SalesDataDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "数据ID", example = "1")
    private Long id;

    @Schema(description = "门店ID", example = "1")
    private Long storeId;

    @Schema(description = "日期", example = "2024-01-15")
    private LocalDate date;

    @Schema(description = "销售额", example = "15680.50")
    private BigDecimal salesAmount;

    @Schema(description = "订单数", example = "180")
    private Integer orderCount;

    @Schema(description = "客流量", example = "350")
    private Integer visitorCount;

    @Schema(description = "客单价", example = "87.11")
    private BigDecimal avgOrderAmount;

    @Schema(description = "转化率(%)", example = "51.43")
    private BigDecimal conversionRate;

    @Schema(description = "同比增长(%)", example = "12.50")
    private BigDecimal yoyGrowth;

    @Schema(description = "环比增长(%)", example = "5.30")
    private BigDecimal momGrowth;
}
