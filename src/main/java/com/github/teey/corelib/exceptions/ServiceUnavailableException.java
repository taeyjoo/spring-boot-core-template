package com.github.teey.corelib.exceptions;

import com.github.teey.corelib.enums.CommonResult;
import com.github.teey.corelib.enums.Result;
import com.github.teey.corelib.utils.MessageUtil;
import lombok.Getter;

/**
 * 서비스 불가능 상태일 경우 throw
 *
 * @author ty.joo
 * @since 2023. 02. 21.
 */
public class ServiceUnavailableException extends BaseException {

	private static final long serialVersionUID = -9043347022598742568L;

	@Getter
	private final Result result;

	@Getter
	private final String message;

	public ServiceUnavailableException() {
		super(CommonResult.SERVICE_UNAVAILABLE);
		this.result = CommonResult.SERVICE_UNAVAILABLE;
		this.message = result.getMessage(MessageUtil::getMessage, result.getMessageId());
	}

	public ServiceUnavailableException(String message) {
		super(message);
		this.result = CommonResult.SERVICE_UNAVAILABLE;
		this.message = message;
	}

	public ServiceUnavailableException(String message, Throwable cause) {
		super(message, cause);
		this.result = CommonResult.SERVICE_UNAVAILABLE;
		this.message = message;
	}

	public ServiceUnavailableException(Throwable cause) {
		super(cause);
		this.result = CommonResult.SERVICE_UNAVAILABLE;
		this.message = CommonResult.SERVICE_UNAVAILABLE.getMessage();
	}

	public ServiceUnavailableException(Result result) {
		super(result);
		this.result = result;
		this.message = result.getMessage(MessageUtil::getMessage, result.getMessageId());
	}

	public ServiceUnavailableException(Result result, String message) {
		super(result, message);
		this.result = result;
		this.message = message;
	}

	public ServiceUnavailableException(Result result, Throwable cause) {
		super(result, cause);
		this.result = result;
		this.message = result.getMessage(MessageUtil::getMessage, result.getMessageId());
	}

    protected ServiceUnavailableException(Result result, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
    	super(result, cause, enableSuppression, writableStackTrace);
    	this.result = result;
    	this.message = result.getMessage(MessageUtil::getMessage, result.getMessageId());
    }
}
