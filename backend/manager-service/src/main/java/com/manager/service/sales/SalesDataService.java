package com.manager.service.sales;

import com.manager.service.dto.SalesDataDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * 销售数据服务接口
 */
public interface SalesDataService {

    /**
     * 获取指定门店的销售数据
     *
     * @param storeId   门店ID
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 销售数据列表
     */
    List<SalesDataDTO> getSalesDataByStore(Long storeId, LocalDate startDate, LocalDate endDate);

    /**
     * 获取多个门店的销售数据
     *
     * @param storeIds  门店ID列表
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 销售数据列表
     */
    List<SalesDataDTO> getSalesDataByStores(List<Long> storeIds, LocalDate startDate, LocalDate endDate);

    /**
     * 获取所有门店的销售数据
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 销售数据列表
     */
    List<SalesDataDTO> getAllSalesData(LocalDate startDate, LocalDate endDate);

    /**
     * 获取指定日期的销售数据
     *
     * @param date 日期
     * @return 销售数据列表
     */
    List<SalesDataDTO> getSalesDataByDate(LocalDate date);

    /**
     * 获取今日销售数据
     *
     * @return 销售数据列表
     */
    List<SalesDataDTO> getTodaySalesData();

    /**
     * 获取本周销售数据
     *
     * @return 销售数据列表
     */
    List<SalesDataDTO> getThisWeekSalesData();

    /**
     * 获取本月销售数据
     *
     * @return 销售数据列表
     */
    List<SalesDataDTO> getThisMonthSalesData();

    /**
     * 获取最近N天的销售数据
     *
     * @param days 天数
     * @return 销售数据列表
     */
    List<SalesDataDTO> getLastNDaysSalesData(int days);

    /**
     * 按日期汇总销售数据
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 按日期汇总的销售数据
     */
    List<SalesDataDTO> getSalesDataGroupByDate(LocalDate startDate, LocalDate endDate);

    /**
     * 按门店汇总销售数据
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 按门店汇总的销售数据
     */
    List<SalesDataDTO> getSalesDataGroupByStore(LocalDate startDate, LocalDate endDate);
}
