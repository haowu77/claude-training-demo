package com.manager.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * 看板实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "dashboard", autoResultMap = true)
@Schema(description = "看板")
public class Dashboard extends BaseEntity {

    /**
     * 看板名称
     */
    @TableField("name")
    @Schema(description = "看板名称")
    private String name;

    /**
     * 看板描述
     */
    @TableField("description")
    @Schema(description = "看板描述")
    private String description;

    /**
     * 布局配置(JSON格式)
     */
    @TableField(value = "layout_config", typeHandler = JacksonTypeHandler.class)
    @Schema(description = "布局配置")
    private Map<String, Object> layoutConfig;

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

    /**
     * 用户ID - 用于权限隔离
     */
    @TableField("user_id")
    @Schema(description = "用户ID")
    private Long userId;
}
