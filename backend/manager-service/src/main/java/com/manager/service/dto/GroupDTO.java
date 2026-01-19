package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 看板分组DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "看板分组信息")
public class GroupDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "分组ID", example = "1")
    private Long id;

    @Schema(description = "所属看板ID", example = "1")
    private Long dashboardId;

    @Schema(description = "分组名称", example = "销售数据")
    private String name;

    @Schema(description = "分组描述", example = "展示销售相关的数据指标")
    private String description;

    @Schema(description = "是否折叠: 0-展开, 1-折叠", example = "0")
    private Integer collapsed;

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

    @Schema(description = "分组内的组件列表")
    private List<ComponentDTO> components;
}
