package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 看板DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "看板信息")
public class DashboardDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "看板ID", example = "1")
    private Long id;

    @Schema(description = "看板名称", example = "销售数据看板")
    private String name;

    @Schema(description = "看板描述", example = "展示门店销售数据的综合看板")
    private String description;

    @Schema(description = "布局配置")
    private Map<String, Object> layoutConfig;

    @Schema(description = "状态: 0-禁用, 1-启用", example = "1")
    private Integer status;

    @Schema(description = "排序序号", example = "1")
    private Integer sortOrder;

    @Schema(description = "创建人", example = "admin")
    private String createdBy;

    @Schema(description = "更新人", example = "admin")
    private String updatedBy;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    @Schema(description = "看板包含的分组列表")
    private List<GroupDTO> groups;

    @Schema(description = "看板包含的组件列表")
    private List<ComponentDTO> components;
}
