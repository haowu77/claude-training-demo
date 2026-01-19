package com.manager.common.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

/**
 * 时间范围工具类
 * 支持按天、周、月聚合，以及同比、环比时间计算
 */
public class DateRangeUtil {

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    public static final DateTimeFormatter WEEK_FORMATTER = DateTimeFormatter.ofPattern("yyyy-'W'ww");

    /**
     * 时间粒度枚举
     */
    public enum TimeGranularity {
        DAY,    // 按天
        WEEK,   // 按周
        MONTH   // 按月
    }

    /**
     * 时间范围类
     */
    public static class DateRange {
        private final LocalDate startDate;
        private final LocalDate endDate;

        public DateRange(LocalDate startDate, LocalDate endDate) {
            this.startDate = startDate;
            this.endDate = endDate;
        }

        public LocalDate getStartDate() {
            return startDate;
        }

        public LocalDate getEndDate() {
            return endDate;
        }

        public long getDays() {
            return ChronoUnit.DAYS.between(startDate, endDate) + 1;
        }

        @Override
        public String toString() {
            return startDate.format(DATE_FORMATTER) + " ~ " + endDate.format(DATE_FORMATTER);
        }
    }

    // ==================== 快捷时间范围 ====================

    /**
     * 今日
     */
    public static DateRange today() {
        LocalDate today = LocalDate.now();
        return new DateRange(today, today);
    }

    /**
     * 昨日
     */
    public static DateRange yesterday() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        return new DateRange(yesterday, yesterday);
    }

    /**
     * 本周（周一到今天）
     */
    public static DateRange thisWeek() {
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return new DateRange(monday, today);
    }

    /**
     * 上周（完整周）
     */
    public static DateRange lastWeek() {
        LocalDate today = LocalDate.now();
        LocalDate lastMonday = today.minusWeeks(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate lastSunday = lastMonday.plusDays(6);
        return new DateRange(lastMonday, lastSunday);
    }

    /**
     * 本月（1号到今天）
     */
    public static DateRange thisMonth() {
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.withDayOfMonth(1);
        return new DateRange(firstDay, today);
    }

    /**
     * 上月（完整月）
     */
    public static DateRange lastMonth() {
        LocalDate today = LocalDate.now();
        LocalDate firstDayLastMonth = today.minusMonths(1).withDayOfMonth(1);
        LocalDate lastDayLastMonth = today.withDayOfMonth(1).minusDays(1);
        return new DateRange(firstDayLastMonth, lastDayLastMonth);
    }

    /**
     * 最近N天（不含今天）
     */
    public static DateRange lastNDays(int n) {
        LocalDate today = LocalDate.now();
        return new DateRange(today.minusDays(n), today.minusDays(1));
    }

    /**
     * 最近N天（含今天）
     */
    public static DateRange lastNDaysIncludeToday(int n) {
        LocalDate today = LocalDate.now();
        return new DateRange(today.minusDays(n - 1), today);
    }

    /**
     * 本年至今
     */
    public static DateRange yearToDate() {
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfYear = today.withDayOfYear(1);
        return new DateRange(firstDayOfYear, today);
    }

    // ==================== 同比环比计算 ====================

    /**
     * 计算同比时间范围（去年同期）
     */
    public static DateRange getYoyRange(DateRange range) {
        return new DateRange(
            range.getStartDate().minusYears(1),
            range.getEndDate().minusYears(1)
        );
    }

    /**
     * 计算环比时间范围（上一周期）
     * @param range 当前时间范围
     * @return 上一周期时间范围
     */
    public static DateRange getMomRange(DateRange range) {
        long days = range.getDays();
        return new DateRange(
            range.getStartDate().minusDays(days),
            range.getEndDate().minusDays(days)
        );
    }

    /**
     * 计算同比增长率
     * @param current 当期值
     * @param lastYear 去年同期值
     * @return 增长率（百分比，如 15.5 表示 15.5%）
     */
    public static Double calculateYoyRate(Double current, Double lastYear) {
        if (lastYear == null || lastYear == 0) {
            return null;
        }
        return (current - lastYear) / lastYear * 100;
    }

    /**
     * 计算环比增长率
     * @param current 当期值
     * @param lastPeriod 上期值
     * @return 增长率（百分比，如 15.5 表示 15.5%）
     */
    public static Double calculateMomRate(Double current, Double lastPeriod) {
        if (lastPeriod == null || lastPeriod == 0) {
            return null;
        }
        return (current - lastPeriod) / lastPeriod * 100;
    }

    // ==================== 时间粒度聚合 ====================

    /**
     * 获取时间范围内的所有日期
     */
    public static List<LocalDate> getDatesInRange(DateRange range) {
        List<LocalDate> dates = new ArrayList<>();
        LocalDate current = range.getStartDate();
        while (!current.isAfter(range.getEndDate())) {
            dates.add(current);
            current = current.plusDays(1);
        }
        return dates;
    }

    /**
     * 获取时间范围内的所有周（返回每周的周一）
     */
    public static List<LocalDate> getWeeksInRange(DateRange range) {
        List<LocalDate> weeks = new ArrayList<>();
        LocalDate current = range.getStartDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        while (!current.isAfter(range.getEndDate())) {
            weeks.add(current);
            current = current.plusWeeks(1);
        }
        return weeks;
    }

    /**
     * 获取时间范围内的所有月份（返回每月1号）
     */
    public static List<LocalDate> getMonthsInRange(DateRange range) {
        List<LocalDate> months = new ArrayList<>();
        LocalDate current = range.getStartDate().withDayOfMonth(1);
        while (!current.isAfter(range.getEndDate())) {
            months.add(current);
            current = current.plusMonths(1);
        }
        return months;
    }

    /**
     * 根据粒度获取时间点列表
     */
    public static List<LocalDate> getTimePointsByGranularity(DateRange range, TimeGranularity granularity) {
        switch (granularity) {
            case DAY:
                return getDatesInRange(range);
            case WEEK:
                return getWeeksInRange(range);
            case MONTH:
                return getMonthsInRange(range);
            default:
                return getDatesInRange(range);
        }
    }

    /**
     * 获取日期对应的周开始日期（周一）
     */
    public static LocalDate getWeekStart(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /**
     * 获取日期对应的周结束日期（周日）
     */
    public static LocalDate getWeekEnd(LocalDate date) {
        return date.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
    }

    /**
     * 获取日期对应的月开始日期
     */
    public static LocalDate getMonthStart(LocalDate date) {
        return date.withDayOfMonth(1);
    }

    /**
     * 获取日期对应的月结束日期
     */
    public static LocalDate getMonthEnd(LocalDate date) {
        return date.with(TemporalAdjusters.lastDayOfMonth());
    }

    // ==================== 格式化 ====================

    /**
     * 格式化日期为字符串
     */
    public static String formatDate(LocalDate date) {
        return date.format(DATE_FORMATTER);
    }

    /**
     * 格式化日期时间为字符串
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(DATETIME_FORMATTER);
    }

    /**
     * 解析日期字符串
     */
    public static LocalDate parseDate(String dateStr) {
        return LocalDate.parse(dateStr, DATE_FORMATTER);
    }

    /**
     * 解析日期时间字符串
     */
    public static LocalDateTime parseDateTime(String dateTimeStr) {
        return LocalDateTime.parse(dateTimeStr, DATETIME_FORMATTER);
    }

    /**
     * 获取周标签（如：2024-W01）
     */
    public static String getWeekLabel(LocalDate date) {
        return date.format(WEEK_FORMATTER);
    }

    /**
     * 获取月标签（如：2024-01）
     */
    public static String getMonthLabel(LocalDate date) {
        return date.format(MONTH_FORMATTER);
    }

    /**
     * 根据粒度获取时间标签
     */
    public static String getTimeLabel(LocalDate date, TimeGranularity granularity) {
        switch (granularity) {
            case DAY:
                return formatDate(date);
            case WEEK:
                return getWeekLabel(date);
            case MONTH:
                return getMonthLabel(date);
            default:
                return formatDate(date);
        }
    }

    // ==================== 工具方法 ====================

    /**
     * 判断两个日期范围是否有重叠
     */
    public static boolean isOverlapping(DateRange range1, DateRange range2) {
        return !range1.getEndDate().isBefore(range2.getStartDate())
            && !range2.getEndDate().isBefore(range1.getStartDate());
    }

    /**
     * 判断日期是否在范围内
     */
    public static boolean isInRange(LocalDate date, DateRange range) {
        return !date.isBefore(range.getStartDate()) && !date.isAfter(range.getEndDate());
    }

    /**
     * 获取两个日期之间的天数
     */
    public static long daysBetween(LocalDate start, LocalDate end) {
        return ChronoUnit.DAYS.between(start, end);
    }

    /**
     * 判断是否是周末
     */
    public static boolean isWeekend(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }

    /**
     * 创建自定义时间范围
     */
    public static DateRange createRange(String startDate, String endDate) {
        return new DateRange(parseDate(startDate), parseDate(endDate));
    }

    /**
     * 创建自定义时间范围
     */
    public static DateRange createRange(LocalDate startDate, LocalDate endDate) {
        return new DateRange(startDate, endDate);
    }
}
