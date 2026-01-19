package com.manager.common.result;

import lombok.Getter;

/**
 * 状态码枚举
 * 定义系统中所有的响应状态码
 */
@Getter
public enum ResultCode {

    /**
     * 成功
     */
    SUCCESS(200, "成功"),

    /**
     * 参数错误
     */
    PARAM_ERROR(400, "参数错误"),

    /**
     * 未授权
     */
    UNAUTHORIZED(401, "未授权"),

    /**
     * 禁止访问
     */
    FORBIDDEN(403, "禁止访问"),

    /**
     * 未找到
     */
    NOT_FOUND(404, "未找到"),

    /**
     * 服务器错误
     */
    SERVER_ERROR(500, "服务器错误");

    /**
     * 状态码
     */
    private final int code;

    /**
     * 消息
     */
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
