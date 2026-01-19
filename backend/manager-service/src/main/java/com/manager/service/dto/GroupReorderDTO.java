package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 分组排序DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "分组排序请求")
public class GroupReorderDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "看板ID不能为空")
    @Schema(description = "所属看板ID", example = "1", required = true)
    private Long dashboardId;

    @NotEmpty(message = "分组ID列表不能为空")
    @Schema(description = "按顺序排列的分组ID列表", required = true)
    private List<Long> groupIds;
}
