package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;

/**
 * 更新看板DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "更新看板请求")
public class DashboardUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "看板ID不能为空")
    @Schema(description = "看板ID", example = "1", required = true)
    private Long id;

    @Size(max = 100, message = "看板名称不能超过100个字符")
    @Schema(description = "看板名称", example = "销售数据看板")
    private String name;

    @Size(max = 500, message = "看板描述不能超过500个字符")
    @Schema(description = "看板描述", example = "展示门店销售数据的综合看板")
    private String description;

    @Schema(description = "布局配置")
    private Map<String, Object> layoutConfig;

    @Schema(description = "状态: 0-禁用, 1-启用", example = "1")
    private Integer status;

    @Schema(description = "排序序号", example = "1")
    private Integer sortOrder;
}
