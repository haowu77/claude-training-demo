package com.manager.web.controller;

import com.manager.common.exception.BusinessException;
import com.manager.common.result.Result;
import com.manager.common.result.ResultCode;
import com.manager.service.dto.StoreDTO;
import com.manager.service.store.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 门店管理Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/store")
@RequiredArgsConstructor
@Tag(name = "门店管理", description = "门店信息相关接口")
public class StoreController {

    private final StoreService storeService;

    /**
     * 获取门店列表
     *
     * @param status 门店状态（可选）：1-营业中, 0-休息中
     * @return 门店列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取门店列表", description = "获取所有门店列表，可按状态筛选")
    public Result<List<StoreDTO>> list(
            @Parameter(description = "门店状态: 1-营业中, 0-休息中")
            @RequestParam(required = false) Integer status) {

        log.info("获取门店列表, status={}", status);

        List<StoreDTO> stores;
        if (status != null) {
            stores = storeService.getStoresByStatus(status);
        } else {
            stores = storeService.getAllStores();
        }

        return Result.success(stores);
    }

    /**
     * 获取门店详情
     *
     * @param id 门店ID
     * @return 门店详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取门店详情", description = "根据ID获取门店详细信息")
    public Result<StoreDTO> getById(
            @Parameter(description = "门店ID", required = true)
            @PathVariable Long id) {

        log.info("获取门店详情, id={}", id);

        if (id == null || id <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "门店ID无效");
        }

        StoreDTO store = storeService.getStoreById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "门店不存在"));

        return Result.success(store);
    }
}
