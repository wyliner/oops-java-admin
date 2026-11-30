package com.oops.admin.common.exception;

import com.oops.admin.common.response.R;
import com.oops.admin.common.response.ResponseCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理器
 *
 * <p>日志策略：
 * <ul>
 *   <li>{@link BusinessException}：WARN 级别，仅打印消息，不打印堆栈——业务正常分支，不应污染日志</li>
 *   <li>参数校验类异常：WARN 级别，打印消息</li>
 *   <li>未知 {@link Exception}：ERROR 级别，打印完整堆栈</li>
 * </ul>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常
     *
     * <p>已知业务错误，仅 WARN 记录消息，不打印堆栈，避免日志噪音。
     *
     * @param ex 业务异常
     * @return 响应结果
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<R<Object>> handleBusinessException(final BusinessException ex) {
        log.warn("Business exception [{}]: {}", ex.getCode().getCode(), ex.getDisplayMessage());
        return ResponseEntity
                .status(ex.getCode().getHttpStatus())
                .body(R.fail(ex.getCode(), ex.getDisplayMessage()));
    }

    /**
     * 处理 POST 请求体参数校验异常（@Valid + @RequestBody）
     *
     * @param ex 参数校验异常
     * @return 响应结果
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<R<Object>> handleMethodArgumentNotValidException(final MethodArgumentNotValidException ex) {
        String message = null;
        if (ex.getBindingResult().getFieldError() != null) {
            message = ex.getBindingResult().getFieldError().getDefaultMessage();
        }
        log.warn("Validation failed: {}", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(R.fail(ResponseCode.INVALID_PARAMETER, message));
    }

    /**
     * 处理 GET 请求参数绑定异常（@Valid + @ModelAttribute）
     *
     * @param ex 参数绑定异常
     * @return 响应结果
     */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<R<Object>> handleBindException(final BindException ex) {
        String message = null;
        if (ex.getFieldError() != null) {
            message = ex.getFieldError().getDefaultMessage();
        }
        log.warn("Bind failed: {}", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(R.fail(ResponseCode.INVALID_PARAMETER, message));
    }

    /**
     * 处理缺少必填请求参数异常
     *
     * @param ex 异常
     * @return 响应结果
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<R<Object>> handleMissingServletRequestParameterException(
            final MissingServletRequestParameterException ex) {
        log.warn("Missing parameter: {}", ex.getParameterName());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(R.fail(ResponseCode.MISSING_PARAMETER, "Missing parameter: " + ex.getParameterName()));
    }

    /**
     * 处理 HTTP 方法不支持异常（405）
     *
     * @param ex 异常
     * @return 响应结果
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<R<Object>> handleHttpRequestMethodNotSupportedException(
            final HttpRequestMethodNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(R.fail(ResponseCode.HTTP_METHOD_ERROR));
    }

    /**
     * 处理媒体类型不支持异常（415）
     *
     * @param ex 异常
     * @return 响应结果
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<R<Object>> handleHttpMediaTypeNotSupportedException(
            final HttpMediaTypeNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(R.fail(ResponseCode.HTTP_CONTENT_TYPE_ERROR));
    }

    /**
     * 处理媒体类型不接受异常（406）
     *
     * @param ex 异常
     * @return 响应结果
     */
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<R<Object>> handleHttpMediaTypeNotAcceptableException(
            final HttpMediaTypeNotAcceptableException ex) {
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE)
                .body(R.fail(ResponseCode.HTTP_CONTENT_TYPE_ERROR));
    }

    /**
     * 处理路由不存在异常（404）
     *
     * @param ex 异常
     * @return 响应结果
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<R<Object>> handleNoResourceFoundException(final NoResourceFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(R.fail(ResponseCode.ROUTE_NOT_FOUND));
    }

    /**
     * 处理非法参数异常
     *
     * @param ex 异常
     * @return 响应结果
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<R<Object>> handleIllegalArgumentException(final IllegalArgumentException ex) {
        log.warn("Illegal argument: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(R.fail(ResponseCode.INVALID_PARAMETER, ex.getMessage()));
    }

    /**
     * 处理所有未知异常（兜底处理）
     *
     * <p>ERROR 级别，打印完整堆栈以便排查问题。
     *
     * @param ex 异常
     * @return 响应结果
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<R<Object>> handleException(final Exception ex) {
        log.error("Unexpected error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(R.error());
    }
}
