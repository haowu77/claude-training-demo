package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 品类树形结构DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "品类树形结构")
public class CategoryTreeDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "品类ID", example = "1")
    private Long id;

    @Schema(description = "品类编码", example = "CAT001")
    private String categoryCode;

    @Schema(description = "品类名称", example = "饮料")
    private String categoryName;

    @Schema(description = "父级品类ID", example = "0")
    private Long parentId;

    @Schema(description = "层级: 1-一级, 2-二级, 3-三级", example = "1")
    private Integer level;

    @Schema(description = "品类图标", example = "icon-drink")
    private String icon;

    @Schema(description = "商品数量", example = "150")
    private Integer productCount;

    @Schema(description = "销售占比(%)", example = "25.50")
    private BigDecimal salesRatio;

    @Schema(description = "排序", example = "1")
    private Integer sortOrder;

    @Schema(description = "状态: 0-禁用, 1-启用", example = "1")
    private Integer status;

    @Schema(description = "子品类列表")
    private List<CategoryTreeDTO> children;
}
