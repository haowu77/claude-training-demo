package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品品类DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商品品类信息")
public class CategoryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "品类ID", example = "1")
    private Long id;

    @Schema(description = "品类编码", example = "CAT001")
    private String categoryCode;

    @Schema(description = "品类名称", example = "饮料")
    private String categoryName;

    @Schema(description = "品类图标", example = "icon-drink")
    private String icon;

    @Schema(description = "商品数量", example = "150")
    private Integer productCount;

    @Schema(description = "销售占比(%)", example = "25.50")
    private BigDecimal salesRatio;

    @Schema(description = "排序", example = "1")
    private Integer sortOrder;
}
