package com.manager.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 看板分组实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dashboard_group")
@Schema(description = "看板分组")
public class DashboardGroup extends BaseEntity {

    /**
     * 所属看板ID
     */
    @TableField("dashboard_id")
    @Schema(description = "所属看板ID")
    private Long dashboardId;

    /**
     * 分组名称
     */
    @TableField("name")
    @Schema(description = "分组名称")
    private String name;

    /**
     * 分组描述
     */
    @TableField("description")
    @Schema(description = "分组描述")
    private String description;

    /**
     * 是否折叠: 0-展开, 1-折叠
     */
    @TableField("collapsed")
    @Schema(description = "是否折叠: 0-展开, 1-折叠")
    private Integer collapsed;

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
