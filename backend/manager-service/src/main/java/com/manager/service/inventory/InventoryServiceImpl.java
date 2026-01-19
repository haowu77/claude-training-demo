package com.manager.service.inventory;

import com.manager.service.dto.InventoryDTO;
import com.manager.service.mock.MockDataGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 库存服务实现类
 *
 * TODO: 对接实际数据源 - 当前使用Mock数据
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    // TODO: 对接实际数据源 - 替换为InventoryMapper或InventoryRepository
    private final MockDataGenerator mockDataGenerator;

    @Override
    public List<InventoryDTO> getInventoryByStore(Long storeId) {
        log.debug("获取门店库存数据, storeId={}", storeId);
        // TODO: 对接实际数据源 - 替换为数据库查询
        return generateMockInventoryData(storeId, null);
    }

    @Override
    public List<InventoryDTO> getInventoryByStoreAndCategory(Long storeId, Long categoryId) {
        log.debug("获取门店品类库存数据, storeId={}, categoryId={}", storeId, categoryId);
        // TODO: 对接实际数据源 - 替换为数据库查询
        return generateMockInventoryData(storeId, categoryId);
    }

    @Override
    public List<InventoryDTO> getInventoryByStores(List<Long> storeIds) {
        log.debug("获取多门店库存数据, storeIds={}", storeIds);
        // TODO: 对接实际数据源 - 替换为数据库批量查询

        List<InventoryDTO> result = new ArrayList<>();
        if (storeIds != null) {
            for (Long storeId : storeIds) {
                result.addAll(generateMockInventoryData(storeId, null));
            }
        }
        return result;
    }

    @Override
    public List<InventoryDTO> getInventoryByCategory(Long categoryId) {
        log.debug("获取品类库存数据, categoryId={}", categoryId);
        // TODO: 对接实际数据源 - 替换为数据库查询

        List<InventoryDTO> result = new ArrayList<>();
        // Mock: 为所有门店生成该品类的库存数据
        for (int i = 1; i <= 10; i++) {
            result.addAll(generateMockInventoryData((long) i, categoryId));
        }
        return result;
    }

    @Override
    public BigDecimal getTotalInventoryCost(List<Long> storeIds, Long categoryId) {
        log.debug("获取库存总成本, storeIds={}, categoryId={}", storeIds, categoryId);
        // TODO: 对接实际数据源 - 替换为数据库聚合查询

        // Mock: 基于门店数和品类计算估算值
        int storeCount = storeIds != null ? storeIds.size() : 10;
        BigDecimal baseValue = new BigDecimal("50000");

        if (categoryId != null) {
            // 单品类的库存成本
            return baseValue.multiply(BigDecimal.valueOf(storeCount))
                    .divide(BigDecimal.valueOf(10), 2, RoundingMode.HALF_UP);
        }

        // 所有品类的库存成本
        return baseValue.multiply(BigDecimal.valueOf(storeCount));
    }

    @Override
    public BigDecimal calculateInventoryTurnoverDays(List<Long> storeIds, LocalDate startDate, LocalDate endDate) {
        log.debug("计算库存周转天数, storeIds={}, startDate={}, endDate={}", storeIds, startDate, endDate);
        // TODO: 对接实际数据源 - 需要结合销售数据和库存数据计算

        // Mock: 返回一个合理的库存周转天数（10-20天）
        return new BigDecimal(ThreadLocalRandom.current().nextDouble(10, 20))
                .setScale(1, RoundingMode.HALF_UP);
    }

    @Override
    public List<InventoryDTO> getInventoryAlerts(Long storeId) {
        log.debug("获取库存预警列表, storeId={}", storeId);
        // TODO: 对接实际数据源 - 查询库存状态为偏低或缺货的数据

        List<InventoryDTO> alerts = new ArrayList<>();

        // Mock: 生成一些库存预警数据
        for (int i = 0; i < 5; i++) {
            alerts.add(InventoryDTO.builder()
                    .id((long) (1000 + i))
                    .storeId(storeId != null ? storeId : 1L)
                    .categoryId((long) (i % 5 + 1))
                    .skuCode("SKU" + String.format("%05d", 1000 + i))
                    .productName("库存预警商品" + (i + 1))
                    .date(LocalDate.now())
                    .stockQuantity(ThreadLocalRandom.current().nextInt(0, 20))
                    .unitCost(randomBigDecimal(5, 50))
                    .stockCost(randomBigDecimal(50, 500))
                    .safetyStock(50)
                    .stockStatus(ThreadLocalRandom.current().nextBoolean() ? 2 : 3) // 偏低或缺货
                    .build());
        }

        return alerts;
    }

    @Override
    public List<InventoryDTO> getOverstockInventory(Long storeId, int daysThreshold) {
        log.debug("获取积压库存列表, storeId={}, daysThreshold={}", storeId, daysThreshold);
        // TODO: 对接实际数据源 - 查询库存天数超过阈值的数据

        List<InventoryDTO> overstocks = new ArrayList<>();

        // Mock: 生成一些积压库存数据
        for (int i = 0; i < 3; i++) {
            int stockDays = daysThreshold + ThreadLocalRandom.current().nextInt(10, 30);
            overstocks.add(InventoryDTO.builder()
                    .id((long) (2000 + i))
                    .storeId(storeId != null ? storeId : 1L)
                    .categoryId((long) (i % 5 + 1))
                    .skuCode("SKU" + String.format("%05d", 2000 + i))
                    .productName("积压商品" + (i + 1))
                    .date(LocalDate.now())
                    .stockQuantity(ThreadLocalRandom.current().nextInt(100, 500))
                    .unitCost(randomBigDecimal(10, 100))
                    .stockCost(randomBigDecimal(1000, 10000))
                    .stockDays(stockDays)
                    .lastOutDate(LocalDate.now().minusDays(stockDays))
                    .stockStatus(4) // 积压
                    .build());
        }

        return overstocks;
    }

    @Override
    public int getSkuCount(List<Long> storeIds, Long categoryId) {
        log.debug("获取SKU数量, storeIds={}, categoryId={}", storeIds, categoryId);
        // TODO: 对接实际数据源 - 替换为数据库count查询

        // Mock: 基于门店数和品类计算SKU数
        int storeCount = storeIds != null ? storeIds.size() : 10;

        if (categoryId != null) {
            // 单品类的SKU数（每个门店约50-150个SKU）
            return storeCount * ThreadLocalRandom.current().nextInt(50, 150);
        }

        // 所有品类的SKU数（每个门店约1500个SKU）
        return storeCount * 150;
    }

    @Override
    public int getActiveSkuCount(List<Long> storeIds, Long categoryId, LocalDate startDate, LocalDate endDate) {
        log.debug("获取有销SKU数量, storeIds={}, categoryId={}, startDate={}, endDate={}",
                storeIds, categoryId, startDate, endDate);
        // TODO: 对接实际数据源 - 从销售明细统计有销售的SKU

        // Mock: 有销SKU约为总SKU的70-85%
        int totalSku = getSkuCount(storeIds, categoryId);
        double activeRate = 0.70 + ThreadLocalRandom.current().nextDouble(0.15);
        return (int) (totalSku * activeRate);
    }

    /**
     * 生成Mock库存数据
     * TODO: 对接实际数据源 - 从数据库获取真实库存数据
     */
    private List<InventoryDTO> generateMockInventoryData(Long storeId, Long categoryId) {
        List<InventoryDTO> inventoryList = new ArrayList<>();

        // 确定要生成的品类
        List<Long> categoryIds;
        if (categoryId != null) {
            categoryIds = List.of(categoryId);
        } else {
            categoryIds = List.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L);
        }

        String[] productNames = {
                "可口可乐500ml", "百事可乐500ml", "农夫山泉550ml", "怡宝纯净水550ml",
                "乐事薯片75g", "好丽友派6枚装", "奥利奥夹心饼干", "德芙巧克力",
                "蓝月亮洗衣液", "立白洗洁精", "心相印抽纸", "维达卷纸",
                "便当A套餐", "关东煮套餐", "三明治", "包子6个装"
        };

        long id = 1;
        for (Long catId : categoryIds) {
            // 每个品类生成3-5个SKU
            int skuCount = ThreadLocalRandom.current().nextInt(3, 6);
            for (int i = 0; i < skuCount; i++) {
                int stockQuantity = ThreadLocalRandom.current().nextInt(10, 200);
                BigDecimal unitCost = randomBigDecimal(2, 50);
                int stockDays = ThreadLocalRandom.current().nextInt(1, 30);

                // 随机库存状态
                int stockStatus;
                if (stockQuantity < 20) {
                    stockStatus = stockQuantity == 0 ? 3 : 2; // 缺货或偏低
                } else if (stockDays > 20) {
                    stockStatus = 4; // 积压
                } else {
                    stockStatus = 1; // 正常
                }

                InventoryDTO inventory = InventoryDTO.builder()
                        .id(storeId * 1000 + id++)
                        .storeId(storeId)
                        .categoryId(catId)
                        .skuCode("SKU" + String.format("%05d", storeId * 100 + i))
                        .productName(productNames[(int) ((catId - 1) * 2 + i) % productNames.length])
                        .date(LocalDate.now())
                        .stockQuantity(stockQuantity)
                        .unitCost(unitCost)
                        .stockCost(unitCost.multiply(BigDecimal.valueOf(stockQuantity)).setScale(2, RoundingMode.HALF_UP))
                        .lastInDate(LocalDate.now().minusDays(ThreadLocalRandom.current().nextInt(1, 10)))
                        .lastOutDate(LocalDate.now().minusDays(ThreadLocalRandom.current().nextInt(0, 5)))
                        .stockDays(stockDays)
                        .safetyStock(ThreadLocalRandom.current().nextInt(20, 50))
                        .stockStatus(stockStatus)
                        .build();

                inventoryList.add(inventory);
            }
        }

        return inventoryList;
    }

    /**
     * 生成随机BigDecimal
     */
    private BigDecimal randomBigDecimal(int min, int max) {
        double value = ThreadLocalRandom.current().nextDouble(min, max);
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }
}
