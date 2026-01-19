package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 门店DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "门店信息")
public class StoreDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "门店ID", example = "1")
    private Long id;

    @Schema(description = "门店编码", example = "ST001")
    private String storeCode;

    @Schema(description = "门店名称", example = "朝阳区旗舰店")
    private String storeName;

    @Schema(description = "门店地址", example = "北京市朝阳区建国路88号")
    private String address;

    @Schema(description = "联系电话", example = "010-12345678")
    private String phone;

    @Schema(description = "店长姓名", example = "张三")
    private String managerName;

    @Schema(description = "门店状态: 1-营业中, 0-休息中", example = "1")
    private Integer status;

    @Schema(description = "今日销售额", example = "12580.50")
    private BigDecimal todaySales;

    @Schema(description = "今日订单数", example = "156")
    private Integer todayOrders;

    @Schema(description = "今日客流量", example = "320")
    private Integer todayVisitors;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
