package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 更新看板分组DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "更新看板分组请求")
public class GroupUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "分组ID不能为空")
    @Schema(description = "分组ID", example = "1", required = true)
    private Long id;

    @Size(max = 100, message = "分组名称不能超过100个字符")
    @Schema(description = "分组名称", example = "销售数据")
    private String name;

    @Size(max = 500, message = "分组描述不能超过500个字符")
    @Schema(description = "分组描述", example = "展示销售相关的数据指标")
    private String description;

    @Schema(description = "是否折叠: 0-展开, 1-折叠", example = "0")
    private Integer collapsed;

    @Schema(description = "排序序号", example = "1")
    private Integer sortOrder;
}
