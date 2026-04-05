package com.github.teey.corelib.exceptions;

import com.github.teey.corelib.enums.CommonResult;
import com.github.teey.corelib.enums.Result;
import com.github.teey.corelib.utils.MessageUtil;
import lombok.Getter;

/**
 * 인증 과정에서 오류가 발생할 경우 throw
 *
 * @author ty.joo
 * @since 2022. 12. 05.
 */
public class AuthenticationProcessException extends BaseException {

	private static final long serialVersionUID = -5335810850093430907L;

	@Getter
	private final Result result;

	@Getter
	private final String message;

	public AuthenticationProcessException() {
		super(CommonResult.AUTHENTICATION_ERROR);
		this.result = CommonResult.AUTHENTICATION_ERROR;
		this.message = CommonResult.AUTHENTICATION_ERROR.getMessage();
	}

	public AuthenticationProcessException(String message) {
		super(message);
		this.result = CommonResult.AUTHENTICATION_ERROR;
		this.message = message;
	}

	public AuthenticationProcessException(String message, Throwable cause) {
		super(message, cause);
		this.result = CommonResult.AUTHENTICATION_ERROR;
		this.message = message;
	}

	public AuthenticationProcessException(Throwable cause) {
		super(cause);
		this.result = CommonResult.AUTHENTICATION_ERROR;
		this.message = CommonResult.AUTHENTICATION_ERROR.getMessage();
	}

	public AuthenticationProcessException(Result result) {
		super(result);
		this.result = result;
		this.message = result.getMessage(MessageUtil::getMessage, result.getMessageId());
	}

	public AuthenticationProcessException(Result result, String message) {
		super(result, message);
		this.result = result;
		this.message = message;
	}

	public AuthenticationProcessException(Result result, Throwable cause) {
		super(result, cause);
		this.result = result;
		this.message = result.getMessage(MessageUtil::getMessage, result.getMessageId());
	}

    protected AuthenticationProcessException(Result result, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
    	super(result, cause, enableSuppression, writableStackTrace);
    	this.result = result;
    	this.message = result.getMessage(MessageUtil::getMessage, result.getMessageId());
    }
}
