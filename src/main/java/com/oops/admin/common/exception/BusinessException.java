package com.oops.admin.common.exception;

import com.oops.admin.common.response.Code;

/**
 * 业务异常
 *
 * <p>用于处理<b>可预测的</b>业务逻辑错误，例如"用户不存在"、"数据已存在"等。
 * 该类异常会被 {@link GlobalExceptionHandler} 捕获，并将 displayMessage 返回给调用方。
 *
 * <p>使用示例：
 * <pre>{@code
 * throw BusinessException.of(ResponseCode.USER_NOT_EXISTS);
 * throw BusinessException.of(ResponseCode.USER_NOT_EXISTS, "用户 xxx 不存在");
 * }</pre>
 *
 * <p>注意：不要用此类包装系统级异常（如数据库连接失败），系统级异常应直接抛出或
 * 交由 {@link GlobalExceptionHandler#handleException} 统一处理。
 */
public class BusinessException extends AbstractException {

    /**
     * 构造方法
     *
     * @param code           业务响应码
     * @param displayMessage 对外显示的错误消息，可为 null
     */
    protected BusinessException(final Code<Integer> code, final String displayMessage) {
        super(code, displayMessage);
    }

    /**
     * 构造方法：携带内部异常信息
     *
     * @param code             业务响应码
     * @param displayMessage   对外显示的错误消息，可为 null
     * @param exceptionMessage 内部异常消息（记录到堆栈）
     * @param cause            异常原因
     */
    protected BusinessException(final Code<Integer> code, final String displayMessage,
                                  final String exceptionMessage, final Throwable cause) {
        super(exceptionMessage, cause, code, displayMessage);
    }

    /**
     * 创建业务异常（使用响应码默认消息）
     *
     * @param code 业务响应码
     * @return 业务异常实例
     */
    public static BusinessException of(final Code<Integer> code) {
        return new BusinessException(code, null);
    }

    /**
     * 创建业务异常（携带自定义展示消息）
     *
     * @param code           业务响应码
     * @param displayMessage 对外显示的错误消息
     * @return 业务异常实例
     */
    public static BusinessException of(final Code<Integer> code, final String displayMessage) {
        return new BusinessException(code, displayMessage);
    }

    /**
     * 创建带原始异常的业务异常（业务操作因底层错误失败时使用）
     *
     * @param code             业务响应码
     * @param exceptionMessage 内部异常消息
     * @param cause            原始异常
     * @return 业务异常实例
     */
    public static BusinessException of(final Code<Integer> code, final String exceptionMessage,
                                        final Throwable cause) {
        return new BusinessException(code, null, exceptionMessage, cause);
    }
}
