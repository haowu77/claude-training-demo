package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;

/**
 * 创建看板DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "创建看板请求")
public class DashboardCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "看板名称不能为空")
    @Size(max = 100, message = "看板名称不能超过100个字符")
    @Schema(description = "看板名称", example = "销售数据看板", required = true)
    private String name;

    @Size(max = 500, message = "看板描述不能超过500个字符")
    @Schema(description = "看板描述", example = "展示门店销售数据的综合看板")
    private String description;

    @Schema(description = "布局配置")
    private Map<String, Object> layoutConfig;

    @Schema(description = "排序序号", example = "1")
    private Integer sortOrder;
}
