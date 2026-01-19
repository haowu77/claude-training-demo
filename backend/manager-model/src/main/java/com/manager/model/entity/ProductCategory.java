package com.manager.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品品类实体类 (Mock数据)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product_category")
@Schema(description = "商品品类")
public class ProductCategory extends BaseEntity {

    /**
     * 品类编码
     */
    @TableField("category_code")
    @Schema(description = "品类编码")
    private String categoryCode;

    /**
     * 品类名称
     */
    @TableField("category_name")
    @Schema(description = "品类名称")
    private String categoryName;

    /**
     * 父级品类ID, 0表示顶级
     */
    @TableField("parent_id")
    @Schema(description = "父级品类ID, 0表示顶级")
    private Long parentId;

    /**
     * 层级: 1-一级, 2-二级, 3-三级
     */
    @TableField("level")
    @Schema(description = "层级: 1-一级, 2-二级, 3-三级")
    private Integer level;

    /**
     * 排序序号
     */
    @TableField("sort_order")
    @Schema(description = "排序序号")
    private Integer sortOrder;

    /**
     * 状态: 0-禁用, 1-启用
     */
    @TableField("status")
    @Schema(description = "状态: 0-禁用, 1-启用")
    private Integer status;
}
