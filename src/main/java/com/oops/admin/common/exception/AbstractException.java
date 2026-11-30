package com.oops.admin.common.exception;

import com.oops.admin.common.response.Code;
import lombok.Getter;

/**
 * 基础异常类
 *
 * <p>所有自定义异常的父类，持有业务响应码和对外展示消息。
 * 子类通过工厂方法创建，不直接暴露构造方法。
 */
@Getter
public abstract class AbstractException extends RuntimeException {

    /** 业务响应码（固定使用 Integer 类型业务码） */
    private final Code<Integer> code;
    /** 对外显示的错误消息，为 null 时取 code.getMessage() */
    private final String displayMessage;

    /**
     * 构造方法：仅携带响应码和展示消息
     *
     * @param code           业务响应码
     * @param displayMessage 对外显示的错误消息，可为 null
     */
    protected AbstractException(final Code<Integer> code, final String displayMessage) {
        super(displayMessage != null ? displayMessage : code.getMessage());
        this.code = code;
        this.displayMessage = displayMessage;
    }

    /**
     * 构造方法：包含内部异常消息和原始异常
     *
     * @param message        内部异常消息（记录到堆栈，不对外暴露）
     * @param cause          异常原因
     * @param code           业务响应码
     * @param displayMessage 对外显示的错误消息，可为 null
     */
    protected AbstractException(final String message, final Throwable cause,
                                 final Code<Integer> code, final String displayMessage) {
        super(message, cause);
        this.code = code;
        this.displayMessage = displayMessage;
    }

    /**
     * 获取对外显示的错误消息
     *
     * @return 若 displayMessage 不为 null 则返回 displayMessage，否则返回 code 默认消息
     */
    public String getDisplayMessage() {
        return this.displayMessage != null ? this.displayMessage : this.code.getMessage();
    }
}
