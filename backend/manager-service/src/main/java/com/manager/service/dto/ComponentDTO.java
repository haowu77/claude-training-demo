package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 看板组件DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "看板组件信息")
public class ComponentDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "组件ID", example = "1")
    private Long id;

    @Schema(description = "所属看板ID", example = "1")
    private Long dashboardId;

    @Schema(description = "所属分组ID", example = "1")
    private Long groupId;

    @Schema(description = "组件名称", example = "销售趋势图")
    private String name;

    @Schema(description = "组件类型: line_chart, bar_chart, pie_chart, metric_card, table等", example = "line_chart")
    private String type;

    @Schema(description = "组件配置")
    private Map<String, Object> config;

    @Schema(description = "数据源标识", example = "sales_data")
    private String dataSource;

    @Schema(description = "查询配置")
    private Map<String, Object> queryConfig;

    @Schema(description = "X坐标位置", example = "0")
    private Integer positionX;

    @Schema(description = "Y坐标位置", example = "0")
    private Integer positionY;

    @Schema(description = "组件宽度(栅格单位)", example = "6")
    private Integer width;

    @Schema(description = "组件高度(栅格单位)", example = "4")
    private Integer height;

    @Schema(description = "状态: 0-禁用, 1-启用", example = "1")
    private Integer status;

    @Schema(description = "排序序号", example = "1")
    private Integer sortOrder;

    @Schema(description = "创建人", example = "admin")
    private String createdBy;

    @Schema(description = "更新人", example = "admin")
    private String updatedBy;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
