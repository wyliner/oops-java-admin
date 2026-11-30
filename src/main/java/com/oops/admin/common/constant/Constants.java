package com.oops.admin.common.constant;

/**
 * 全局常量
 */
public final class Constants {

    /** 链路追踪 ID */
    public static final String TRACE_ID = "traceId";

    private Constants() {
    }

    /** HTTP 请求头常量 */
    public static final class Header {
        /** 链路追踪 ID 请求头 */
        public static final String TRACE_ID = "Trace-Id";
        /** 认证令牌请求头 */
        public static final String AUTHORIZATION = "Authorization";

        private Header() {
        }
    }
}

