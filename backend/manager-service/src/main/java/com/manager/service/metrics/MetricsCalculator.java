package com.manager.service.metrics;

import com.manager.service.dto.MetricsDTO;
import com.manager.service.dto.SalesDataDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 指标计算引擎
 * 负责计算经理人看板的16个核心指标
 *
 * 指标列表：
 * 1. 销售额 - salesAmount
 * 2. 毛利额 - grossProfit
 * 3. 毛利率 - grossProfitRate
 * 4. 净毛额 - netGrossProfit
 * 5. 销售量 - salesQuantity
 * 6. 客单数 - customerCount
 * 7. 客单价 - avgCustomerPrice
 * 8. 废弃额 - wasteAmount
 * 9. 废弃量 - wasteQuantity
 * 10. 废弃率 - wasteRate
 * 11. 库存成本额 - inventoryCost
 * 12. 库存周转天数 - inventoryTurnoverDays
 * 13. 渗透率 - penetrationRate
 * 14. 复购率 - repurchaseRate
 * 15. 连带购买率 - crossSellRate
 * 16. 经营SKU数 - skuCount
 *
 * TODO: 对接实际数据源 - 当前使用Mock计算逻辑
 */
@Slf4j
@Component
public class MetricsCalculator {

    // 默认毛利率（用于Mock计算）
    private static final BigDecimal DEFAULT_GROSS_PROFIT_RATE = new BigDecimal("30.00");

    // 默认促销扣除比例
    private static final BigDecimal PROMOTION_DEDUCTION_RATE = new BigDecimal("0.08");

    // 默认废弃率
    private static final BigDecimal DEFAULT_WASTE_RATE = new BigDecimal("1.50");

    /**
     * 根据销售数据计算所有指标
     *
     * @param salesDataList 销售数据列表
     * @return 计算后的指标
     */
    public MetricsDTO calculateMetrics(List<SalesDataDTO> salesDataList) {
        log.debug("开始计算指标, 数据条数: {}", salesDataList != null ? salesDataList.size() : 0);

        if (salesDataList == null || salesDataList.isEmpty()) {
            return createEmptyMetrics();
        }

        // TODO: 对接实际数据源 - 以下为Mock计算逻辑

        // 1. 计算销售额（汇总）
        BigDecimal salesAmount = calculateSalesAmount(salesDataList);

        // 2. 计算毛利额
        BigDecimal grossProfit = calculateGrossProfit(salesAmount);

        // 3. 计算毛利率
        BigDecimal grossProfitRate = calculateGrossProfitRate(salesAmount, grossProfit);

        // 4. 计算净毛额
        BigDecimal netGrossProfit = calculateNetGrossProfit(grossProfit);

        // 5. 计算销售量
        Integer salesQuantity = calculateSalesQuantity(salesDataList);

        // 6. 计算客单数
        Integer customerCount = calculateCustomerCount(salesDataList);

        // 7. 计算客单价
        BigDecimal avgCustomerPrice = calculateAvgCustomerPrice(salesAmount, customerCount);

        // 8. 计算废弃额
        BigDecimal wasteAmount = calculateWasteAmount(salesAmount);

        // 9. 计算废弃量
        Integer wasteQuantity = calculateWasteQuantity(salesQuantity);

        // 10. 计算废弃率
        BigDecimal wasteRate = calculateWasteRate(salesAmount, wasteAmount);

        // 11. 计算库存成本额
        BigDecimal inventoryCost = calculateInventoryCost(salesAmount);

        // 12. 计算库存周转天数
        BigDecimal inventoryTurnoverDays = calculateInventoryTurnoverDays(salesAmount, inventoryCost, salesDataList.size());

        // 13. 计算渗透率
        BigDecimal penetrationRate = calculatePenetrationRate(salesDataList);

        // 14. 计算复购率
        BigDecimal repurchaseRate = calculateRepurchaseRate(salesDataList);

        // 15. 计算连带购买率
        BigDecimal crossSellRate = calculateCrossSellRate(salesDataList);

        // 16. 计算经营SKU数
        Integer skuCount = calculateSkuCount(salesDataList);

        // 计算同比环比（Mock数据）
        BigDecimal salesYoyGrowth = calculateAvgYoyGrowth(salesDataList);
        BigDecimal salesMomGrowth = calculateAvgMomGrowth(salesDataList);

        return MetricsDTO.builder()
                .salesAmount(salesAmount)
                .grossProfit(grossProfit)
                .grossProfitRate(grossProfitRate)
                .netGrossProfit(netGrossProfit)
                .salesQuantity(salesQuantity)
                .customerCount(customerCount)
                .avgCustomerPrice(avgCustomerPrice)
                .wasteAmount(wasteAmount)
                .wasteQuantity(wasteQuantity)
                .wasteRate(wasteRate)
                .inventoryCost(inventoryCost)
                .inventoryTurnoverDays(inventoryTurnoverDays)
                .penetrationRate(penetrationRate)
                .repurchaseRate(repurchaseRate)
                .crossSellRate(crossSellRate)
                .skuCount(skuCount)
                .salesYoyGrowth(salesYoyGrowth)
                .salesMomGrowth(salesMomGrowth)
                .grossProfitYoyGrowth(salesYoyGrowth.multiply(new BigDecimal("0.9")).setScale(2, RoundingMode.HALF_UP))
                .grossProfitMomGrowth(salesMomGrowth.multiply(new BigDecimal("0.9")).setScale(2, RoundingMode.HALF_UP))
                .build();
    }

    /**
     * 1. 计算销售额
     * TODO: 对接实际数据源 - 从销售订单表汇总
     */
    public BigDecimal calculateSalesAmount(List<SalesDataDTO> salesDataList) {
        // TODO: 对接实际数据源 - 替换为数据库聚合查询
        return salesDataList.stream()
                .map(SalesDataDTO::getSalesAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 2. 计算毛利额
     * 毛利额 = 销售额 × 毛利率
     * TODO: 对接实际数据源 - 从销售明细计算（售价-成本）
     */
    public BigDecimal calculateGrossProfit(BigDecimal salesAmount) {
        // TODO: 对接实际数据源 - 应基于实际成本计算
        return salesAmount.multiply(DEFAULT_GROSS_PROFIT_RATE)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    /**
     * 3. 计算毛利率
     * 毛利率 = 毛利额 / 销售额 × 100%
     * TODO: 对接实际数据源
     */
    public BigDecimal calculateGrossProfitRate(BigDecimal salesAmount, BigDecimal grossProfit) {
        // TODO: 对接实际数据源
        if (salesAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return grossProfit.divide(salesAmount, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 4. 计算净毛额
     * 净毛额 = 毛利额 - 促销扣除
     * TODO: 对接实际数据源 - 需要促销系统数据
     */
    public BigDecimal calculateNetGrossProfit(BigDecimal grossProfit) {
        // TODO: 对接实际数据源 - 需要获取实际促销扣除金额
        BigDecimal promotionDeduction = grossProfit.multiply(PROMOTION_DEDUCTION_RATE);
        return grossProfit.subtract(promotionDeduction).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 5. 计算销售量
     * TODO: 对接实际数据源 - 从销售明细汇总
     */
    public Integer calculateSalesQuantity(List<SalesDataDTO> salesDataList) {
        // TODO: 对接实际数据源 - 应从销售明细获取实际件数
        // Mock: 基于订单数估算，每笔订单平均5件商品
        int totalOrders = salesDataList.stream()
                .mapToInt(data -> data.getOrderCount() != null ? data.getOrderCount() : 0)
                .sum();
        return totalOrders * 5;
    }

    /**
     * 6. 计算客单数（交易笔数）
     * TODO: 对接实际数据源 - 从订单表统计
     */
    public Integer calculateCustomerCount(List<SalesDataDTO> salesDataList) {
        // TODO: 对接实际数据源 - 替换为数据库统计
        return salesDataList.stream()
                .mapToInt(data -> data.getOrderCount() != null ? data.getOrderCount() : 0)
                .sum();
    }

    /**
     * 7. 计算客单价
     * 客单价 = 销售额 / 客单数
     * TODO: 对接实际数据源
     */
    public BigDecimal calculateAvgCustomerPrice(BigDecimal salesAmount, Integer customerCount) {
        // TODO: 对接实际数据源
        if (customerCount == null || customerCount == 0) {
            return BigDecimal.ZERO;
        }
        return salesAmount.divide(BigDecimal.valueOf(customerCount), 2, RoundingMode.HALF_UP);
    }

    /**
     * 8. 计算废弃额
     * TODO: 对接实际数据源 - 从废弃记录汇总
     */
    public BigDecimal calculateWasteAmount(BigDecimal salesAmount) {
        // TODO: 对接实际数据源 - 应从废弃表获取实际数据
        // Mock: 废弃额约为销售额的1.5%
        return salesAmount.multiply(DEFAULT_WASTE_RATE)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    /**
     * 9. 计算废弃量
     * TODO: 对接实际数据源 - 从废弃记录汇总
     */
    public Integer calculateWasteQuantity(Integer salesQuantity) {
        // TODO: 对接实际数据源 - 应从废弃表获取实际数据
        // Mock: 废弃量约为销售量的1.5%
        return (int) (salesQuantity * 0.015);
    }

    /**
     * 10. 计算废弃率
     * 废弃率 = 废弃额 / (销售额 + 废弃额) × 100%
     * TODO: 对接实际数据源
     */
    public BigDecimal calculateWasteRate(BigDecimal salesAmount, BigDecimal wasteAmount) {
        // TODO: 对接实际数据源
        BigDecimal totalAmount = salesAmount.add(wasteAmount);
        if (totalAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return wasteAmount.divide(totalAmount, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 11. 计算库存成本额
     * TODO: 对接实际数据源 - 从库存表汇总
     */
    public BigDecimal calculateInventoryCost(BigDecimal salesAmount) {
        // TODO: 对接实际数据源 - 应从库存系统获取
        // Mock: 库存成本约为30天销售额的50%
        return salesAmount.multiply(new BigDecimal("0.5")).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 12. 计算库存周转天数
     * 库存周转天数 = (平均库存成本 / 日均销售成本)
     * TODO: 对接实际数据源 - 需要库存和成本数据
     */
    public BigDecimal calculateInventoryTurnoverDays(BigDecimal salesAmount, BigDecimal inventoryCost, int dayCount) {
        // TODO: 对接实际数据源 - 应基于实际成本计算
        if (dayCount == 0 || salesAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        // 日均销售成本 = 日均销售额 × (1 - 毛利率)
        BigDecimal dailySalesAmount = salesAmount.divide(BigDecimal.valueOf(dayCount), 2, RoundingMode.HALF_UP);
        BigDecimal costRate = BigDecimal.ONE.subtract(DEFAULT_GROSS_PROFIT_RATE.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
        BigDecimal dailySalesCost = dailySalesAmount.multiply(costRate);

        if (dailySalesCost.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        return inventoryCost.divide(dailySalesCost, 1, RoundingMode.HALF_UP);
    }

    /**
     * 13. 计算渗透率
     * 渗透率 = 购买该品类的客户数 / 总客户数 × 100%
     * TODO: 对接实际数据源 - 需要客户购买明细
     */
    public BigDecimal calculatePenetrationRate(List<SalesDataDTO> salesDataList) {
        // TODO: 对接实际数据源 - 应从客户购买记录计算
        // Mock: 随机渗透率 40%-60%
        return new BigDecimal("45.50");
    }

    /**
     * 14. 计算复购率
     * 复购率 = 重复购买客户数 / 总客户数 × 100%
     * TODO: 对接实际数据源 - 需要客户购买历史
     */
    public BigDecimal calculateRepurchaseRate(List<SalesDataDTO> salesDataList) {
        // TODO: 对接实际数据源 - 应从客户购买历史计算
        // Mock: 复购率约30%
        return new BigDecimal("32.00");
    }

    /**
     * 15. 计算连带购买率
     * 连带购买率 = 同时购买多品类的订单数 / 总订单数 × 100%
     * TODO: 对接实际数据源 - 需要订单明细
     */
    public BigDecimal calculateCrossSellRate(List<SalesDataDTO> salesDataList) {
        // TODO: 对接实际数据源 - 应从订单明细计算
        // Mock: 连带购买率约28%
        return new BigDecimal("28.50");
    }

    /**
     * 16. 计算经营SKU数
     * TODO: 对接实际数据源 - 从商品表统计
     */
    public Integer calculateSkuCount(List<SalesDataDTO> salesDataList) {
        // TODO: 对接实际数据源 - 应从商品系统获取
        // Mock: 基于门店数估算
        int storeCount = (int) salesDataList.stream()
                .map(SalesDataDTO::getStoreId)
                .distinct()
                .count();
        return Math.max(storeCount * 150, 1500);
    }

    /**
     * 计算平均同比增长
     */
    private BigDecimal calculateAvgYoyGrowth(List<SalesDataDTO> salesDataList) {
        // TODO: 对接实际数据源 - 应计算真实同比
        return salesDataList.stream()
                .map(SalesDataDTO::getYoyGrowth)
                .filter(growth -> growth != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(Math.max(salesDataList.size(), 1)), 2, RoundingMode.HALF_UP);
    }

    /**
     * 计算平均环比增长
     */
    private BigDecimal calculateAvgMomGrowth(List<SalesDataDTO> salesDataList) {
        // TODO: 对接实际数据源 - 应计算真实环比
        return salesDataList.stream()
                .map(SalesDataDTO::getMomGrowth)
                .filter(growth -> growth != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(Math.max(salesDataList.size(), 1)), 2, RoundingMode.HALF_UP);
    }

    /**
     * 创建空指标
     */
    private MetricsDTO createEmptyMetrics() {
        return MetricsDTO.builder()
                .salesAmount(BigDecimal.ZERO)
                .grossProfit(BigDecimal.ZERO)
                .grossProfitRate(BigDecimal.ZERO)
                .netGrossProfit(BigDecimal.ZERO)
                .salesQuantity(0)
                .customerCount(0)
                .avgCustomerPrice(BigDecimal.ZERO)
                .wasteAmount(BigDecimal.ZERO)
                .wasteQuantity(0)
                .wasteRate(BigDecimal.ZERO)
                .inventoryCost(BigDecimal.ZERO)
                .inventoryTurnoverDays(BigDecimal.ZERO)
                .penetrationRate(BigDecimal.ZERO)
                .repurchaseRate(BigDecimal.ZERO)
                .crossSellRate(BigDecimal.ZERO)
                .skuCount(0)
                .salesYoyGrowth(BigDecimal.ZERO)
                .salesMomGrowth(BigDecimal.ZERO)
                .grossProfitYoyGrowth(BigDecimal.ZERO)
                .grossProfitMomGrowth(BigDecimal.ZERO)
                .build();
    }

    /**
     * 合并多个指标（用于多维度汇总）
     *
     * @param metricsList 指标列表
     * @return 合并后的指标
     */
    public MetricsDTO mergeMetrics(List<MetricsDTO> metricsList) {
        if (metricsList == null || metricsList.isEmpty()) {
            return createEmptyMetrics();
        }

        // TODO: 对接实际数据源 - 合并逻辑需要考虑率值的加权平均

        BigDecimal totalSalesAmount = BigDecimal.ZERO;
        BigDecimal totalGrossProfit = BigDecimal.ZERO;
        BigDecimal totalNetGrossProfit = BigDecimal.ZERO;
        int totalSalesQuantity = 0;
        int totalCustomerCount = 0;
        BigDecimal totalWasteAmount = BigDecimal.ZERO;
        int totalWasteQuantity = 0;
        BigDecimal totalInventoryCost = BigDecimal.ZERO;
        int totalSkuCount = 0;

        for (MetricsDTO metrics : metricsList) {
            totalSalesAmount = totalSalesAmount.add(metrics.getSalesAmount() != null ? metrics.getSalesAmount() : BigDecimal.ZERO);
            totalGrossProfit = totalGrossProfit.add(metrics.getGrossProfit() != null ? metrics.getGrossProfit() : BigDecimal.ZERO);
            totalNetGrossProfit = totalNetGrossProfit.add(metrics.getNetGrossProfit() != null ? metrics.getNetGrossProfit() : BigDecimal.ZERO);
            totalSalesQuantity += metrics.getSalesQuantity() != null ? metrics.getSalesQuantity() : 0;
            totalCustomerCount += metrics.getCustomerCount() != null ? metrics.getCustomerCount() : 0;
            totalWasteAmount = totalWasteAmount.add(metrics.getWasteAmount() != null ? metrics.getWasteAmount() : BigDecimal.ZERO);
            totalWasteQuantity += metrics.getWasteQuantity() != null ? metrics.getWasteQuantity() : 0;
            totalInventoryCost = totalInventoryCost.add(metrics.getInventoryCost() != null ? metrics.getInventoryCost() : BigDecimal.ZERO);
            totalSkuCount += metrics.getSkuCount() != null ? metrics.getSkuCount() : 0;
        }

        // 计算率值
        BigDecimal grossProfitRate = calculateGrossProfitRate(totalSalesAmount, totalGrossProfit);
        BigDecimal avgCustomerPrice = calculateAvgCustomerPrice(totalSalesAmount, totalCustomerCount);
        BigDecimal wasteRate = calculateWasteRate(totalSalesAmount, totalWasteAmount);

        // 计算加权平均的渗透率、复购率、连带率
        BigDecimal avgPenetrationRate = calculateWeightedAverage(metricsList, MetricsDTO::getPenetrationRate, MetricsDTO::getSalesAmount);
        BigDecimal avgRepurchaseRate = calculateWeightedAverage(metricsList, MetricsDTO::getRepurchaseRate, MetricsDTO::getSalesAmount);
        BigDecimal avgCrossSellRate = calculateWeightedAverage(metricsList, MetricsDTO::getCrossSellRate, MetricsDTO::getSalesAmount);

        // 计算平均库存周转天数
        BigDecimal avgInventoryTurnoverDays = calculateWeightedAverage(metricsList, MetricsDTO::getInventoryTurnoverDays, MetricsDTO::getInventoryCost);

        return MetricsDTO.builder()
                .salesAmount(totalSalesAmount.setScale(2, RoundingMode.HALF_UP))
                .grossProfit(totalGrossProfit.setScale(2, RoundingMode.HALF_UP))
                .grossProfitRate(grossProfitRate)
                .netGrossProfit(totalNetGrossProfit.setScale(2, RoundingMode.HALF_UP))
                .salesQuantity(totalSalesQuantity)
                .customerCount(totalCustomerCount)
                .avgCustomerPrice(avgCustomerPrice)
                .wasteAmount(totalWasteAmount.setScale(2, RoundingMode.HALF_UP))
                .wasteQuantity(totalWasteQuantity)
                .wasteRate(wasteRate)
                .inventoryCost(totalInventoryCost.setScale(2, RoundingMode.HALF_UP))
                .inventoryTurnoverDays(avgInventoryTurnoverDays)
                .penetrationRate(avgPenetrationRate)
                .repurchaseRate(avgRepurchaseRate)
                .crossSellRate(avgCrossSellRate)
                .skuCount(totalSkuCount)
                .build();
    }

    /**
     * 计算加权平均值
     */
    private BigDecimal calculateWeightedAverage(
            List<MetricsDTO> metricsList,
            java.util.function.Function<MetricsDTO, BigDecimal> valueExtractor,
            java.util.function.Function<MetricsDTO, BigDecimal> weightExtractor) {

        BigDecimal totalWeight = BigDecimal.ZERO;
        BigDecimal weightedSum = BigDecimal.ZERO;

        for (MetricsDTO metrics : metricsList) {
            BigDecimal value = valueExtractor.apply(metrics);
            BigDecimal weight = weightExtractor.apply(metrics);

            if (value != null && weight != null && weight.compareTo(BigDecimal.ZERO) > 0) {
                weightedSum = weightedSum.add(value.multiply(weight));
                totalWeight = totalWeight.add(weight);
            }
        }

        if (totalWeight.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        return weightedSum.divide(totalWeight, 2, RoundingMode.HALF_UP);
    }

    // ==================== 计算方式扩展（模块5）====================

    /**
     * 计算方式枚举
     * 对应PRD模块5的指标计算方式
     */
    public enum CalculationMode {
        /** 多维度求和（多店求和、多品类求和等） */
        SUM,
        /** 日均：按经营天数平均 */
        DAILY_AVERAGE,
        /** 店均：按门店数平均 */
        STORE_AVERAGE,
        /** 店均日均：按门店数×经营天数平均 */
        STORE_DAILY_AVERAGE
    }

    /**
     * 根据计算方式计算指标
     * 仅适用于：销售额、毛利额、净毛额、销售量、客单数、废弃额、废弃量、库存成本额
     *
     * @param metrics        基础指标（已按求和方式计算）
     * @param mode           计算方式
     * @param operatingDays  经营天数
     * @param storeCount     门店数量
     * @return 按指定方式计算后的指标
     */
    public MetricsDTO calculateWithMode(MetricsDTO metrics, CalculationMode mode, int operatingDays, int storeCount) {
        if (metrics == null) {
            return createEmptyMetrics();
        }

        // SUM模式直接返回原指标
        if (mode == CalculationMode.SUM) {
            return metrics;
        }

        // 计算除数
        BigDecimal divisor = calculateDivisor(mode, operatingDays, storeCount);
        if (divisor.compareTo(BigDecimal.ZERO) == 0) {
            log.warn("计算除数为0, mode={}, operatingDays={}, storeCount={}", mode, operatingDays, storeCount);
            return createEmptyMetrics();
        }

        // 创建新的指标对象，避免修改原对象
        return MetricsDTO.builder()
                // 可平均的指标
                .salesAmount(divideIfNotNull(metrics.getSalesAmount(), divisor))
                .grossProfit(divideIfNotNull(metrics.getGrossProfit(), divisor))
                .netGrossProfit(divideIfNotNull(metrics.getNetGrossProfit(), divisor))
                .salesQuantity(divideIntIfNotNull(metrics.getSalesQuantity(), divisor))
                .customerCount(divideIntIfNotNull(metrics.getCustomerCount(), divisor))
                .wasteAmount(divideIfNotNull(metrics.getWasteAmount(), divisor))
                .wasteQuantity(divideIntIfNotNull(metrics.getWasteQuantity(), divisor))
                .inventoryCost(divideIfNotNull(metrics.getInventoryCost(), divisor))
                // 率值指标保持不变（不适用平均计算）
                .grossProfitRate(metrics.getGrossProfitRate())
                .wasteRate(metrics.getWasteRate())
                .penetrationRate(metrics.getPenetrationRate())
                .repurchaseRate(metrics.getRepurchaseRate())
                .crossSellRate(metrics.getCrossSellRate())
                // 其他指标保持不变
                .avgCustomerPrice(metrics.getAvgCustomerPrice())
                .inventoryTurnoverDays(metrics.getInventoryTurnoverDays())
                .skuCount(metrics.getSkuCount())
                .salesYoyGrowth(metrics.getSalesYoyGrowth())
                .salesMomGrowth(metrics.getSalesMomGrowth())
                .grossProfitYoyGrowth(metrics.getGrossProfitYoyGrowth())
                .grossProfitMomGrowth(metrics.getGrossProfitMomGrowth())
                .build();
    }

    /**
     * 计算日均指标
     *
     * @param metrics       基础指标（已按求和方式计算）
     * @param operatingDays 经营天数
     * @return 日均指标
     */
    public MetricsDTO calculateDailyAverage(MetricsDTO metrics, int operatingDays) {
        return calculateWithMode(metrics, CalculationMode.DAILY_AVERAGE, operatingDays, 1);
    }

    /**
     * 计算店均指标
     *
     * @param metrics    基础指标（已按求和方式计算）
     * @param storeCount 门店数量
     * @return 店均指标
     */
    public MetricsDTO calculateStoreAverage(MetricsDTO metrics, int storeCount) {
        return calculateWithMode(metrics, CalculationMode.STORE_AVERAGE, 1, storeCount);
    }

    /**
     * 计算店均日均指标
     *
     * @param metrics       基础指标（已按求和方式计算）
     * @param operatingDays 经营天数
     * @param storeCount    门店数量
     * @return 店均日均指标
     */
    public MetricsDTO calculateStoreDailyAverage(MetricsDTO metrics, int operatingDays, int storeCount) {
        return calculateWithMode(metrics, CalculationMode.STORE_DAILY_AVERAGE, operatingDays, storeCount);
    }

    /**
     * 根据计算方式计算除数
     */
    private BigDecimal calculateDivisor(CalculationMode mode, int operatingDays, int storeCount) {
        return switch (mode) {
            case SUM -> BigDecimal.ONE;
            case DAILY_AVERAGE -> BigDecimal.valueOf(Math.max(operatingDays, 1));
            case STORE_AVERAGE -> BigDecimal.valueOf(Math.max(storeCount, 1));
            case STORE_DAILY_AVERAGE -> BigDecimal.valueOf(Math.max(operatingDays, 1) * Math.max(storeCount, 1));
        };
    }

    /**
     * 除法运算（BigDecimal，处理null）
     */
    private BigDecimal divideIfNotNull(BigDecimal value, BigDecimal divisor) {
        if (value == null || divisor == null || divisor.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return value.divide(divisor, 2, RoundingMode.HALF_UP);
    }

    /**
     * 除法运算（Integer，处理null）
     */
    private Integer divideIntIfNotNull(Integer value, BigDecimal divisor) {
        if (value == null || divisor == null || divisor.compareTo(BigDecimal.ZERO) == 0) {
            return 0;
        }
        return BigDecimal.valueOf(value).divide(divisor, 0, RoundingMode.HALF_UP).intValue();
    }

    // ==================== 单指标计算方法（支持计算方式）====================

    /**
     * 计算单一指标值（带计算方式）
     *
     * @param metricId      指标ID（如 sales_amount, gross_profit 等）
     * @param salesDataList 销售数据列表
     * @param mode          计算方式
     * @param operatingDays 经营天数
     * @param storeCount    门店数量
     * @return 计算后的指标值
     */
    public BigDecimal calculateSingleMetric(String metricId, List<SalesDataDTO> salesDataList,
                                            CalculationMode mode, int operatingDays, int storeCount) {
        // 先计算求和值
        BigDecimal sumValue = calculateSingleMetricSum(metricId, salesDataList);

        // 根据计算方式处理
        BigDecimal divisor = calculateDivisor(mode, operatingDays, storeCount);
        return divideIfNotNull(sumValue, divisor);
    }

    /**
     * 计算单一指标的求和值
     */
    private BigDecimal calculateSingleMetricSum(String metricId, List<SalesDataDTO> salesDataList) {
        if (salesDataList == null || salesDataList.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return switch (metricId) {
            case "sales_amount" -> calculateSalesAmount(salesDataList);
            case "gross_profit" -> calculateGrossProfit(calculateSalesAmount(salesDataList));
            case "net_profit" -> calculateNetGrossProfit(calculateGrossProfit(calculateSalesAmount(salesDataList)));
            case "sales_quantity" -> BigDecimal.valueOf(calculateSalesQuantity(salesDataList));
            case "customer_count" -> BigDecimal.valueOf(calculateCustomerCount(salesDataList));
            case "waste_amount" -> calculateWasteAmount(calculateSalesAmount(salesDataList));
            case "waste_quantity" -> BigDecimal.valueOf(calculateWasteQuantity(calculateSalesQuantity(salesDataList)));
            case "inventory_cost" -> calculateInventoryCost(calculateSalesAmount(salesDataList));
            default -> {
                log.warn("不支持计算方式的指标: {}", metricId);
                yield BigDecimal.ZERO;
            }
        };
    }

    /**
     * 检查指标是否支持计算方式
     * 仅销售额、毛利额、净毛额、销售量、客单数、废弃额、废弃量、库存成本额支持计算方式
     */
    public boolean supportsCalculationMode(String metricId) {
        return switch (metricId) {
            case "sales_amount", "gross_profit", "net_profit", "sales_quantity",
                 "customer_count", "waste_amount", "waste_quantity", "inventory_cost" -> true;
            default -> false;
        };
    }
}
