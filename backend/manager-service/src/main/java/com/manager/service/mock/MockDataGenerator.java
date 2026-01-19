package com.manager.service.mock;

import com.manager.service.dto.CategoryDTO;
import com.manager.service.dto.SalesDataDTO;
import com.manager.service.dto.StoreDTO;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Mock数据生成器
 * 生成测试用的模拟数据
 *
 * TODO: 对接实际数据源
 */
@Slf4j
@Component
public class MockDataGenerator {

    // TODO: 对接实际数据源 - 门店数据
    private final Map<Long, StoreDTO> storeMap = new ConcurrentHashMap<>();

    // TODO: 对接实际数据源 - 品类数据
    private final List<CategoryDTO> categoryList = new ArrayList<>();

    // TODO: 对接实际数据源 - 销售数据
    private final Map<Long, List<SalesDataDTO>> salesDataMap = new ConcurrentHashMap<>();

    /**
     * 门店名称模板
     */
    private static final String[] STORE_NAME_TEMPLATES = {
            "朝阳区旗舰店", "海淀区中心店", "西城区金融街店", "东城区王府井店",
            "丰台区科技园店", "通州区万达店", "大兴区机场店", "昌平区回龙观店",
            "顺义区空港店", "房山区良乡店"
    };

    /**
     * 门店地址模板
     */
    private static final String[] STORE_ADDRESS_TEMPLATES = {
            "北京市朝阳区建国路88号", "北京市海淀区中关村大街100号",
            "北京市西城区金融街甲15号", "北京市东城区王府井大街200号",
            "北京市丰台区科技园路58号", "北京市通州区万达广场B座",
            "北京市大兴区机场北路66号", "北京市昌平区回龙观东大街10号",
            "北京市顺义区空港街道顺平路88号", "北京市房山区良乡政通路15号"
    };

    /**
     * 店长姓名模板
     */
    private static final String[] MANAGER_NAMES = {
            "张伟", "王芳", "李强", "刘洋", "陈静",
            "杨帆", "赵敏", "黄磊", "周杰", "吴婷"
    };

    /**
     * 初始化Mock数据
     */
    @PostConstruct
    public void init() {
        log.info("开始初始化Mock数据...");
        // TODO: 对接实际数据源
        generateStoreData();
        generateCategoryData();
        generateSalesData();
        log.info("Mock数据初始化完成: 门店数={}, 品类数={}", storeMap.size(), categoryList.size());
    }

    /**
     * 生成门店数据
     * TODO: 对接实际数据源 - 从数据库读取门店信息
     */
    private void generateStoreData() {
        for (int i = 0; i < 10; i++) {
            long id = i + 1;
            StoreDTO store = StoreDTO.builder()
                    .id(id)
                    .storeCode("ST" + String.format("%03d", id))
                    .storeName(STORE_NAME_TEMPLATES[i])
                    .address(STORE_ADDRESS_TEMPLATES[i])
                    .phone("010-" + (10000000 + ThreadLocalRandom.current().nextInt(90000000)))
                    .managerName(MANAGER_NAMES[i])
                    .status(ThreadLocalRandom.current().nextInt(10) > 1 ? 1 : 0) // 90%营业中
                    .todaySales(randomBigDecimal(8000, 20000))
                    .todayOrders(ThreadLocalRandom.current().nextInt(100, 300))
                    .todayVisitors(ThreadLocalRandom.current().nextInt(200, 500))
                    .createTime(LocalDateTime.now().minusYears(ThreadLocalRandom.current().nextInt(1, 5)))
                    .updateTime(LocalDateTime.now())
                    .build();
            storeMap.put(id, store);
        }
    }

    /**
     * 生成商品品类数据
     * TODO: 对接实际数据源 - 从数据库读取品类信息
     */
    private void generateCategoryData() {
        String[][] categories = {
                {"CAT001", "饮料", "icon-drink"},
                {"CAT002", "零食", "icon-snack"},
                {"CAT003", "日用品", "icon-daily"},
                {"CAT004", "鲜食", "icon-fresh"},
                {"CAT005", "烟酒", "icon-tobacco"},
                {"CAT006", "乳制品", "icon-dairy"},
                {"CAT007", "方便食品", "icon-instant"},
                {"CAT008", "个护美妆", "icon-beauty"},
                {"CAT009", "文具", "icon-stationery"},
                {"CAT010", "其他", "icon-other"}
        };

        // 生成销售占比，确保总和为100
        BigDecimal[] ratios = {
                new BigDecimal("22.50"), new BigDecimal("18.30"), new BigDecimal("15.20"),
                new BigDecimal("12.80"), new BigDecimal("10.50"), new BigDecimal("8.20"),
                new BigDecimal("5.50"), new BigDecimal("3.80"), new BigDecimal("2.00"),
                new BigDecimal("1.20")
        };

        for (int i = 0; i < categories.length; i++) {
            CategoryDTO category = CategoryDTO.builder()
                    .id((long) (i + 1))
                    .categoryCode(categories[i][0])
                    .categoryName(categories[i][1])
                    .icon(categories[i][2])
                    .productCount(ThreadLocalRandom.current().nextInt(50, 200))
                    .salesRatio(ratios[i])
                    .sortOrder(i + 1)
                    .build();
            categoryList.add(category);
        }
    }

    /**
     * 生成近30天销售数据
     * TODO: 对接实际数据源 - 从数据库读取销售数据
     */
    private void generateSalesData() {
        LocalDate today = LocalDate.now();

        for (Long storeId : storeMap.keySet()) {
            List<SalesDataDTO> storeDataList = new ArrayList<>();

            for (int day = 29; day >= 0; day--) {
                LocalDate date = today.minusDays(day);

                // 基础销售额，周末会高一些
                int baseSales = isWeekend(date) ? 15000 : 10000;
                BigDecimal salesAmount = randomBigDecimal(baseSales, baseSales + 8000);
                int orderCount = ThreadLocalRandom.current().nextInt(100, 250);
                int visitorCount = ThreadLocalRandom.current().nextInt(200, 450);

                BigDecimal avgOrderAmount = salesAmount.divide(BigDecimal.valueOf(orderCount), 2, RoundingMode.HALF_UP);
                BigDecimal conversionRate = BigDecimal.valueOf(orderCount)
                        .divide(BigDecimal.valueOf(visitorCount), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(2, RoundingMode.HALF_UP);

                SalesDataDTO salesData = SalesDataDTO.builder()
                        .id(storeId * 100 + day)
                        .storeId(storeId)
                        .date(date)
                        .salesAmount(salesAmount)
                        .orderCount(orderCount)
                        .visitorCount(visitorCount)
                        .avgOrderAmount(avgOrderAmount)
                        .conversionRate(conversionRate)
                        .yoyGrowth(randomBigDecimal(-10, 30))
                        .momGrowth(randomBigDecimal(-5, 15))
                        .build();

                storeDataList.add(salesData);
            }

            salesDataMap.put(storeId, storeDataList);
        }
    }

    /**
     * 判断是否为周末
     */
    private boolean isWeekend(LocalDate date) {
        int dayOfWeek = date.getDayOfWeek().getValue();
        return dayOfWeek == 6 || dayOfWeek == 7;
    }

    /**
     * 生成随机BigDecimal
     */
    private BigDecimal randomBigDecimal(int min, int max) {
        double value = ThreadLocalRandom.current().nextDouble(min, max);
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    // ==================== 数据访问方法 ====================

    /**
     * 获取所有门店列表
     * TODO: 对接实际数据源
     */
    public List<StoreDTO> getAllStores() {
        // TODO: 对接实际数据源 - 替换为数据库查询
        return new ArrayList<>(storeMap.values());
    }

    /**
     * 根据ID获取门店
     * TODO: 对接实际数据源
     */
    public Optional<StoreDTO> getStoreById(Long id) {
        // TODO: 对接实际数据源 - 替换为数据库查询
        return Optional.ofNullable(storeMap.get(id));
    }

    /**
     * 获取所有品类列表
     * TODO: 对接实际数据源
     */
    public List<CategoryDTO> getAllCategories() {
        // TODO: 对接实际数据源 - 替换为数据库查询
        return new ArrayList<>(categoryList);
    }

    /**
     * 获取门店销售数据
     * TODO: 对接实际数据源
     */
    public List<SalesDataDTO> getSalesDataByStoreId(Long storeId) {
        // TODO: 对接实际数据源 - 替换为数据库查询
        return salesDataMap.getOrDefault(storeId, Collections.emptyList());
    }

    /**
     * 获取所有门店的销售数据汇总
     * TODO: 对接实际数据源
     */
    public List<SalesDataDTO> getAllSalesData() {
        // TODO: 对接实际数据源 - 替换为数据库查询
        List<SalesDataDTO> allData = new ArrayList<>();
        salesDataMap.values().forEach(allData::addAll);
        return allData;
    }

    /**
     * 获取指定日期范围的销售数据
     * TODO: 对接实际数据源
     */
    public List<SalesDataDTO> getSalesDataByDateRange(Long storeId, LocalDate startDate, LocalDate endDate) {
        // TODO: 对接实际数据源 - 替换为数据库查询
        List<SalesDataDTO> storeData = salesDataMap.getOrDefault(storeId, Collections.emptyList());
        return storeData.stream()
                .filter(data -> !data.getDate().isBefore(startDate) && !data.getDate().isAfter(endDate))
                .toList();
    }
}
