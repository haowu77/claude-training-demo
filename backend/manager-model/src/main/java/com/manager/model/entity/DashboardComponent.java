package com.manager.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * 看板组件实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "dashboard_component", autoResultMap = true)
@Schema(description = "看板组件")
public class DashboardComponent extends BaseEntity {

    /**
     * 所属看板ID
     */
    @TableField("dashboard_id")
    @Schema(description = "所属看板ID")
    private Long dashboardId;

    /**
     * 所属分组ID
     */
    @TableField("group_id")
    @Schema(description = "所属分组ID")
    private Long groupId;

    /**
     * 组件名称
     */
    @TableField("name")
    @Schema(description = "组件名称")
    private String name;

    /**
     * 组件类型: line_chart, bar_chart, pie_chart, metric_card, table等
     */
    @TableField("type")
    @Schema(description = "组件类型: line_chart, bar_chart, pie_chart, metric_card, table等")
    private String type;

    /**
     * 组件配置(JSON格式)
     */
    @TableField(value = "config", typeHandler = JacksonTypeHandler.class)
    @Schema(description = "组件配置")
    private Map<String, Object> config;

    /**
     * 数据源标识
     */
    @TableField("data_source")
    @Schema(description = "数据源标识")
    private String dataSource;

    /**
     * 查询配置(JSON格式)
     */
    @TableField(value = "query_config", typeHandler = JacksonTypeHandler.class)
    @Schema(description = "查询配置")
    private Map<String, Object> queryConfig;

    /**
     * X坐标位置
     */
    @TableField("position_x")
    @Schema(description = "X坐标位置")
    private Integer positionX;

    /**
     * Y坐标位置
     */
    @TableField("position_y")
    @Schema(description = "Y坐标位置")
    private Integer positionY;

    /**
     * 组件宽度(栅格单位)
     */
    @TableField("width")
    @Schema(description = "组件宽度(栅格单位)")
    private Integer width;

    /**
     * 组件高度(栅格单位)
     */
    @TableField("height")
    @Schema(description = "组件高度(栅格单位)")
    private Integer height;

    /**
     * 状态: 0-禁用, 1-启用
     */
    @TableField("status")
    @Schema(description = "状态: 0-禁用, 1-启用")
    private Integer status;

    /**
     * 排序序号
     */
    @TableField("sort_order")
    @Schema(description = "排序序号")
    private Integer sortOrder;

    /**
     * 创建人
     */
    @TableField("created_by")
    @Schema(description = "创建人")
    private String createdBy;

    /**
     * 更新人
     */
    @TableField("updated_by")
    @Schema(description = "更新人")
    private String updatedBy;
}
