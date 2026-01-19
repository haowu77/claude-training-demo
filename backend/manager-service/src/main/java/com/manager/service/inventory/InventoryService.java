package com.manager.service.inventory;

import com.manager.service.dto.InventoryDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 库存服务接口
 */
public interface InventoryService {

    /**
     * 获取指定门店的库存数据
     *
     * @param storeId 门店ID
     * @return 库存数据列表
     */
    List<InventoryDTO> getInventoryByStore(Long storeId);

    /**
     * 获取指定门店和品类的库存数据
     *
     * @param storeId    门店ID
     * @param categoryId 品类ID
     * @return 库存数据列表
     */
    List<InventoryDTO> getInventoryByStoreAndCategory(Long storeId, Long categoryId);

    /**
     * 获取多个门店的库存汇总
     *
     * @param storeIds 门店ID列表
     * @return 库存数据列表
     */
    List<InventoryDTO> getInventoryByStores(List<Long> storeIds);

    /**
     * 获取指定品类的库存数据
     *
     * @param categoryId 品类ID
     * @return 库存数据列表
     */
    List<InventoryDTO> getInventoryByCategory(Long categoryId);

    /**
     * 获取库存总成本
     *
     * @param storeIds   门店ID列表（null表示所有门店）
     * @param categoryId 品类ID（null表示所有品类）
     * @return 库存总成本
     */
    BigDecimal getTotalInventoryCost(List<Long> storeIds, Long categoryId);

    /**
     * 计算库存周转天数
     *
     * @param storeIds   门店ID列表
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @return 库存周转天数
     */
    BigDecimal calculateInventoryTurnoverDays(List<Long> storeIds, LocalDate startDate, LocalDate endDate);

    /**
     * 获取库存预警列表（库存偏低或缺货）
     *
     * @param storeId 门店ID（null表示所有门店）
     * @return 库存预警数据
     */
    List<InventoryDTO> getInventoryAlerts(Long storeId);

    /**
     * 获取积压库存列表
     *
     * @param storeId         门店ID（null表示所有门店）
     * @param daysThreshold   库存天数阈值
     * @return 积压库存数据
     */
    List<InventoryDTO> getOverstockInventory(Long storeId, int daysThreshold);

    /**
     * 获取SKU数量
     *
     * @param storeIds   门店ID列表
     * @param categoryId 品类ID（null表示所有品类）
     * @return SKU数量
     */
    int getSkuCount(List<Long> storeIds, Long categoryId);

    /**
     * 获取有销SKU数量
     *
     * @param storeIds   门店ID列表
     * @param categoryId 品类ID
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @return 有销SKU数量
     */
    int getActiveSkuCount(List<Long> storeIds, Long categoryId, LocalDate startDate, LocalDate endDate);
}
