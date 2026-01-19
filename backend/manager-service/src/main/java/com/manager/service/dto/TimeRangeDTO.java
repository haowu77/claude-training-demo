package com.manager.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 时间范围DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "时间范围")
public class TimeRangeDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "开始日期", example = "2024-01-01")
    private LocalDate startDate;

    @Schema(description = "结束日期", example = "2024-01-31")
    private LocalDate endDate;

    @Schema(description = "时间粒度: DAY-按天, WEEK-按周, MONTH-按月", example = "DAY")
    private TimeGranularity granularity;

    @Schema(description = "天数", example = "30")
    private Integer days;

    /**
     * 时间粒度枚举
     */
    public enum TimeGranularity {
        DAY,    // 按天
        WEEK,   // 按周
        MONTH   // 按月
    }

    /**
     * 创建今天的时间范围
     */
    public static TimeRangeDTO today() {
        LocalDate today = LocalDate.now();
        return TimeRangeDTO.builder()
                .startDate(today)
                .endDate(today)
                .granularity(TimeGranularity.DAY)
                .days(1)
                .build();
    }

    /**
     * 创建本周的时间范围
     */
    public static TimeRangeDTO thisWeek() {
        LocalDate today = LocalDate.now();
        LocalDate startOfWeek = today.minusDays(today.getDayOfWeek().getValue() - 1);
        return TimeRangeDTO.builder()
                .startDate(startOfWeek)
                .endDate(today)
                .granularity(TimeGranularity.WEEK)
                .days((int) (today.toEpochDay() - startOfWeek.toEpochDay() + 1))
                .build();
    }

    /**
     * 创建本月的时间范围
     */
    public static TimeRangeDTO thisMonth() {
        LocalDate today = LocalDate.now();
        LocalDate startOfMonth = today.withDayOfMonth(1);
        return TimeRangeDTO.builder()
                .startDate(startOfMonth)
                .endDate(today)
                .granularity(TimeGranularity.MONTH)
                .days((int) (today.toEpochDay() - startOfMonth.toEpochDay() + 1))
                .build();
    }

    /**
     * 创建最近N天的时间范围
     */
    public static TimeRangeDTO lastNDays(int n) {
        LocalDate today = LocalDate.now();
        return TimeRangeDTO.builder()
                .startDate(today.minusDays(n - 1))
                .endDate(today)
                .granularity(TimeGranularity.DAY)
                .days(n)
                .build();
    }
}
