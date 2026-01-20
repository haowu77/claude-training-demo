package com.manager.web.controller;

import com.manager.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 基础数据Controller
 * 提供渠道、货架、温层等基础配置数据
 */
@Slf4j
@RestController
@RequestMapping("/base")
@Tag(name = "基础数据", description = "基础配置数据接口")
public class BaseDataController {

    /**
     * 获取所有基础数据
     */
    @GetMapping("/all")
    @Operation(summary = "获取所有基础数据", description = "一次性获取所有基础配置数据")
    public Result<Map<String, Object>> getAll() {
        log.info("获取所有基础数据");

        Map<String, Object> data = new HashMap<>();
        data.put("channels", getChannelList());
        data.put("shelves", getShelfList());
        data.put("tempLayers", getTempLayerList());
        data.put("shelfLifeRanges", getShelfLifeList());
        data.put("metricsConfig", getMetricsConfigList());

        return Result.success(data);
    }

    /**
     * 获取渠道列表
     */
    @GetMapping("/channels")
    @Operation(summary = "获取渠道列表")
    public Result<List<Map<String, Object>>> getChannels() {
        return Result.success(getChannelList());
    }

    /**
     * 获取货架列表
     */
    @GetMapping("/shelves")
    @Operation(summary = "获取货架列表")
    public Result<List<Map<String, Object>>> getShelves() {
        return Result.success(getShelfList());
    }

    /**
     * 获取温层列表
     */
    @GetMapping("/temp-layers")
    @Operation(summary = "获取温层列表")
    public Result<List<Map<String, Object>>> getTempLayers() {
        return Result.success(getTempLayerList());
    }

    /**
     * 获取保质期范围列表
     */
    @GetMapping("/shelf-life-ranges")
    @Operation(summary = "获取保质期范围列表")
    public Result<List<Map<String, Object>>> getShelfLifeRanges() {
        return Result.success(getShelfLifeList());
    }

    /**
     * 获取指标配置
     */
    @GetMapping("/metrics-config")
    @Operation(summary = "获取指标配置")
    public Result<List<Map<String, Object>>> getMetricsConfig() {
        return Result.success(getMetricsConfigList());
    }

    // ========== 数据生成方法 ==========

    private List<Map<String, Object>> getChannelList() {
        List<Map<String, Object>> channels = new ArrayList<>();
        channels.add(createChannel("all", "全渠道", true));
        channels.add(createChannel("offline", "线下门店", false));
        channels.add(createChannel("delivery", "外卖平台", false));
        channels.add(createChannel("online", "线上商城", false));
        return channels;
    }

    private List<Map<String, Object>> getShelfList() {
        List<Map<String, Object>> shelves = new ArrayList<>();
        shelves.add(createShelf(1L, "SH001", "常温货架A区"));
        shelves.add(createShelf(2L, "SH002", "常温货架B区"));
        shelves.add(createShelf(3L, "SH003", "冷藏柜"));
        shelves.add(createShelf(4L, "SH004", "冷冻柜"));
        shelves.add(createShelf(5L, "SH005", "收银台前货架"));
        shelves.add(createShelf(6L, "SH006", "促销堆头"));
        return shelves;
    }

    private List<Map<String, Object>> getTempLayerList() {
        List<Map<String, Object>> tempLayers = new ArrayList<>();
        tempLayers.add(createTempLayer("normal", "常温", "15-25°C"));
        tempLayers.add(createTempLayer("cold", "冷藏", "0-8°C"));
        tempLayers.add(createTempLayer("frozen", "冷冻", "-18°C以下"));
        tempLayers.add(createTempLayer("warm", "加热", "55-65°C"));
        return tempLayers;
    }

    private List<Map<String, Object>> getShelfLifeList() {
        List<Map<String, Object>> ranges = new ArrayList<>();
        ranges.add(createShelfLife("short", "短保", "1-7天"));
        ranges.add(createShelfLife("medium", "中保", "8-30天"));
        ranges.add(createShelfLife("long", "长保", "30天以上"));
        return ranges;
    }

    private List<Map<String, Object>> getMetricsConfigList() {
        List<Map<String, Object>> categories = new ArrayList<>();

        // 销售指标
        Map<String, Object> salesCategory = new HashMap<>();
        salesCategory.put("category", "sales");
        salesCategory.put("categoryName", "销售指标");
        salesCategory.put("metrics", Arrays.asList(
            createMetric("salesAmount", "销售额", "元", "currency"),
            createMetric("salesQuantity", "销售数量", "件", "number"),
            createMetric("orderCount", "订单数", "单", "number"),
            createMetric("avgPrice", "客单价", "元", "currency")
        ));
        categories.add(salesCategory);

        // 利润指标
        Map<String, Object> profitCategory = new HashMap<>();
        profitCategory.put("category", "profit");
        profitCategory.put("categoryName", "利润指标");
        profitCategory.put("metrics", Arrays.asList(
            createMetric("grossProfit", "毛利额", "元", "currency"),
            createMetric("grossProfitRate", "毛利率", "%", "percentage"),
            createMetric("netProfit", "净利润", "元", "currency")
        ));
        categories.add(profitCategory);

        // 库存指标
        Map<String, Object> inventoryCategory = new HashMap<>();
        inventoryCategory.put("category", "inventory");
        inventoryCategory.put("categoryName", "库存指标");
        inventoryCategory.put("metrics", Arrays.asList(
            createMetric("inventoryCost", "库存成本", "元", "currency"),
            createMetric("inventoryTurnover", "周转率", "次", "number"),
            createMetric("skuCount", "SKU数", "个", "number")
        ));
        categories.add(inventoryCategory);

        // 废弃指标
        Map<String, Object> wasteCategory = new HashMap<>();
        wasteCategory.put("category", "waste");
        wasteCategory.put("categoryName", "废弃指标");
        wasteCategory.put("metrics", Arrays.asList(
            createMetric("wasteAmount", "废弃金额", "元", "currency"),
            createMetric("wasteQuantity", "废弃数量", "件", "number"),
            createMetric("wasteRate", "废弃率", "%", "percentage")
        ));
        categories.add(wasteCategory);

        return categories;
    }

    // ========== 辅助方法 ==========

    private Map<String, Object> createChannel(String code, String name, boolean isDefault) {
        Map<String, Object> channel = new HashMap<>();
        channel.put("code", code);
        channel.put("name", name);
        channel.put("isDefault", isDefault);
        return channel;
    }

    private Map<String, Object> createShelf(Long id, String code, String name) {
        Map<String, Object> shelf = new HashMap<>();
        shelf.put("id", id);
        shelf.put("code", code);
        shelf.put("name", name);
        return shelf;
    }

    private Map<String, Object> createTempLayer(String code, String name, String description) {
        Map<String, Object> tempLayer = new HashMap<>();
        tempLayer.put("code", code);
        tempLayer.put("name", name);
        tempLayer.put("description", description);
        return tempLayer;
    }

    private Map<String, Object> createShelfLife(String code, String name, String range) {
        Map<String, Object> shelfLife = new HashMap<>();
        shelfLife.put("code", code);
        shelfLife.put("name", name);
        shelfLife.put("range", range);
        return shelfLife;
    }

    private Map<String, Object> createMetric(String code, String name, String unit, String format) {
        Map<String, Object> metric = new HashMap<>();
        metric.put("code", code);
        metric.put("name", name);
        metric.put("unit", unit);
        metric.put("format", format);
        return metric;
    }
}
