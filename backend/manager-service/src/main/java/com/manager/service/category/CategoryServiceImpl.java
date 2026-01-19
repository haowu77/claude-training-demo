package com.manager.service.category;

import com.manager.service.dto.CategoryDTO;
import com.manager.service.dto.CategoryTreeDTO;
import com.manager.service.mock.MockDataGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 品类服务实现类
 *
 * TODO: 对接实际数据源 - 当前使用Mock数据
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    // TODO: 对接实际数据源 - 替换为CategoryMapper或CategoryRepository
    private final MockDataGenerator mockDataGenerator;

    // TODO: 对接实际数据源 - Mock品类树数据（含层级）
    private List<CategoryTreeDTO> mockCategoryTree;

    @Override
    public List<CategoryDTO> getAllCategories() {
        log.debug("获取所有品类列表");
        // TODO: 对接实际数据源 - 替换为数据库查询
        return mockDataGenerator.getAllCategories();
    }

    @Override
    public List<CategoryTreeDTO> getCategoryTree() {
        log.debug("获取品类树结构");
        // TODO: 对接实际数据源 - 替换为数据库递归查询或CTE查询

        // 延迟初始化Mock树数据
        if (mockCategoryTree == null) {
            initMockCategoryTree();
        }

        return mockCategoryTree;
    }

    @Override
    public Optional<CategoryDTO> getCategoryById(Long id) {
        log.debug("根据ID获取品类: {}", id);
        // TODO: 对接实际数据源 - 替换为数据库查询
        return mockDataGenerator.getAllCategories().stream()
                .filter(category -> category.getId().equals(id))
                .findFirst();
    }

    @Override
    public Optional<CategoryTreeDTO> getCategoryTreeById(Long id) {
        log.debug("根据ID获取品类树节点: {}", id);
        // TODO: 对接实际数据源 - 替换为数据库递归查询

        if (mockCategoryTree == null) {
            initMockCategoryTree();
        }

        return findCategoryTreeNode(mockCategoryTree, id);
    }

    @Override
    public List<CategoryDTO> getCategoriesByParentId(Long parentId) {
        log.debug("根据父级ID获取子品类列表: {}", parentId);
        // TODO: 对接实际数据源 - 替换为数据库查询

        if (mockCategoryTree == null) {
            initMockCategoryTree();
        }

        if (parentId == null || parentId == 0) {
            // 返回顶级品类
            return mockCategoryTree.stream()
                    .map(this::treeToDto)
                    .collect(Collectors.toList());
        }

        // 查找父节点下的子节点
        Optional<CategoryTreeDTO> parentNode = findCategoryTreeNode(mockCategoryTree, parentId);
        if (parentNode.isPresent() && parentNode.get().getChildren() != null) {
            return parentNode.get().getChildren().stream()
                    .map(this::treeToDto)
                    .collect(Collectors.toList());
        }

        return Collections.emptyList();
    }

    @Override
    public List<CategoryDTO> getCategoriesByLevel(Integer level) {
        log.debug("根据层级获取品类列表: {}", level);
        // TODO: 对接实际数据源 - 替换为数据库层级查询

        if (mockCategoryTree == null) {
            initMockCategoryTree();
        }

        List<CategoryDTO> result = new ArrayList<>();
        collectCategoriesByLevel(mockCategoryTree, level, result);
        return result;
    }

    @Override
    public List<CategoryDTO> getCategoriesByIds(List<Long> ids) {
        log.debug("根据ID列表获取品类: {}", ids);
        // TODO: 对接实际数据源 - 替换为数据库批量查询
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> idSet = new HashSet<>(ids);
        return mockDataGenerator.getAllCategories().stream()
                .filter(category -> idSet.contains(category.getId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<CategoryDTO> searchCategories(String keyword) {
        log.debug("搜索品类: {}", keyword);
        // TODO: 对接实际数据源 - 替换为数据库全文搜索
        if (!StringUtils.hasText(keyword)) {
            return mockDataGenerator.getAllCategories();
        }

        String lowerKeyword = keyword.toLowerCase();
        return mockDataGenerator.getAllCategories().stream()
                .filter(category ->
                        (category.getCategoryName() != null && category.getCategoryName().toLowerCase().contains(lowerKeyword))
                                || (category.getCategoryCode() != null && category.getCategoryCode().toLowerCase().contains(lowerKeyword)))
                .collect(Collectors.toList());
    }

    @Override
    public long getCategoryCount() {
        log.debug("获取品类总数");
        // TODO: 对接实际数据源 - 替换为数据库count查询
        return mockDataGenerator.getAllCategories().size();
    }

    @Override
    public long getActiveCategoryCount() {
        log.debug("获取启用品类数量");
        // TODO: 对接实际数据源 - 替换为数据库count查询
        // Mock数据默认全部启用
        return mockDataGenerator.getAllCategories().size();
    }

    /**
     * 初始化Mock品类树数据
     * TODO: 对接实际数据源 - 从数据库构建品类树
     */
    private synchronized void initMockCategoryTree() {
        if (mockCategoryTree != null) {
            return;
        }

        // 构建带层级的品类树Mock数据
        mockCategoryTree = new ArrayList<>();
        List<CategoryDTO> categories = mockDataGenerator.getAllCategories();

        // 将平铺的品类转换为一级品类，并添加子品类
        for (int i = 0; i < categories.size(); i++) {
            CategoryDTO category = categories.get(i);

            CategoryTreeDTO treeNode = CategoryTreeDTO.builder()
                    .id(category.getId())
                    .categoryCode(category.getCategoryCode())
                    .categoryName(category.getCategoryName())
                    .parentId(0L)
                    .level(1)
                    .icon(category.getIcon())
                    .productCount(category.getProductCount())
                    .salesRatio(category.getSalesRatio())
                    .sortOrder(category.getSortOrder())
                    .status(1)
                    .children(generateMockSubCategories(category, i))
                    .build();

            mockCategoryTree.add(treeNode);
        }
    }

    /**
     * 生成Mock子品类
     * TODO: 对接实际数据源 - 从数据库获取子品类
     */
    private List<CategoryTreeDTO> generateMockSubCategories(CategoryDTO parentCategory, int index) {
        List<CategoryTreeDTO> subCategories = new ArrayList<>();

        // 为前5个一级品类生成子品类
        if (index < 5) {
            String[] subNames = getSubCategoryNames(parentCategory.getCategoryName());

            for (int i = 0; i < subNames.length; i++) {
                Long subId = parentCategory.getId() * 100 + i + 1;
                BigDecimal subRatio = parentCategory.getSalesRatio()
                        .divide(BigDecimal.valueOf(subNames.length), 2, java.math.RoundingMode.HALF_UP);

                CategoryTreeDTO subCategory = CategoryTreeDTO.builder()
                        .id(subId)
                        .categoryCode(parentCategory.getCategoryCode() + "-" + String.format("%02d", i + 1))
                        .categoryName(subNames[i])
                        .parentId(parentCategory.getId())
                        .level(2)
                        .icon(parentCategory.getIcon())
                        .productCount(parentCategory.getProductCount() / subNames.length)
                        .salesRatio(subRatio)
                        .sortOrder(i + 1)
                        .status(1)
                        .children(null)
                        .build();

                subCategories.add(subCategory);
            }
        }

        return subCategories.isEmpty() ? null : subCategories;
    }

    /**
     * 获取子品类名称
     * TODO: 对接实际数据源
     */
    private String[] getSubCategoryNames(String parentName) {
        // TODO: 对接实际数据源 - Mock子品类名称
        return switch (parentName) {
            case "饮料" -> new String[]{"碳酸饮料", "果汁饮料", "茶饮料", "功能饮料", "矿泉水"};
            case "零食" -> new String[]{"膨化食品", "糖果巧克力", "坚果炒货", "饼干糕点"};
            case "日用品" -> new String[]{"纸品", "清洁用品", "家居用品"};
            case "鲜食" -> new String[]{"便当", "关东煮", "包子馒头", "三明治"};
            case "烟酒" -> new String[]{"香烟", "白酒", "啤酒", "红酒"};
            default -> new String[]{};
        };
    }

    /**
     * 在品类树中递归查找节点
     */
    private Optional<CategoryTreeDTO> findCategoryTreeNode(List<CategoryTreeDTO> nodes, Long id) {
        if (nodes == null || nodes.isEmpty()) {
            return Optional.empty();
        }

        for (CategoryTreeDTO node : nodes) {
            if (node.getId().equals(id)) {
                return Optional.of(node);
            }

            if (node.getChildren() != null) {
                Optional<CategoryTreeDTO> found = findCategoryTreeNode(node.getChildren(), id);
                if (found.isPresent()) {
                    return found;
                }
            }
        }

        return Optional.empty();
    }

    /**
     * 递归收集指定层级的品类
     */
    private void collectCategoriesByLevel(List<CategoryTreeDTO> nodes, Integer level, List<CategoryDTO> result) {
        if (nodes == null || nodes.isEmpty()) {
            return;
        }

        for (CategoryTreeDTO node : nodes) {
            if (node.getLevel().equals(level)) {
                result.add(treeToDto(node));
            }

            if (node.getChildren() != null) {
                collectCategoriesByLevel(node.getChildren(), level, result);
            }
        }
    }

    /**
     * 将树节点转换为DTO
     */
    private CategoryDTO treeToDto(CategoryTreeDTO treeNode) {
        return CategoryDTO.builder()
                .id(treeNode.getId())
                .categoryCode(treeNode.getCategoryCode())
                .categoryName(treeNode.getCategoryName())
                .icon(treeNode.getIcon())
                .productCount(treeNode.getProductCount())
                .salesRatio(treeNode.getSalesRatio())
                .sortOrder(treeNode.getSortOrder())
                .build();
    }
}
