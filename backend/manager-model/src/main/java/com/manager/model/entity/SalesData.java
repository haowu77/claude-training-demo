package com.manager.model.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 销售数据实体类 (Mock数据)
 * 注: 该表无逻辑删除字段，不继承BaseEntity
 */
@Data
@TableName("sales_data")
@Schema(description = "销售数据")
public class SalesData implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 门店ID
     */
    @TableField("store_id")
    @Schema(description = "门店ID")
    private Long storeId;

    /**
     * 品类ID
     */
    @TableField("category_id")
    @Schema(description = "品类ID")
    private Long categoryId;

    /**
     * 销售日期
     */
    @TableField("sales_date")
    @Schema(description = "销售日期")
    private LocalDate salesDate;

    /**
     * 销售金额
     */
    @TableField("sales_amount")
    @Schema(description = "销售金额")
    private BigDecimal salesAmount;

    /**
     * 销售数量
     */
    @TableField("sales_quantity")
    @Schema(description = "销售数量")
    private Integer salesQuantity;

    /**
     * 订单数
     */
    @TableField("order_count")
    @Schema(description = "订单数")
    private Integer orderCount;

    /**
     * 客户数
     */
    @TableField("customer_count")
    @Schema(description = "客户数")
    private Integer customerCount;

    /**
     * 退款金额
     */
    @TableField("refund_amount")
    @Schema(description = "退款金额")
    private BigDecimal refundAmount;

    /**
     * 退款单数
     */
    @TableField("refund_count")
    @Schema(description = "退款单数")
    private Integer refundCount;

    /**
     * 毛利额
     */
    @TableField("gross_profit")
    @Schema(description = "毛利额")
    private BigDecimal grossProfit;

    /**
     * 毛利率(%)
     */
    @TableField("gross_profit_rate")
    @Schema(description = "毛利率(%)")
    private BigDecimal grossProfitRate;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
