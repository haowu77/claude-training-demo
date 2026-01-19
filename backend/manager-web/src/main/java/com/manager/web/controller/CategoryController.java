package com.manager.web.controller;

import com.manager.common.exception.BusinessException;
import com.manager.common.result.Result;
import com.manager.common.result.ResultCode;
import com.manager.service.category.CategoryService;
import com.manager.service.dto.CategoryDTO;
import com.manager.service.dto.CategoryTreeDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 品类管理Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
@Tag(name = "品类管理", description = "商品品类相关接口")
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * 获取品类列表（平铺）
     */
    @GetMapping("/list")
    @Operation(summary = "获取品类列表", description = "获取所有品类的平铺列表")
    public Result<List<CategoryDTO>> list() {
        log.info("获取品类列表");
        List<CategoryDTO> categories = categoryService.getAllCategories();
        return Result.success(categories);
    }

    /**
     * 获取品类树
     */
    @GetMapping("/tree")
    @Operation(summary = "获取品类树", description = "获取品类的树形结构")
    public Result<List<CategoryTreeDTO>> tree() {
        log.info("获取品类树");
        List<CategoryTreeDTO> tree = categoryService.getCategoryTree();
        return Result.success(tree);
    }

    /**
     * 获取品类详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取品类详情", description = "根据ID获取品类详细信息")
    public Result<CategoryDTO> getById(
            @Parameter(description = "品类ID", required = true)
            @PathVariable Long id) {

        log.info("获取品类详情, id={}", id);

        if (id == null || id <= 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "品类ID无效");
        }

        CategoryDTO category = categoryService.getCategoryById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.NOT_FOUND, "品类不存在"));

        return Result.success(category);
    }

    /**
     * 获取子品类列表
     */
    @GetMapping("/children/{parentId}")
    @Operation(summary = "获取子品类", description = "根据父ID获取子品类列表")
    public Result<List<CategoryDTO>> getChildren(
            @Parameter(description = "父品类ID，0表示获取顶级品类", required = true)
            @PathVariable Long parentId) {

        log.info("获取子品类列表, parentId={}", parentId);
        List<CategoryDTO> children = categoryService.getCategoriesByParentId(parentId);
        return Result.success(children);
    }

    /**
     * 按层级获取品类
     */
    @GetMapping("/level/{level}")
    @Operation(summary = "按层级获取品类", description = "获取指定层级的品类列表")
    public Result<List<CategoryDTO>> getByLevel(
            @Parameter(description = "层级: 1-一级, 2-二级, 3-三级", required = true)
            @PathVariable Integer level) {

        log.info("按层级获取品类, level={}", level);

        if (level == null || level < 1 || level > 3) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "层级参数无效，支持1-3级");
        }

        List<CategoryDTO> categories = categoryService.getCategoriesByLevel(level);
        return Result.success(categories);
    }

    /**
     * 搜索品类
     */
    @GetMapping("/search")
    @Operation(summary = "搜索品类", description = "根据关键字搜索品类")
    public Result<List<CategoryDTO>> search(
            @Parameter(description = "搜索关键字", required = true)
            @RequestParam String keyword) {

        log.info("搜索品类, keyword={}", keyword);

        if (keyword == null || keyword.trim().isEmpty()) {
            return Result.success(categoryService.getAllCategories());
        }

        List<CategoryDTO> categories = categoryService.searchCategories(keyword.trim());
        return Result.success(categories);
    }

    /**
     * 批量获取品类
     */
    @GetMapping("/batch")
    @Operation(summary = "批量获取品类", description = "根据ID列表批量获取品类信息")
    public Result<List<CategoryDTO>> getBatch(
            @Parameter(description = "品类ID列表，逗号分隔", required = true)
            @RequestParam List<Long> ids) {

        log.info("批量获取品类, ids={}", ids);

        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "品类ID列表不能为空");
        }

        List<CategoryDTO> categories = categoryService.getCategoriesByIds(ids);
        return Result.success(categories);
    }

    /**
     * 获取品类统计信息
     */
    @GetMapping("/stats")
    @Operation(summary = "获取品类统计", description = "获取品类数量统计信息")
    public Result<CategoryStats> getStats() {
        log.info("获取品类统计信息");

        long total = categoryService.getCategoryCount();
        long active = categoryService.getActiveCategoryCount();

        return Result.success(new CategoryStats(total, active));
    }

    /**
     * 品类统计信息
     */
    public record CategoryStats(long total, long active) {}
}
