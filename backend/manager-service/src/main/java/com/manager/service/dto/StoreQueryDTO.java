package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 门店查询条件DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "门店查询条件")
public class StoreQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "搜索关键字（门店名称/编码/地址）", example = "朝阳")
    private String keyword;

    @Schema(description = "门店状态: 1-营业中, 0-休息中")
    private Integer status;

    @Schema(description = "区域/城区", example = "朝阳区")
    private String region;

    @Schema(description = "城市", example = "北京市")
    private String city;

    @Schema(description = "当前页码", example = "1")
    @Builder.Default
    private Integer pageNum = 1;

    @Schema(description = "每页大小", example = "10")
    @Builder.Default
    private Integer pageSize = 10;

    @Schema(description = "排序字段", example = "todaySales")
    private String sortField;

    @Schema(description = "排序方向: asc/desc", example = "desc")
    @Builder.Default
    private String sortOrder = "desc";
}
