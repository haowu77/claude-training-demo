package com.manager.common.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应类
 * 封装所有API接口的响应格式
 *
 * @param <T> 响应数据类型
 */
@Data
@Schema(description = "统一响应结果")
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态码
     */
    @Schema(description = "状态码", example = "200")
    private int code;

    /**
     * 消息
     */
    @Schema(description = "响应消息", example = "成功")
    private String message;

    /**
     * 数据
     */
    @Schema(description = "响应数据")
    private T data;

    /**
     * 时间戳
     */
    @Schema(description = "响应时间戳")
    private long timestamp;

    public Result() {
        this.timestamp = System.currentTimeMillis();
    }

    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 成功响应（无数据）
     */
    public static <T> Result<T> success() {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), null);
    }

    /**
     * 成功响应（带数据）
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }

    /**
     * 成功响应（自定义消息和数据）
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), message, data);
    }

    /**
     * 失败响应（使用状态码枚举）
     */
    public static <T> Result<T> fail(ResultCode resultCode) {
        return new Result<>(resultCode.getCode(), resultCode.getMessage(), null);
    }

    /**
     * 失败响应（使用状态码枚举和自定义消息）
     */
    public static <T> Result<T> fail(ResultCode resultCode, String message) {
        return new Result<>(resultCode.getCode(), message, null);
    }

    /**
     * 失败响应（自定义状态码和消息）
     */
    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }

    /**
     * 参数错误响应
     */
    public static <T> Result<T> paramError() {
        return fail(ResultCode.PARAM_ERROR);
    }

    /**
     * 参数错误响应（自定义消息）
     */
    public static <T> Result<T> paramError(String message) {
        return fail(ResultCode.PARAM_ERROR, message);
    }

    /**
     * 未授权响应
     */
    public static <T> Result<T> unauthorized() {
        return fail(ResultCode.UNAUTHORIZED);
    }

    /**
     * 未找到响应
     */
    public static <T> Result<T> notFound() {
        return fail(ResultCode.NOT_FOUND);
    }

    /**
     * 服务器错误响应
     */
    public static <T> Result<T> serverError() {
        return fail(ResultCode.SERVER_ERROR);
    }

    /**
     * 服务器错误响应（自定义消息）
     */
    public static <T> Result<T> serverError(String message) {
        return fail(ResultCode.SERVER_ERROR, message);
    }

    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return this.code == ResultCode.SUCCESS.getCode();
    }
}
