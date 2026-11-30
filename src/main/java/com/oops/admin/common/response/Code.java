package com.oops.admin.common.response;
import org.springframework.http.HttpStatus;
/**
 * 响应码接口
 *
 * @param <C> 响应码类型
 */
public interface Code<C> {
    /**
     * 获取 HTTP 状态码
     *
     * @return HTTP 状态码
     */
    HttpStatus getHttpStatus();
    /**
     * 获取业务响应码
     *
     * @return 业务响应码
     */
    C getCode();
    /**
     * 获取响应消息
     *
     * @return 响应消息
     */
    String getMessage();
}
