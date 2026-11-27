package io.hehe.common.exception;


import io.hehe.common.utils.MessageUtils;
import lombok.Data;

import java.io.Serial;

/**
 * 自定义异常
 *
 * @author xiaoc
 */
@Data
public class HeheException extends RuntimeException {
	@Serial
    private static final long serialVersionUID = 1L;

    private int code;
	private String msg;

	public HeheException(int code) {
		this.code = code;
		this.msg = MessageUtils.getMessage(code);
	}

	public HeheException(int code, String... params) {
		this.code = code;
		this.msg = MessageUtils.getMessage(code, params);
	}

	public HeheException(int code, Throwable e) {
		super(e);
		this.code = code;
		this.msg = MessageUtils.getMessage(code);
	}

	public HeheException(int code, Throwable e, String... params) {
		super(e);
		this.code = code;
		this.msg = MessageUtils.getMessage(code, params);
	}

	public HeheException(String msg) {
		super(msg);
		this.code = ErrorCode.INTERNAL_SERVER_ERROR;
		this.msg = msg;
	}

	public HeheException(String msg, Throwable e) {
		super(msg, e);
		this.code = ErrorCode.INTERNAL_SERVER_ERROR;
		this.msg = msg;
	}

}