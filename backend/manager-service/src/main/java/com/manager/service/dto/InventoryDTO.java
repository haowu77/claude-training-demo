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
 * 库存数据DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "库存数据")
public class InventoryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "数据ID", example = "1")
    private Long id;

    @Schema(description = "门店ID", example = "1")
    private Long storeId;

    @Schema(description = "品类ID", example = "1")
    private Long categoryId;

    @Schema(description = "SKU编码", example = "SKU001")
    private String skuCode;

    @Schema(description = "商品名称", example = "可口可乐500ml")
    private String productName;

    @Schema(description = "日期", example = "2024-01-15")
    private LocalDate date;

    @Schema(description = "库存数量", example = "100")
    private Integer stockQuantity;

    @Schema(description = "库存成本单价", example = "2.50")
    private BigDecimal unitCost;

    @Schema(description = "库存成本金额", example = "250.00")
    private BigDecimal stockCost;

    @Schema(description = "最近入库日期")
    private LocalDate lastInDate;

    @Schema(description = "最近出库日期")
    private LocalDate lastOutDate;

    @Schema(description = "库存天数", example = "15")
    private Integer stockDays;

    @Schema(description = "安全库存", example = "50")
    private Integer safetyStock;

    @Schema(description = "库存状态: 1-正常, 2-偏低, 3-缺货, 4-积压")
    private Integer stockStatus;
}
