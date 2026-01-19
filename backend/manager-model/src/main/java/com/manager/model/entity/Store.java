package com.manager.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 门店实体类 (Mock数据)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("store")
@Schema(description = "门店")
public class Store extends BaseEntity {

    /**
     * 门店编码
     */
    @TableField("store_code")
    @Schema(description = "门店编码")
    private String storeCode;

    /**
     * 门店名称
     */
    @TableField("store_name")
    @Schema(description = "门店名称")
    private String storeName;

    /**
     * 所属区域
     */
    @TableField("region")
    @Schema(description = "所属区域")
    private String region;

    /**
     * 所在城市
     */
    @TableField("city")
    @Schema(description = "所在城市")
    private String city;

    /**
     * 详细地址
     */
    @TableField("address")
    @Schema(description = "详细地址")
    private String address;

    /**
     * 店长姓名
     */
    @TableField("manager_name")
    @Schema(description = "店长姓名")
    private String managerName;

    /**
     * 店长电话
     */
    @TableField("manager_phone")
    @Schema(description = "店长电话")
    private String managerPhone;

    /**
     * 状态: 0-闭店, 1-营业中
     */
    @TableField("status")
    @Schema(description = "状态: 0-闭店, 1-营业中")
    private Integer status;

    /**
     * 开业日期
     */
    @TableField("open_date")
    @Schema(description = "开业日期")
    private LocalDate openDate;
}
