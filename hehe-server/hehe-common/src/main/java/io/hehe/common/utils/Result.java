package io.hehe.common.utils;

import io.hehe.common.exception.ErrorCode;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serial;
import java.io.Serializable;

/**
 * 统一响应体（不可变）。
 * <p>JSON 形状固定为 {@code code/msg/data}，是前端契约，不可变更。</p>
 *
 * @author xiaoc
 * @since 1.0.0
 */
@Schema(title = "响应")
public record Result<T>(
        @Schema(title = "编码：0表示成功，其他值表示失败") int code,
        @Schema(title = "消息内容") String msg,
        @Schema(title = "响应数据") T data) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final int SUCCESS_CODE = 0;
    private static final String SUCCESS_MSG = "success";

    public Result() {
        this(SUCCESS_CODE, SUCCESS_MSG, null);
    }

    /**
     * 成功响应
     */
    public Result<T> ok(T data) {
        return new Result<>(SUCCESS_CODE, SUCCESS_MSG, data);
    }

    /**
     * 是否成功
     */
    public boolean success() {
        return code == SUCCESS_CODE;
    }

    /**
     * 系统内部错误
     */
    public Result<T> error() {
        return error(ErrorCode.INTERNAL_SERVER_ERROR);
    }

    /**
     * 指定错误码，消息取 i18n
     */
    public Result<T> error(int code) {
        return error(code, MessageUtils.getMessage(code));
    }

    /**
     * 指定错误码与消息
     */
    public Result<T> error(int code, String msg) {
        return new Result<>(code, msg, this.data);
    }

    /**
     * 系统内部错误，自定义消息
     */
    public Result<T> error(String msg) {
        return error(ErrorCode.INTERNAL_SERVER_ERROR, msg);
    }
}
