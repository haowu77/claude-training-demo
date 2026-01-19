package com.manager.service.aggregation;

import com.manager.common.util.DateRangeUtil;
import com.manager.service.dto.AggregatedDataDTO;
import com.manager.service.dto.SalesDataDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * 数据聚合服务接口
 * 提供多维度数据聚合能力
 */
public interface AggregationService {

    /**
     * 汇总计算（所有门店、所有日期）
     * @param salesDataList 销售数据列表
     * @param storeCount 门店数量
     * @return 汇总结果
     */
    AggregatedDataDTO calculateTotal(List<SalesDataDTO> salesDataList, int storeCount);

    /**
     * 按门店聚合
     * @param salesDataList 销售数据列表
     * @return 按门店聚合的结果列表
     */
    List<AggregatedDataDTO> aggregateByStore(List<SalesDataDTO> salesDataList);

    /**
     * 按日期聚合
     * @param salesDataList 销售数据列表
     * @param storeCount 门店数量
     * @return 按日期聚合的结果列表
     */
    List<AggregatedDataDTO> aggregateByDate(List<SalesDataDTO> salesDataList, int storeCount);

    /**
     * 按周聚合
     * @param salesDataList 销售数据列表
     * @param storeCount 门店数量
     * @return 按周聚合的结果列表
     */
    List<AggregatedDataDTO> aggregateByWeek(List<SalesDataDTO> salesDataList, int storeCount);

    /**
     * 按月聚合
     * @param salesDataList 销售数据列表
     * @param storeCount 门店数量
     * @return 按月聚合的结果列表
     */
    List<AggregatedDataDTO> aggregateByMonth(List<SalesDataDTO> salesDataList, int storeCount);

    /**
     * 按时间粒度聚合
     * @param salesDataList 销售数据列表
     * @param storeCount 门店数量
     * @param granularity 时间粒度
     * @return 聚合结果列表
     */
    List<AggregatedDataDTO> aggregateByTimeGranularity(
            List<SalesDataDTO> salesDataList,
            int storeCount,
            DateRangeUtil.TimeGranularity granularity);

    /**
     * 计算同比数据
     * @param currentData 当期数据
     * @param lastYearData 去年同期数据
     * @return 包含同比增长率的数据
     */
    AggregatedDataDTO calculateYoyComparison(AggregatedDataDTO currentData, AggregatedDataDTO lastYearData);

    /**
     * 计算环比数据
     * @param currentData 当期数据
     * @param lastPeriodData 上期数据
     * @return 包含环比增长率的数据
     */
    AggregatedDataDTO calculateMomComparison(AggregatedDataDTO currentData, AggregatedDataDTO lastPeriodData);

    /**
     * 按日期范围过滤数据
     * @param salesDataList 销售数据列表
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 过滤后的数据列表
     */
    List<SalesDataDTO> filterByDateRange(List<SalesDataDTO> salesDataList, LocalDate startDate, LocalDate endDate);

    /**
     * 按门店过滤数据
     * @param salesDataList 销售数据列表
     * @param storeIds 门店ID列表
     * @return 过滤后的数据列表
     */
    List<SalesDataDTO> filterByStores(List<SalesDataDTO> salesDataList, List<Long> storeIds);
}
