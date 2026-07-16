package com.linxian.common;

/**
 * 统一错误码。与功能点 Ready 文档 §1.4 约定一致。
 */
public enum ResultCode {

    SUCCESS(0, "success"),
    PARAM_ERROR(40000, "参数校验失败"),
    UNAUTHORIZED(40100, "未登录或 Token 缺失"),
    TOKEN_EXPIRED(40101, "Token 过期或非法"),
    ACCOUNT_PASSWORD_ERROR(40102, "账号或密码错误"),
    FORBIDDEN(40300, "无权限操作"),
    NOT_FOUND(40400, "资源不存在"),
    CONFLICT(40900, "业务冲突"),
    SERVER_ERROR(50000, "服务器内部错误");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
