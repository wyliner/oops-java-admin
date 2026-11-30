package com.oops.admin.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

/**
 * 统一响应结果封装
 *
 * @param <T> 数据类型
 */
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class R<T> {

    private final Integer code;
    private final String message;
    private final T data;
    private final long ts;

    private R(final Integer code, final String message, final T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.ts = System.currentTimeMillis();
    }

    /** 成功，无数据 */
    public static <T> R<T> ok() {
        return new R<>(ResponseCode.SUCCESS.getCode(), ResponseCode.SUCCESS.getMessage(), null);
    }

    /** 成功，带数据 */
    public static <T> R<T> ok(final T data) {
        return new R<>(ResponseCode.SUCCESS.getCode(), ResponseCode.SUCCESS.getMessage(), data);
    }

    /** 失败 */
    public static <T> R<T> fail(final Code<Integer> code) {
        return new R<>(code.getCode(), code.getMessage(), null);
    }

    /** 失败，自定义消息 */
    public static <T> R<T> fail(final Code<Integer> code, final String message) {
        return new R<>(code.getCode(), message, null);
    }

    /**
     * 服务器内部错误（9000）
     *
     * <p>仅供 {@link com.oops.admin.common.exception.GlobalExceptionHandler} 兜底使用，
     * 业务层不应主动调用此方法。
     *
     * @param <T> 数据类型
     * @return 响应结果
     */
    public static <T> R<T> error() {
        return fail(ResponseCode.INTERNAL_SERVER_ERROR);
    }
}
