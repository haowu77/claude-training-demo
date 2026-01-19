package com.manager.service.category;

import com.manager.service.dto.CategoryDTO;
import com.manager.service.dto.CategoryTreeDTO;

import java.util.List;
import java.util.Optional;

/**
 * 品类服务接口
 */
public interface CategoryService {

    /**
     * 获取所有品类列表（平铺）
     *
     * @return 品类列表
     */
    List<CategoryDTO> getAllCategories();

    /**
     * 获取品类树结构
     *
     * @return 品类树
     */
    List<CategoryTreeDTO> getCategoryTree();

    /**
     * 根据ID获取品类详情
     *
     * @param id 品类ID
     * @return 品类信息
     */
    Optional<CategoryDTO> getCategoryById(Long id);

    /**
     * 根据ID获取品类树节点（包含子节点）
     *
     * @param id 品类ID
     * @return 品类树节点
     */
    Optional<CategoryTreeDTO> getCategoryTreeById(Long id);

    /**
     * 根据父级ID获取子品类列表
     *
     * @param parentId 父级品类ID，0表示获取顶级品类
     * @return 子品类列表
     */
    List<CategoryDTO> getCategoriesByParentId(Long parentId);

    /**
     * 根据层级获取品类列表
     *
     * @param level 层级: 1-一级, 2-二级, 3-三级
     * @return 品类列表
     */
    List<CategoryDTO> getCategoriesByLevel(Integer level);

    /**
     * 根据品类ID列表获取品类信息
     *
     * @param ids 品类ID列表
     * @return 品类列表
     */
    List<CategoryDTO> getCategoriesByIds(List<Long> ids);

    /**
     * 搜索品类
     *
     * @param keyword 关键字
     * @return 品类列表
     */
    List<CategoryDTO> searchCategories(String keyword);

    /**
     * 获取品类数量
     *
     * @return 品类总数
     */
    long getCategoryCount();

    /**
     * 获取启用状态的品类数量
     *
     * @return 启用品类数
     */
    long getActiveCategoryCount();
}
